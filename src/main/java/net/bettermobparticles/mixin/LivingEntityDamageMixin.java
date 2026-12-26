package net.bettermobparticles.mixin;

//? if fabric && <1.19.2 {
/*import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.bettermobparticles.BetterMobParticlesMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityDamageMixin {
	@Inject(method = "hurt", at = @At("TAIL"))
	private void bettermobparticles$afterDamage(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
		if (!Boolean.TRUE.equals(cir.getReturnValue())) {
			return;
		}
		LivingEntity self = (LivingEntity) (Object) this;
		if (self.isDeadOrDying()) {
			return;
		}
		try {
			BetterMobParticlesMod.spawnWound(self, source, amount, false);
		} catch (Exception e) {
			BetterMobParticlesMod.logOnce("Failed to spawn wound particles", e);
		}
	}

	@Inject(method = "die", at = @At("HEAD"))
	private void bettermobparticles$onDeath(DamageSource source, CallbackInfo ci) {
		LivingEntity self = (LivingEntity) (Object) this;
		try {
			BetterMobParticlesMod.spawnWound(self, source, 1.0F, false);
		} catch (Exception e) {
			BetterMobParticlesMod.logOnce("Failed to spawn wound particles on a killing blow", e);
		}
	}
}
*///? } else if fabric && <1.21.2 {
/*import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.bettermobparticles.BetterMobParticlesMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityDamageMixin {
	@Inject(method = "hurt", at = @At("TAIL"))
	private void bettermobparticles$afterDamage(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
		if (!Boolean.TRUE.equals(cir.getReturnValue())) {
			return;
		}
		LivingEntity self = (LivingEntity) (Object) this;
		if (self.isDeadOrDying()) {
			return;
		}
		try {
			BetterMobParticlesMod.spawnWound(self, source, amount, false);
		} catch (Exception e) {
			BetterMobParticlesMod.logOnce("Failed to spawn wound particles", e);
		}
	}
}
*///? }
