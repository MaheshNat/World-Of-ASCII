package main;

enum SoundEffect {
	PLAYER_STEP("/assets/sounds/player_step.wav", 0.22, 40_000_000L, 30, 4.0, 0.04),
	BLOCK_PUSH("/assets/sounds/block_push.wav", 0.28, 90_000_000L, 55, 7.0, 0.03),
	GOLD_PICKUP("/assets/sounds/gold_pickup.wav", 0.42, 60_000_000L, 80, 8.0, 0.02),
	CHECKPOINT("/assets/sounds/checkpoint.wav", 0.46, 120_000_000L, 85, 9.0, 0.02),
	DOOR("/assets/sounds/door_transition.wav", 0.36, 120_000_000L, 70, 12.0, 0.02),
	DAMAGE("/assets/sounds/damage.wav", 0.48, 120_000_000L, 90, 9.0, 0.02),
	HORIZONTAL_ENEMY_MOVE("/assets/sounds/enemy_slide.wav", 0.18, 90_000_000L, 45, 10.0, 0.06),
	HORIZONTAL_ENEMY_TURN("/assets/sounds/enemy_turn.wav", 0.24, 140_000_000L, 60, 12.0, 0.04),
	RANDOM_ENEMY_MOVE("/assets/sounds/random_enemy_move.wav", 0.20, 110_000_000L, 50, 11.0, 0.08),
	CANNON_FIRE("/assets/sounds/cannon_fire.wav", 0.30, 70_000_000L, 70, 18.0, 0.03),
	CANNON_IMPACT("/assets/sounds/cannon_impact.wav", 0.24, 90_000_000L, 65, 14.0, 0.03);

	private final String resourcePath;
	private final double baseVolume;
	private final long minIntervalNanos;
	private final int priority;
	private final double maxDistanceTiles;
	private final double rateVariance;

	private SoundEffect(String resourcePath, double baseVolume, long minIntervalNanos, int priority, double maxDistanceTiles, double rateVariance) {
		this.resourcePath = resourcePath;
		this.baseVolume = baseVolume;
		this.minIntervalNanos = minIntervalNanos;
		this.priority = priority;
		this.maxDistanceTiles = maxDistanceTiles;
		this.rateVariance = rateVariance;
	}

	public String getResourcePath() {
		return resourcePath;
	}

	public double getBaseVolume() {
		return baseVolume;
	}

	public long getMinIntervalNanos() {
		return minIntervalNanos;
	}

	public int getPriority() {
		return priority;
	}

	public double getMaxDistanceTiles() {
		return maxDistanceTiles;
	}

	public double getRateVariance() {
		return rateVariance;
	}
}
