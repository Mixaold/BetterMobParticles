package net.bettermobparticles.mixin;

// Fallback for the 1.21.1 node (Minecraft 1.21-1.21.1) only: Fabric API never shipped
// ServerLivingEntityEvents.AFTER_DAMAGE for these versions - verified via javap against every
// fabric-entity-events-v1 module in dependency-table.md's range (present starting 0.106.1+1.21.2,
// absent from 0.102.0+1.21 and both 0.116.12+1.21.1 / 0.116.17+1.21.1 builds - the newest Fabric
// API ever published for 1.21.1). Without this, F1/F3/F4/F5 (every non-lethal-hit particle) would
// be silently lost on this node; AFTER_DEATH (the killing-blow path, F2) is unaffected since it IS
// present in 0.102.0+1.21. This mixin reproduces AFTER_DAMAGE's observable effect directly against
// vanilla's own LivingEntity.hurt(DamageSource, float) instead: health lost = damageTaken (a
// health before/after diff, measuring the real outcome rather than vanilla's internal working
// value), and LivingEntity.isDamageSourceBlocked(DamageSource) (public on 1.21.1, the same check
// vanilla's own hurt() uses internally) = blocked. See docs/port-notes.md - flagged there as the
// one mixin in this otherwise mixin-free mod, and as needing rig verification since it cannot be
// runtime-tested from here. Inactive (commented out) on every other node, including the checked-in
// 26.2 form, since 26.2 does not satisfy "<1.21.2".
//? if <1.21.2 {
/*import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.bettermobparticles.BetterMobParticlesMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityDamageMixin {
	@Unique
	private float bettermobparticles$preHurtHealth;
	@Unique
	private boolean bettermobparticles$preHurtBlocked;

	@Inject(method = "hurt", at = @At("HEAD"))
	private void bettermobparticles$captureBeforeHurt(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
		LivingEntity self = (LivingEntity) (Object) this;
		this.bettermobparticles$preHurtHealth = self.getHealth();
		this.bettermobparticles$preHurtBlocked = self.isDamageSourceBlocked(source);
	}

	// AFTER_DAMAGE fires regardless of outcome on the versions that have it, but hurt() returning
	// false here (invulnerable, already dead, creative mode, disallowed damage type, ...) means
	// nothing actually happened to the entity - there is no wound to draw, so skip those.
	@Inject(method = "hurt", at = @At("RETURN"))
	private void bettermobparticles$afterHurt(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
		if (!Boolean.TRUE.equals(cir.getReturnValue())) {
			return;
		}
		LivingEntity self = (LivingEntity) (Object) this;
		float damageTaken = Math.max(0.0F, this.bettermobparticles$preHurtHealth - self.getHealth());
		try {
			BetterMobParticlesMod.spawnWound(self, source, damageTaken, this.bettermobparticles$preHurtBlocked);
		} catch (Exception e) {
			BetterMobParticlesMod.logOnce("Failed to spawn wound particles (1.21.1 mixin fallback)", e);
		}
	}
}
*///? }
