package net.bettermobparticles.mixin;

// 1.21.1 node (Minecraft 1.21-1.21.1) only: a stand-in for Fabric API's
// ServerLivingEntityEvents.AFTER_DAMAGE, which this node cannot call because it is compiled against
// (and declares) the Fabric API floor for Minecraft 1.21, 0.102.0+1.21 - and that build has no
// AFTER_DAMAGE. (Later 1.21.1 builds such as 0.116.17+1.21.1 do have it, but requiring them would
// raise the node's Fabric API floor - see docs/port-notes.md.)
//
// This is a copy of Fabric API's OWN 1.21.1 implementation of that event (fabric-entity-events-v1
// 1.8.0, shipped in fabric-api 0.116.17+1.21.1, LivingEntityMixin#afterDamage), so it behaves
// identically to AFTER_DAMAGE on every other node:
//   - injected at TAIL of LivingEntity.hurt(DamageSource, float) - i.e. only a hit that went through
//     vanilla's whole damage path, never one of its early "return false" exits (invulnerable,
//     client side, already dead, fire resistance, weaker hit during invulnerability frames);
//   - skipped when the entity is dead or dying after the hit - the killing blow is AFTER_DEATH's
//     job (registered on every node), so firing here too would draw that wound twice;
//   - damageTaken = hurt()'s `amount` as vanilla left it at TAIL (after shield/freeze/helmet, before
//     armor), baseDamageTaken = the original amount (first float local), blocked = vanilla's own
//     "blocked by shield" local (first boolean local). Locals captured exactly as Fabric does,
//     CAPTURE_FAILHARD, so a changed method shape fails loudly at startup instead of silently.
// Inactive (commented out) on every other node, including the checked-in 26.2 form.
//? if <1.21.2 {
/*import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.bettermobparticles.BetterMobParticlesMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin(LivingEntity.class)
public abstract class LivingEntityDamageMixin {
	@Inject(method = "hurt", at = @At("TAIL"), locals = LocalCapture.CAPTURE_FAILHARD)
	private void bettermobparticles$afterDamage(DamageSource source, float damageTaken, CallbackInfoReturnable<Boolean> cir,
			float baseDamageTaken, boolean blocked) {
		LivingEntity self = (LivingEntity) (Object) this;
		if (self.isDeadOrDying()) {
			return;
		}
		try {
			BetterMobParticlesMod.spawnWound(self, source, damageTaken, blocked);
		} catch (Exception e) {
			BetterMobParticlesMod.logOnce("Failed to spawn wound particles", e);
		}
	}
}
*///? }
