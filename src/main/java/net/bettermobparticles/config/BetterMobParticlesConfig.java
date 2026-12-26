package net.bettermobparticles.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.bettermobparticles.BetterMobParticlesMod;
import net.bettermobparticles.compat.Compat;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class BetterMobParticlesConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final String FILE_NAME = BetterMobParticlesMod.MOD_ID + ".json";

	private static BetterMobParticlesConfig instance = new BetterMobParticlesConfig();

	public boolean enabled = true;
	public int particleCount = 12;
	public int lifetimeTicks = 55;
	public float force = 0.30F;
	public Melee melee = new Melee();

	public static BetterMobParticlesConfig get() {
		return instance;
	}

	public static final class Melee {
		public boolean enabled = true;
		public float barehandChance = 0.33F;
	}

	public static void load() {
		Path path = Compat.configDir().resolve(FILE_NAME);
		try {
			if (Files.exists(path)) {
				try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
					BetterMobParticlesConfig loaded = GSON.fromJson(reader, BetterMobParticlesConfig.class);
					if (loaded != null) {
						loaded.fillMissingSections();
						loaded.clampToUsableRanges();
						instance = loaded;
					}
				}
			}
			save(path);
		} catch (Exception e) {
			BetterMobParticlesMod.logOnce("Failed to load " + FILE_NAME + ", using defaults", e);
		}
	}

	public static void save() {
		try {
			save(Compat.configDir().resolve(FILE_NAME));
		} catch (Exception e) {
			BetterMobParticlesMod.logOnce("Failed to save " + FILE_NAME, e);
		}
	}

	public static void resetDefaults() {
		instance = new BetterMobParticlesConfig();
		save();
	}

	private static void save(Path path) throws IOException {
		Files.createDirectories(path.getParent());
		try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
			GSON.toJson(instance, writer);
		}
	}

	private void fillMissingSections() {
		if (this.melee == null) {
			this.melee = new Melee();
		}
	}

	private void clampToUsableRanges() {
		this.particleCount = clamp(this.particleCount, 0, 64);
		this.lifetimeTicks = clamp(this.lifetimeTicks, 1, 600);
		this.force = clamp(this.force, 0.0F, 1.0F);
		this.melee.barehandChance = clamp(this.melee.barehandChance, 0.0F, 1.0F);
	}

	private static float clamp(float value, float min, float max) {
		if (!Float.isFinite(value)) {
			return min;
		}
		return value < min ? min : Math.min(value, max);
	}

	private static int clamp(int value, int min, int max) {
		return value < min ? min : Math.min(value, max);
	}
}
