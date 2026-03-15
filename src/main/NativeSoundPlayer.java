package main;

import java.net.URL;
import java.util.EnumMap;
import java.util.Random;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import javafx.application.Platform;
import javafx.scene.media.AudioClip;
import javafx.scene.media.MediaException;

final class NativeSoundPlayer {
	private static final NativeSoundPlayer INSTANCE = new NativeSoundPlayer();
	private static final int MAX_PENDING_REFLECTIONS = 32;

	private final EnumMap<SoundEffect, AudioClip> sounds = new EnumMap<SoundEffect, AudioClip>(SoundEffect.class);
	private final EnumMap<SoundEffect, Long> lastPlayedNanos = new EnumMap<SoundEffect, Long>(SoundEffect.class);
	private final Random random = new Random();
	private final ScheduledThreadPoolExecutor audioExecutor = new ScheduledThreadPoolExecutor(1, new AudioThreadFactory());
	private final AtomicInteger pendingReflectionTasks = new AtomicInteger();

	private volatile boolean stopped;

	private NativeSoundPlayer() {
		audioExecutor.setRemoveOnCancelPolicy(true);
		for(SoundEffect effect : SoundEffect.values()) {
			AudioClip clip = loadSound(effect);
			if(clip != null) {
				sounds.put(effect, clip);
				Main.debug("Loaded audio clip %s from %s", effect.name(), effect.getResourcePath());
			}
		}
	}

	public static void warmUp() {
	}

	public static void play(SoundEffect effect, Player player, int sourceRow, int sourceCol) {
		INSTANCE.playEffect(effect, player, sourceRow, sourceCol);
	}

	public static void stop() {
		INSTANCE.stopAll();
	}

	private AudioClip loadSound(SoundEffect effect) {
		URL resource = Main.class.getResource(effect.getResourcePath());
		if(resource == null) {
			Main.debug("Missing audio resource %s", effect.getResourcePath());
			return null;
		}

		try {
			return new AudioClip(resource.toExternalForm());
		} catch(MediaException | IllegalArgumentException exception) {
			Main.debug("Failed to load audio clip %s: %s", effect.name(), exception.getMessage());
			return null;
		}
	}

	private void playEffect(SoundEffect effect, Player player, int sourceRow, int sourceCol) {
		if(stopped || player == null)
			return;

		AudioClip sound = sounds.get(effect);
		if(sound == null) {
			Main.debug("Skipped sound %s because the clip was unavailable", effect.name());
			return;
		}

		long now = System.nanoTime();
		synchronized(lastPlayedNanos) {
			Long lastPlayed = lastPlayedNanos.get(effect);
			if(lastPlayed != null && now - lastPlayed.longValue() < effect.getMinIntervalNanos())
				return;
			lastPlayedNanos.put(effect, now);
		}

		Room room = player.getCurrentRoom();
		RoomProfile profile = analyzeRoom(room);
		double volume = computeSpatialVolume(effect, player, sourceRow, sourceCol, profile);
		if(volume <= 0.01)
			return;

		double balance = computeBalance(effect, room, player, sourceCol);
		double rate = clamp(1.0 + ((random.nextDouble() * 2.0) - 1.0) * effect.getRateVariance(), 0.88, 1.12);
		Main.debug("Queueing sound %s volume=%.3f balance=%.3f rate=%.3f", effect.name(), volume, balance, rate);
		playNow(effect, sound, volume, balance, rate);
		queueReflectionIfNeeded(effect, sound, room, profile, sourceRow, sourceCol, balance, volume);
	}

	private void queuePlayback(SoundEffect effect, AudioClip sound, double volume, double balance, double rate, long delayMillis) {
		if(stopped)
			return;

		int queued = pendingReflectionTasks.incrementAndGet();
		if(queued > MAX_PENDING_REFLECTIONS) {
			pendingReflectionTasks.decrementAndGet();
			Main.debug("Dropped reflected sound %s because pending reflections reached %d", effect.name(), queued);
			return;
		}

		audioExecutor.schedule(() -> {
			try {
				playNow(effect, sound, volume, balance, rate);
			} finally {
				pendingReflectionTasks.decrementAndGet();
			}
		}, delayMillis, TimeUnit.MILLISECONDS);
	}

	private void playNow(SoundEffect effect, AudioClip sound, double volume, double balance, double rate) {
		if(stopped)
			return;

		Runnable playTask = () -> {
			if(stopped)
				return;

			double clampedVolume = clamp(Math.max(0.03, volume), 0.0, 1.0);
			double clampedBalance = clamp(balance, -1.0, 1.0);
			double clampedPan = clamp(balance * 0.35, -1.0, 1.0);
			double clampedRate = clamp(rate, 0.88, 1.12);
			sound.play(clampedVolume, clampedBalance, clampedRate, clampedPan, effect.getPriority());
			Main.debug(
					"Played sound %s volume=%.3f balance=%.3f pan=%.3f rate=%.3f",
					effect.name(),
					clampedVolume,
					clampedBalance,
					clampedPan,
					clampedRate);
		};

		if(Platform.isFxApplicationThread())
			playTask.run();
		else
			Platform.runLater(playTask);
	}

	private void queueReflectionIfNeeded(SoundEffect effect, AudioClip sound, Room room, RoomProfile profile, int sourceRow, int sourceCol, double balance, double dryVolume) {
		if(effect == SoundEffect.PLAYER_STEP || effect == SoundEffect.BLOCK_PUSH)
			return;

		double centerFactor = computeCenterFactor(room, sourceRow, sourceCol);
		double densityMultiplier = 1.0;
		if(effect == SoundEffect.CANNON_FIRE || effect == SoundEffect.CANNON_IMPACT) {
			double cannonballPressure = Math.min(1.0, profile.activeCannonballs / 10.0);
			densityMultiplier = 1.0 - (cannonballPressure * 0.65);
		}

		double reverbStrength = ((profile.openness * 0.24) + (centerFactor * 0.14)) * densityMultiplier;
		if(effect == SoundEffect.CANNON_FIRE || effect == SoundEffect.CANNON_IMPACT)
			reverbStrength *= 0.7;

		if(reverbStrength < 0.08 || dryVolume < 0.05)
			return;

		double reflectionVolume = clamp(dryVolume * reverbStrength, 0.0, 0.16);
		double reflectionBalance = clamp(balance * 0.55, -1.0, 1.0);
		double reflectionRate = clamp(0.96 + (profile.openness * 0.04), 0.92, 1.02);
		long delayMillis = Math.round(45.0 + (profile.openness * 55.0) + (centerFactor * 35.0));
		queuePlayback(effect, sound, reflectionVolume, reflectionBalance, reflectionRate, delayMillis);
	}

	private void stopAll() {
		stopped = true;
		audioExecutor.shutdownNow();
		pendingReflectionTasks.set(0);
		Runnable stopTask = () -> {
			for(AudioClip sound : sounds.values())
				sound.stop();
		};
		if(Platform.isFxApplicationThread())
			stopTask.run();
		else
			Platform.runLater(stopTask);
	}

	private double computeSpatialVolume(SoundEffect effect, Player player, int sourceRow, int sourceCol, RoomProfile profile) {
		double rowDelta = sourceRow - player.getCurrentRow();
		double colDelta = sourceCol - player.getCurrentCol();
		double distance = Math.sqrt((rowDelta * rowDelta) + (colDelta * colDelta));
		double normalizedDistance = Math.min(1.0, distance / effect.getMaxDistanceTiles());
		double falloff = 1.0 - normalizedDistance;
		double loudness = 0.2 + (0.8 * falloff * falloff);
		double densityMultiplier = 1.0;
		if(effect == SoundEffect.CANNON_FIRE || effect == SoundEffect.CANNON_IMPACT) {
			double cannonballPressure = Math.min(1.0, profile.activeCannonballs / 10.0);
			densityMultiplier = 1.0 - (cannonballPressure * 0.55);
		}
		return clamp(effect.getBaseVolume() * loudness * densityMultiplier, 0.0, 1.0);
	}

	private double computeBalance(SoundEffect effect, Room room, Player player, int sourceCol) {
		double maxDistance = Math.max(4.0, Math.min(effect.getMaxDistanceTiles(), room.getCols() / 2.0));
		double colDelta = sourceCol - player.getCurrentCol();
		return clamp(colDelta / maxDistance, -1.0, 1.0);
	}

	private double computeCenterFactor(Room room, int sourceRow, int sourceCol) {
		double centerRow = (room.getRows() - 1) / 2.0;
		double centerCol = (room.getCols() - 1) / 2.0;
		double rowDelta = sourceRow - centerRow;
		double colDelta = sourceCol - centerCol;
		double maxDistance = Math.sqrt((centerRow * centerRow) + (centerCol * centerCol));
		if(maxDistance == 0)
			return 0.0;
		double normalized = Math.min(1.0, Math.sqrt((rowDelta * rowDelta) + (colDelta * colDelta)) / maxDistance);
		return 1.0 - normalized;
	}

	private RoomProfile analyzeRoom(Room room) {
		char[][] blankArray = room.getBlankArray();
		int openTiles = 0;
		for(int row = 0; row < blankArray.length; row++) {
			for(int col = 0; col < blankArray[row].length; col++) {
				if(blankArray[row][col] == '.')
					openTiles++;
			}
		}

		int totalTiles = blankArray.length * blankArray[0].length;
		int hazardCount = 0;
		int activeCannonballs = 0;
		for(Block block : room.getBlocks()) {
			switch(block.getType()) {
			case CANNON:
			case HORIZONTAL_ENEMY:
			case RANDOM_ENEMY:
			case STATIC_ENEMY:
				hazardCount++;
				break;
			case CANNONBALL:
				activeCannonballs++;
				break;
			default:
				break;
			}
		}

		double openness = totalTiles == 0 ? 0.0 : (double) openTiles / (double) totalTiles;
		double hazardDensity = room.getBlocks().isEmpty() ? 0.0 : (double) hazardCount / (double) room.getBlocks().size();
		return new RoomProfile(openness, hazardDensity, activeCannonballs);
	}

	private double clamp(double value, double minimum, double maximum) {
		return Math.max(minimum, Math.min(maximum, value));
	}

	private static final class RoomProfile {
		private final double openness;
		private final double hazardDensity;
		private final int activeCannonballs;

		private RoomProfile(double openness, double hazardDensity, int activeCannonballs) {
			this.openness = openness;
			this.hazardDensity = hazardDensity;
			this.activeCannonballs = activeCannonballs;
		}
	}

	private static final class AudioThreadFactory implements ThreadFactory {
		private int index = 0;

		@Override
		public Thread newThread(Runnable runnable) {
			Thread thread = new Thread(runnable, "world-of-ascii-audio-" + (++index));
			thread.setDaemon(true);
			return thread;
		}
	}
}
