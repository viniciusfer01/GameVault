package utils.GameVault.backlog;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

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
}
