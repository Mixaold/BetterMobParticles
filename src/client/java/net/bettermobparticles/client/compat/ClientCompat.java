package net.bettermobparticles.client.compat;

import net.minecraft.core.particles.SimpleParticleType;

//? if >=26.1 {
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
//? } else {
/*import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
*///? }

/**
 * Client-only version-compat shims so call sites elsewhere in the mod stay version-free.
 */
public final class ClientCompat {
	private ClientCompat() {
	}

	/**
	 * Fabric API's client particle registry class and its "pending factory" nested functional
	 * interface (the one whose single method takes a sprite set and builds a
	 * {@code ParticleProvider} - matched here by the {@code BloodParticle.Provider::new}
	 * constructor reference). Every 1.21.x Fabric API version used by this port (0.102.0+1.21
	 * through 0.141.6+1.21.11) ships {@code ParticleFactoryRegistry} with a nested
	 * {@code PendingParticleFactory<T>}; 26.2's Fabric API (0.161.0+26.2) renamed the class to
	 * {@code ParticleProviderRegistry} with a nested {@code PendingParticleProvider<T>}. Verified
	 * by inspecting each version's {@code fabric-particles-v1} module jar nested under
	 * fabric-api's {@code META-INF/jars/} - see docs/port-notes.md.
	 */
	//? if >=26.1 {
	public static void registerBloodParticle(
			SimpleParticleType type, ParticleProviderRegistry.PendingParticleProvider<SimpleParticleType> factory) {
		ParticleProviderRegistry.getInstance().register(type, factory);
	}
	//? } else {
	/*public static void registerBloodParticle(
			SimpleParticleType type, ParticleFactoryRegistry.PendingParticleFactory<SimpleParticleType> factory) {
		ParticleFactoryRegistry.getInstance().register(type, factory);
	}
	*///? }
}
