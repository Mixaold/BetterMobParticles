package net.bettermobparticles.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.bettermobparticles.BetterMobParticlesMod;
import net.minecraftforge.fml.loading.FMLPaths;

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

	public static BetterMobParticlesConfig get() { return instance; }

	public static final class Melee {
		public boolean enabled = true;
		public float barehandChance = 0.33F;
	}

	public static void load() {
		Path path = FMLPaths.CONFIGDIR.get().resolve(FILE_NAME);
		try {
			if (Files.exists(path)) {
				try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
					BetterMobParticlesConfig loaded = GSON.fromJson(reader, BetterMobParticlesConfig.class);
					if (loaded != null) {
						if (loaded.melee == null) loaded.melee = new Melee();
						loaded.particleCount = Math.max(0, Math.min(64, loaded.particleCount));
						loaded.lifetimeTicks = Math.max(1, Math.min(600, loaded.lifetimeTicks));
						loaded.force = Float.isFinite(loaded.force) ? Math.max(0.0F, Math.min(1.0F, loaded.force)) : 0.30F;
						loaded.melee.barehandChance = Float.isFinite(loaded.melee.barehandChance)
								? Math.max(0.0F, Math.min(1.0F, loaded.melee.barehandChance)) : 0.33F;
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
			save(FMLPaths.CONFIGDIR.get().resolve(FILE_NAME));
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
}
