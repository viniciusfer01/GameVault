package utils.GameVault.backlog;

import org.springframework.stereotype.Service;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class UserGameListsService {

	private final GameCatalogService gameCatalogService;
	private final Map<String, UserLists> listsByUser = new ConcurrentHashMap<>();

	public UserGameListsService(GameCatalogService gameCatalogService) {
		this.gameCatalogService = gameCatalogService;
	}

	public void addToBacklog(String userId, Long gameId) {
		Game game = getExistingGame(gameId);
		userLists(userId).backlog.add(game);
	}

	public void addToCompleted(String userId, Long gameId) {
		Game game = getExistingGame(gameId);
		userLists(userId).completed.add(game);
	}

	public List<Game> getBacklog(String userId) {
		return List.copyOf(userLists(userId).backlog);
	}

	public List<Game> getCompleted(String userId) {
		return List.copyOf(userLists(userId).completed);
	}

	private UserLists userLists(String userId) {
		return listsByUser.computeIfAbsent(userId, ignored -> new UserLists());
	}

	private Game getExistingGame(Long gameId) {
		return gameCatalogService.findById(gameId)
			.orElseThrow(() -> new IllegalArgumentException("Game not found: " + gameId));
	}

	private static final class UserLists {
		private final Set<Game> backlog = new LinkedHashSet<>();
		private final Set<Game> completed = new LinkedHashSet<>();
	}

	public void clear() {
		listsByUser.clear();
	}
}
