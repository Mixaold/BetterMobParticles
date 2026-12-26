package net.bettermobparticles.legacy;

import net.minecraftforge.common.config.Config;
import net.minecraftforge.common.config.ConfigManager;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Config(modid = BetterMobParticles112.MOD_ID)
public final class Config112 {
	@Config.Name("Enabled")
	@Config.Comment("Turn all wound particles on or off - arrows, melee, everything.")
	public static boolean enabled = true;

	@Config.Name("Particle count")
	@Config.RangeInt(min = 0, max = 64)
	public static int particleCount = 12;

	@Config.Name("Lifetime (ticks)")
	@Config.Comment("20 ticks is one second. Droplets fall, land and fade out.")
	@Config.RangeInt(min = 1, max = 600)
	public static int lifetimeTicks = 55;

	@Config.Name("Spray force")
	@Config.Comment("How hard droplets are thrown out of the wound, in blocks per tick.")
	@Config.RangeDouble(min = 0.0, max = 1.0)
	public static double force = 0.30;

	@Config.Name("Melee")
	public static final Melee melee = new Melee();

	public static final class Melee {
		@Config.Name("Particles from melee")
		@Config.Comment("Swords, axes and other tools draw blood too, not just arrows.")
		public boolean enabled = true;

		@Config.Name("Chance without a tool")
		@Config.Comment("Probability (0.0 - 1.0) that a bare fist or random item draws blood.")
		@Config.RangeDouble(min = 0.0, max = 1.0)
		public double barehandChance = 0.33;
	}

	@Mod.EventBusSubscriber(modid = BetterMobParticles112.MOD_ID)
	public static final class SyncHandler {
		@SubscribeEvent
		public static void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event) {
			if (BetterMobParticles112.MOD_ID.equals(event.getModID())) {
				ConfigManager.sync(BetterMobParticles112.MOD_ID, Config.Type.INSTANCE);
			}
		}
	}
}
