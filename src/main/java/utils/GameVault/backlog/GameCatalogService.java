package utils.GameVault.backlog;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class GameCatalogService {

	private final AtomicLong nextId = new AtomicLong(1);
	private final Map<Long, Game> games = new ConcurrentHashMap<>();

	public Game addGame(String title, String platform, int releaseYear, String publisher) {
		Game game = new Game(nextId.getAndIncrement(), title, platform, releaseYear, publisher);
		games.put(game.id(), game);
		return game;
	}

	public Optional<Game> findById(Long gameId) {
		return Optional.ofNullable(games.get(gameId));
	}

	public List<Game> findAll() {
		return new ArrayList<>(games.values());
	}

	public Optional<Game> updateGame(Long gameId, String title, String platform, int releaseYear, String publisher) {
		return Optional.ofNullable(games.computeIfPresent(gameId, (ignoredId, ignoredGame) ->
			new Game(gameId, title, platform, releaseYear, publisher)));
	}

	public boolean deleteGame(Long gameId) {
		return games.remove(gameId) != null;
	}

	public void clear() {
		games.clear();
		nextId.set(1);
	}
}
