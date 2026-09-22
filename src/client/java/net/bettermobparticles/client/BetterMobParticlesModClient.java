package net.bettermobparticles.client;

import net.fabricmc.api.ClientModInitializer;
import net.bettermobparticles.BetterMobParticlesMod;
import net.bettermobparticles.client.compat.ClientCompat;
import net.bettermobparticles.client.particle.BloodParticle;

public class BetterMobParticlesModClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// Sprites come from assets/bettermobparticles/particles/blood.json, loaded onto the
		// particle atlas the same way vanilla's own particles are.
		ClientCompat.registerBloodParticle(BetterMobParticlesMod.BLOOD, BloodParticle.Provider::new);

		BetterMobParticlesMod.LOGGER.info("Better Mob Particles client initialized");
	}
}
