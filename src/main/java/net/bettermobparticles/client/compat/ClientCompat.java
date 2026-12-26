package net.bettermobparticles.client.compat;

//? if fabric && >=26.1 {
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.minecraft.core.particles.SimpleParticleType;
//? } else if fabric {
/*import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.minecraft.core.particles.SimpleParticleType;
*///? }

public final class ClientCompat {
	private ClientCompat() {
	}

	//? if fabric && >=26.1 {
	public static void registerBloodParticle(
			SimpleParticleType type, ParticleProviderRegistry.PendingParticleProvider<SimpleParticleType> factory) {
		ParticleProviderRegistry.getInstance().register(type, factory);
	}
	//? } else if fabric {
	/*public static void registerBloodParticle(
			SimpleParticleType type, ParticleFactoryRegistry.PendingParticleFactory<SimpleParticleType> factory) {
		ParticleFactoryRegistry.getInstance().register(type, factory);
	}
	*///? }
}
