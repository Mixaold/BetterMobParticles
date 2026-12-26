package net.bettermobparticles.client.config;

import net.bettermobparticles.compat.Compat;
import net.minecraft.client.gui.screens.Screen;

/**
 * Config screen router: uses Cloth Config when installed (optional), and always falls back to
 * {@link NativeConfigScreen} so Better Mob Particles has zero hard GUI library dependencies on
 * any loader or Minecraft version.
 */
public final class BetterMobParticlesConfigScreen {
	private BetterMobParticlesConfigScreen() {
	}

	public static Screen create(Screen parent) {
		//? if cloth_config {
		if (Compat.isClothConfigLoaded()) {
			try {
				return ClothConfigScreenFactory.create(parent);
			} catch (Throwable ignored) {
			}
		}
		//? }
		return new NativeConfigScreen(parent);
	}
}
