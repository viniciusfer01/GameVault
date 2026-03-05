package utils.GameVault.backlog;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameBacklogFlowTest {

	@Test
	void shouldAddNewGameWithAllDetails() {
		GameCatalogService catalog = new GameCatalogService();

		Game game = catalog.addGame("The Legend of Zelda: Breath of the Wild", "Nintendo Switch", 2017, "Nintendo");

		assertNotNull(game.id());
		assertEquals("The Legend of Zelda: Breath of the Wild", game.title());
		assertEquals("Nintendo Switch", game.platform());
		assertEquals(2017, game.releaseYear());
		assertEquals("Nintendo", game.publisher());
	}

	@Test
	void shouldAddGameToBacklogAndCompletedLists() {
		GameCatalogService catalog = new GameCatalogService();
		UserGameListsService userListsService = new UserGameListsService(catalog);
		Game game = catalog.addGame("Hades", "PC", 2020, "Supergiant Games");
		String userId = "vinicius";

		userListsService.addToBacklog(userId, game.id());
		userListsService.addToCompleted(userId, game.id());

		assertTrue(userListsService.getBacklog(userId).contains(game));
		assertTrue(userListsService.getCompleted(userId).contains(game));
	}

	@Test
	void shouldKeepEachUserListsSeparated() {
		GameCatalogService catalog = new GameCatalogService();
		UserGameListsService userListsService = new UserGameListsService(catalog);
		Game hollowKnight = catalog.addGame("Hollow Knight", "PC", 2017, "Team Cherry");
		Game celeste = catalog.addGame("Celeste", "PC", 2018, "Matt Makes Games");

		userListsService.addToBacklog("alice", hollowKnight.id());
		userListsService.addToCompleted("bob", celeste.id());

		assertEquals(1, userListsService.getBacklog("alice").size());
		assertTrue(userListsService.getBacklog("alice").contains(hollowKnight));
		assertTrue(userListsService.getCompleted("alice").isEmpty());

		assertEquals(1, userListsService.getCompleted("bob").size());
		assertTrue(userListsService.getCompleted("bob").contains(celeste));
		assertTrue(userListsService.getBacklog("bob").isEmpty());
	}
}
