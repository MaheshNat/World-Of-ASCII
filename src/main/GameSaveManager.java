package main;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

final class GameSaveManager {
	private static final Path SAVE_PATH = Path.of(".world-of-ascii-save.json");

	private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
	private final ExecutorService executor = Executors.newSingleThreadExecutor(runnable -> {
		Thread thread = new Thread(runnable, "world-of-ascii-save-writer");
		thread.setDaemon(true);
		return thread;
	});
	private final AtomicReference<GameSave> pendingSave = new AtomicReference<GameSave>();
	private final AtomicBoolean writeScheduled = new AtomicBoolean(false);

	public Path getSavePath() {
		return SAVE_PATH.toAbsolutePath();
	}

	public Optional<GameSave> load() {
		if(!Files.exists(SAVE_PATH))
			return Optional.empty();

		try(Reader reader = Files.newBufferedReader(SAVE_PATH, StandardCharsets.UTF_8)) {
			GameSave save = gson.fromJson(reader, GameSave.class);
			if(save == null || save.version != GameSave.CURRENT_VERSION) {
				Main.debug("Ignoring save file due to missing data or unsupported version");
				return Optional.empty();
			}
			return Optional.of(save);
		} catch(IOException | RuntimeException exception) {
			Main.debug("Failed to load save file: %s", exception.getMessage());
			return Optional.empty();
		}
	}

	public void requestSave(GameSave save) {
		pendingSave.set(save);
		scheduleWriter();
	}

	private void scheduleWriter() {
		if(writeScheduled.compareAndSet(false, true))
			executor.execute(this::drainWrites);
	}

	private void drainWrites() {
		try {
			while(true) {
				GameSave save = pendingSave.getAndSet(null);
				if(save == null)
					break;
				writeSave(save);
			}
		} finally {
			writeScheduled.set(false);
			if(pendingSave.get() != null)
				scheduleWriter();
		}
	}

	public void saveNow(GameSave save) {
		requestSave(save);
		awaitQueuedWrites();
	}

	private void writeSave(GameSave save) {
		Path tempPath = SAVE_PATH.resolveSibling(SAVE_PATH.getFileName() + ".tmp");

		try(Writer writer = Files.newBufferedWriter(
				tempPath,
				StandardCharsets.UTF_8,
				StandardOpenOption.CREATE,
				StandardOpenOption.TRUNCATE_EXISTING,
				StandardOpenOption.WRITE)) {
			gson.toJson(save, writer);
		} catch(IOException exception) {
			Main.debug("Failed to write save temp file: %s", exception.getMessage());
			return;
		}

		try {
			Files.move(tempPath, SAVE_PATH, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
		} catch(AtomicMoveNotSupportedException exception) {
			try {
				Files.move(tempPath, SAVE_PATH, StandardCopyOption.REPLACE_EXISTING);
			} catch(IOException moveException) {
				Main.debug("Failed to finalize save file: %s", moveException.getMessage());
			}
		} catch(IOException exception) {
			Main.debug("Failed to finalize save file: %s", exception.getMessage());
		}
	}

	public void deleteSave() {
		pendingSave.set(null);
		try {
			Future<?> future = executor.submit(() -> {
				try {
					Files.deleteIfExists(SAVE_PATH);
				} catch(IOException exception) {
					throw new RuntimeException(exception);
				}
			});
			future.get(2, TimeUnit.SECONDS);
		} catch(Exception exception) {
			Main.debug("Failed to delete save file: %s", exception.getMessage());
		}
	}

	private void awaitQueuedWrites() {
		try {
			Future<?> future = executor.submit(() -> {
			});
			future.get(2, TimeUnit.SECONDS);
		} catch(Exception exception) {
			Main.debug("Failed to flush save queue: %s", exception.getMessage());
		}
	}

	public void shutdown() {
		executor.shutdown();
		try {
			executor.awaitTermination(2, TimeUnit.SECONDS);
		} catch(InterruptedException exception) {
			Thread.currentThread().interrupt();
		}
	}
}
