package net.bettermobparticles.client;

import net.bettermobparticles.BetterMobParticlesMod;
import net.bettermobparticles.WoundParticles;
import net.bettermobparticles.client.particle.BloodParticle;
import net.bettermobparticles.config.BetterMobParticlesConfig;
import net.bettermobparticles.network.ServerPresencePayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * Client-only fallback for multiplayer servers that do NOT have Better Mob Particles installed.
 *
 * <p>When the server has Better Mob Particles (including singleplayer and LAN),
 * {@link #hasServerMod()} is {@code true} and this fallback stays completely idle so the server's
 * authoritative particle packets run untouched with zero duplication.
 *
 * <p>On a vanilla / Paper / unmodded Fabric server, vanilla still sends
 * {@link ClientboundDamageEventPacket} for every non-blocked hit (including killing blows). We
 * read that packet locally and drive the exact same {@link WoundParticles} spray logic directly
 * into the client's particle engine.
 */
public final class ClientWoundFallback {
	private static volatile boolean serverParticleObserved;

	private ClientWoundFallback() {
	}

	public static boolean hasServerMod() {
		if (serverParticleObserved) {
			return true;
		}
		Minecraft client = Minecraft.getInstance();
		return client.getConnection() != null && ClientPlayNetworking.canSend(ServerPresencePayload.TYPE);
	}

	public static void markServerModDetected() {
		serverParticleObserved = true;
	}

	public static void clear() {
		serverParticleObserved = false;
	}

	public static void onDamageEvent(ClientLevel level, ClientboundDamageEventPacket packet) {
		if (level == null || hasServerMod()) {
			return;
		}
		BetterMobParticlesConfig config = BetterMobParticlesConfig.get();
		if (!config.enabled) {
			return;
		}

		try {
			Entity targetEntity = level.getEntity(packet.entityId());
			if (!(targetEntity instanceof LivingEntity target)) {
				return;
			}
			DamageSource source = packet.getSource(level);
			Entity direct = source.getDirectEntity();

			if (direct instanceof Projectile projectile) {
				spawnFromProjectile(level, target, projectile);
			} else if (direct instanceof LivingEntity attacker && attacker != target) {
				spawnFromMelee(level, target, attacker, config);
			} else if (source.is(DamageTypeTags.IS_PROJECTILE)) {
				// On vanilla servers the projectile entity is sometimes discarded and removed from
				// the client a tick before the damage event packet arrives; reconstruct the wound
				// spray from the packet's source position or shooter entity instead of dropping it.
				spawnFromDiscardedProjectile(level, target, source, packet);
			}
		} catch (Exception e) {
			BetterMobParticlesMod.logOnce("Client-only wound particle fallback failed", e);
		}
	}

	private static void spawnFromProjectile(ClientLevel level, LivingEntity target, Projectile projectile) {
		Vec3 velocity = projectile.getDeltaMovement();
		Vec3 direction = velocity.lengthSqr() > 1.0E-8 ? velocity.normalize().scale(-1.0) : new Vec3(0.0, 1.0, 0.0);
		spawnLocal(level, target, projectile.position(), direction.add(0.0, 0.05, 0.0), 1.0F);
	}

	private static void spawnFromDiscardedProjectile(
			ClientLevel level, LivingEntity target, DamageSource source, ClientboundDamageEventPacket packet) {
		Vec3 from = packet.sourcePosition().orElse(null);
		if (from == null && source.getEntity() != null) {
			from = source.getEntity().getEyePosition();
		}
		Vec3 chest = target.position().add(0.0, target.getBbHeight() * 0.6, 0.0);
		Vec3 outward;
		if (from != null) {
			Vec3 toShooter = from.subtract(chest);
			outward = toShooter.lengthSqr() > 1.0E-6 ? toShooter.normalize() : new Vec3(0.0, 1.0, 0.0);
		} else {
			outward = new Vec3(0.0, 1.0, 0.0);
		}
		Vec3 at = chest.add(outward.scale(target.getBbWidth() * 0.35));
		spawnLocal(level, target, at, outward.add(0.0, 0.05, 0.0), 1.0F);
	}

	private static void spawnFromMelee(
			ClientLevel level, LivingEntity target, LivingEntity attacker, BetterMobParticlesConfig config) {
		if (!config.melee.enabled) {
			return;
		}
		boolean sharp = isSharpWeapon(attacker.getMainHandItem());
		float intensity = 1.0F;
		if (!sharp) {
			if (level.getRandom().nextFloat() >= config.melee.barehandChance) {
				return;
			}
			intensity = 0.4F;
		}

		Vec3 toTarget = target.position().subtract(attacker.position());
		Vec3 facing = new Vec3(toTarget.x, 0.0, toTarget.z);
		Vec3 outward = facing.lengthSqr() > 1.0E-6 ? facing.normalize() : new Vec3(0.0, 0.0, 1.0);
		Vec3 at = target.position()
				.add(0.0, target.getBbHeight() * 0.6, 0.0)
				.subtract(outward.scale(target.getBbWidth() * 0.4));

		spawnLocal(level, target, at, outward.scale(-0.12).add(0.0, 0.05, 0.0), intensity);
	}

	private static boolean isSharpWeapon(ItemStack stack) {
		if (stack.isEmpty()) {
			return false;
		}
		return stack.is(BetterMobParticlesMod.DRAWS_BLOOD)
				|| stack.is(ItemTags.SHARP_WEAPON_ENCHANTABLE)
				|| stack.is(ItemTags.TRIDENT_ENCHANTABLE)
				|| stack.is(ItemTags.MACE_ENCHANTABLE)
				|| stack.is(ItemTags.PICKAXES)
				|| stack.is(ItemTags.SHOVELS)
				|| stack.is(ItemTags.HOES);
	}

	private static void spawnLocal(ClientLevel level, LivingEntity target, Vec3 at, Vec3 spray, float intensity) {
		WoundParticles.spawnWithEmitter(
				level.getRandom(),
				target,
				at,
				spray,
				intensity,
				true,
				(ParticleOptions particle, double x, double y, double z, double vx, double vy, double vz) -> {
					if (particle == BetterMobParticlesMod.BLOOD) {
						BloodParticle.spawnDirect(level, x, y, z, vx, vy, vz);
					} else {
						level.addParticle(particle, x, y, z, vx, vy, vz);
					}
				});
	}
}
