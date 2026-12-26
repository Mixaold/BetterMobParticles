package net.bettermobparticles.client.mixin;

//? if forge && >=26.4 {
/*import net.bettermobparticles.BetterMobParticlesMod;
import net.bettermobparticles.client.particle.BloodParticle;
import net.bettermobparticles.compat.Compat;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.resources.ResourceKey;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Constructor;
import java.util.Map;

@Mixin(ParticleResources.class)
public abstract class ParticleResourcesForge264Mixin {
	@Shadow
	@Final
	private static Map<ResourceKey<ParticleProvider<?>>, Object> SPRITE_SETS;

	@Inject(method = "buildProviderLookup", at = @At("RETURN"))
	private static void bettermobparticles$registerForge264Blood(CallbackInfoReturnable<Map<ParticleType<?>, ParticleProvider<?>>> cir) {
		try {
			Class<?> cls = Class.forName("net.minecraft.client.particle.ParticleResources$MutableSpriteSet");
			Constructor<?> ctor = cls.getDeclaredConstructor();
			ctor.setAccessible(true);
			Object rawSet = ctor.newInstance();
			ResourceKey<ParticleProvider<?>> key = ResourceKey.create(
					ClientRegistries.PARTICLE_PROVIDER,
					Compat.id(BetterMobParticlesMod.MOD_ID, "blood"));
			SPRITE_SETS.put(key, rawSet);
			cir.getReturnValue().put(BetterMobParticlesMod.bloodParticle(), new BloodParticle.Provider((SpriteSet) rawSet));
		} catch (Throwable t) {
			BetterMobParticlesMod.logOnce("Failed to register Forge 26.4 blood particle provider", t);
		}
	}
}
*///? }
