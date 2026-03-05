package utils.GameVault.api;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import utils.GameVault.backlog.Game;
import utils.GameVault.backlog.GameCatalogService;

import java.util.List;

@RestController
@RequestMapping("/games")
public class GameController {

	private final GameCatalogService gameCatalogService;

	public GameController(GameCatalogService gameCatalogService) {
		this.gameCatalogService = gameCatalogService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Game createGame(@RequestBody GameRequest request) {
		return gameCatalogService.addGame(request.title(), request.platform(), request.releaseYear(), request.publisher());
	}

	@GetMapping
	public List<Game> listGames() {
		return gameCatalogService.findAll();
	}

	@GetMapping("/{id}")
	public Game getGame(@PathVariable Long id) {
		return gameCatalogService.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Game not found"));
	}

	@PutMapping("/{id}")
	public Game updateGame(@PathVariable Long id, @RequestBody GameRequest request) {
		return gameCatalogService.updateGame(id, request.title(), request.platform(), request.releaseYear(), request.publisher())
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Game not found"));
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteGame(@PathVariable Long id) {
		if (!gameCatalogService.deleteGame(id)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Game not found");
		}
	}
}
