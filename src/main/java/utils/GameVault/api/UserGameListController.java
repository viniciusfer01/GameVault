package utils.GameVault.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import utils.GameVault.backlog.Game;
import utils.GameVault.backlog.UserGameListsService;

import java.util.List;

@RestController
@RequestMapping("/users/{userId}")
public class UserGameListController {

	private final UserGameListsService userGameListsService;

	public UserGameListController(UserGameListsService userGameListsService) {
		this.userGameListsService = userGameListsService;
	}

	@PostMapping("/backlog")
	public void addToBacklog(@PathVariable String userId, @RequestBody GameIdRequest request) {
		userGameListsService.addToBacklog(userId, request.gameId());
	}

	@PostMapping("/completed")
	public void addToCompleted(@PathVariable String userId, @RequestBody GameIdRequest request) {
		userGameListsService.addToCompleted(userId, request.gameId());
	}

	@GetMapping("/backlog")
	public List<Game> getBacklog(@PathVariable String userId) {
		return userGameListsService.getBacklog(userId);
	}

	@GetMapping("/completed")
	public List<Game> getCompleted(@PathVariable String userId) {
		return userGameListsService.getCompleted(userId);
	}
}
