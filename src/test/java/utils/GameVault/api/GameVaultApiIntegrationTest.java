package utils.GameVault.api;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;
import utils.GameVault.backlog.GameCatalogService;
import utils.GameVault.backlog.UserGameListsService;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class GameVaultApiIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private GameCatalogService gameCatalogService;

	@Autowired
	private UserGameListsService userGameListsService;

	@BeforeEach
	void resetState() {
		gameCatalogService.clear();
		userGameListsService.clear();
	}

	@Test
	void adminShouldCreateGame() throws Exception {
		GameRequest request = new GameRequest("Hades", "PC", 2020, "Supergiant Games");

		mockMvc.perform(post("/games")
				.with(httpBasic("admin", "admin123"))
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").isNumber())
			.andExpect(jsonPath("$.title").value("Hades"))
			.andExpect(jsonPath("$.platform").value("PC"))
			.andExpect(jsonPath("$.releaseYear").value(2020))
			.andExpect(jsonPath("$.publisher").value("Supergiant Games"));
	}

	@Test
	void nonAdminShouldNotCreateGame() throws Exception {
		GameRequest request = new GameRequest("Celeste", "PC", 2018, "Matt Makes Games");

		mockMvc.perform(post("/games")
				.with(httpBasic("player", "player123"))
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request)))
			.andExpect(status().isForbidden());
	}

	@Test
	void adminShouldUpdateAndDeleteGame() throws Exception {
		GameRequest createRequest = new GameRequest("Portal", "PC", 2007, "Valve");
		String createdJson = mockMvc.perform(post("/games")
				.with(httpBasic("admin", "admin123"))
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(createRequest)))
			.andExpect(status().isCreated())
			.andReturn()
			.getResponse()
			.getContentAsString();

		Long gameId = objectMapper.readTree(createdJson).get("id").asLong();
		GameRequest updateRequest = new GameRequest("Portal 2", "PC", 2011, "Valve");

		mockMvc.perform(put("/games/{id}", gameId)
				.with(httpBasic("admin", "admin123"))
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(updateRequest)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.title").value("Portal 2"))
			.andExpect(jsonPath("$.releaseYear").value(2011));

		mockMvc.perform(delete("/games/{id}", gameId)
				.with(httpBasic("admin", "admin123")))
			.andExpect(status().isNoContent());

		mockMvc.perform(get("/games/{id}", gameId)
				.with(httpBasic("admin", "admin123")))
			.andExpect(status().isNotFound());
	}

	@Test
	void shouldMaintainBacklogAndCompletedListsPerUser() throws Exception {
		GameRequest gameRequest = new GameRequest("Hollow Knight", "PC", 2017, "Team Cherry");
		String createdJson = mockMvc.perform(post("/games")
				.with(httpBasic("admin", "admin123"))
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(gameRequest)))
			.andExpect(status().isCreated())
			.andReturn()
			.getResponse()
			.getContentAsString();

		Long gameId = objectMapper.readTree(createdJson).get("id").asLong();
		GameIdRequest addRequest = new GameIdRequest(gameId);

		mockMvc.perform(post("/users/alice/backlog")
				.with(httpBasic("player", "player123"))
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(addRequest)))
			.andExpect(status().isOk());

		mockMvc.perform(post("/users/bob/completed")
				.with(httpBasic("player", "player123"))
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(addRequest)))
			.andExpect(status().isOk());

		mockMvc.perform(get("/users/alice/backlog")
				.with(httpBasic("player", "player123")))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[0].title").value("Hollow Knight"));

		mockMvc.perform(get("/users/alice/completed")
				.with(httpBasic("player", "player123")))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$").isEmpty());

		mockMvc.perform(get("/users/bob/completed")
				.with(httpBasic("player", "player123")))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[0].title").value("Hollow Knight"));
	}
}
