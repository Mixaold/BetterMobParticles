package net.bettermobparticles;

import net.bettermobparticles.config.BetterMobParticlesConfig;
import net.minecraft.block.Blocks;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.server.ServerWorld;

import java.util.Random;

public final class WoundParticles {
	private WoundParticles() {}

	private static final class Effect {
		final IParticleData particle;
		final double scatter;
		final float countScale;
		final float forceScale;
		final boolean risesUp;

		Effect(IParticleData particle, double scatter, float countScale, float forceScale, boolean risesUp) {
			this.particle = particle;
			this.scatter = scatter;
			this.countScale = countScale;
			this.forceScale = forceScale;
			this.risesUp = risesUp;
		}

		Effect(IParticleData particle, double scatter, float countScale) {
			this(particle, scatter, countScale, 1.0F, false);
		}
	}

	private static volatile Effect cachedBlood;
	private static Effect bloodEffect() {
		Effect e = cachedBlood;
		if (e == null) {
			e = new Effect(BetterMobParticlesMod.BLOOD.get(), 0.55, 1.0F);
			cachedBlood = e;
		}
		return e;
	}

	private static final Effect FIRE = new Effect(ParticleTypes.FLAME, 0.40, 0.35F, 0.5F, false);
	private static final Effect EMBER = new Effect(ParticleTypes.LAVA, 0.30, 0.20F, 0.5F, false);
	private static final Effect BONE = new Effect(new BlockParticleData(ParticleTypes.BLOCK, Blocks.BONE_BLOCK.defaultBlockState()), 0.50, 0.8F);
	private static final Effect SLIME = new Effect(ParticleTypes.ITEM_SLIME, 0.60, 1.0F);
	private static final Effect METAL = new Effect(new BlockParticleData(ParticleTypes.BLOCK, Blocks.IRON_BLOCK.defaultBlockState()), 0.85, 1.0F, 1.15F, false);
	private static final Effect METAL_SPARK = new Effect(ParticleTypes.CRIT, 0.9, 0.4F, 1.15F, false);
	private static final Effect SNOW = new Effect(ParticleTypes.ITEM_SNOWBALL, 0.75, 1.0F);
	private static final Effect COPPER = new Effect(new BlockParticleData(ParticleTypes.BLOCK, Blocks.GOLD_BLOCK.defaultBlockState()), 0.65, 0.7F);
	private static final Effect WHITE = new Effect(ParticleTypes.WHITE_ASH, 0.60, 1.0F);
	private static final Effect AIR = new Effect(ParticleTypes.CLOUD, 0.6, 0.6F, 0.8F, true);
	private static final Effect SULFUR = new Effect(new BlockParticleData(ParticleTypes.BLOCK, Blocks.YELLOW_CONCRETE_POWDER.defaultBlockState()), 0.55, 1.0F);
	private static final Effect WOOD = new Effect(new BlockParticleData(ParticleTypes.BLOCK, Blocks.DARK_OAK_LOG.defaultBlockState()), 0.55, 0.8F);

	public static void spawn(ServerWorld level, LivingEntity target, Vector3d at, Vector3d spray, float intensity) {
		BetterMobParticlesConfig config = BetterMobParticlesConfig.get();
		if (!config.enabled || config.particleCount <= 0) return;
		if (!isFinite(at) || !isFinite(spray)) return;
		Effect effect = effectFor(target);
		if (effect == null) return;

		Vector3d dir = effect.risesUp ? new Vector3d(0.0, 1.0, 0.0)
				: (spray.lengthSqr() > 1.0E-8 ? spray.normalize() : new Vector3d(0.0, 1.0, 0.0));
		int count = Math.max(1, Math.round(config.particleCount * intensity));
		emit(level, level.random, effect, count, at, dir, config.force);
		if (effect == FIRE) emit(level, level.random, EMBER, count, at, dir, config.force);
		else if (effect == METAL) emit(level, level.random, METAL_SPARK, count, at, dir, config.force);
	}

	private static void emit(ServerWorld level, Random random, Effect effect, int baseCount, Vector3d at, Vector3d dir, float baseForce) {
		int count = Math.max(1, Math.round(baseCount * effect.countScale));
		Vector3d spray = dir.scale(baseForce * effect.forceScale);
		double cone = spray.length() * effect.scatter;
		for (int i = 0; i < count; i++) {
			Vector3d vel = spray.scale(0.55 + random.nextDouble() * 0.9).add(
					(random.nextDouble() - 0.5) * cone,
					(random.nextDouble() - 0.5) * cone,
					(random.nextDouble() - 0.5) * cone);
			level.sendParticles(effect.particle,
					at.x + (random.nextDouble() - 0.5) * 0.1,
					at.y + (random.nextDouble() - 0.5) * 0.1,
					at.z + (random.nextDouble() - 0.5) * 0.1,
					0, vel.x, vel.y, vel.z, 1.0);
		}
	}

	private static Effect effectFor(LivingEntity target) {
		if (target.getType().is(BetterMobParticlesMod.DOES_NOT_BLEED)) return null;
		if (target.getType().is(BetterMobParticlesMod.BLEEDS_FIRE)) return FIRE;
		if (target.getType().is(BetterMobParticlesMod.BLEEDS_BONE)) return BONE;
		if (target.getType().is(BetterMobParticlesMod.BLEEDS_SLIME)) return SLIME;
		if (target.getType().is(BetterMobParticlesMod.BLEEDS_METAL)) return METAL;
		if (target.getType().is(BetterMobParticlesMod.BLEEDS_COPPER)) return COPPER;
		if (target.getType().is(BetterMobParticlesMod.BLEEDS_SNOW)) return SNOW;
		if (target.getType().is(BetterMobParticlesMod.BLEEDS_WHITE)) return WHITE;
		if (target.getType().is(BetterMobParticlesMod.BLEEDS_AIR)) return AIR;
		if (target.getType().is(BetterMobParticlesMod.BLEEDS_SULFUR)) return SULFUR;
		if (target.getType().is(BetterMobParticlesMod.BLEEDS_WOOD)) return WOOD;
		return bloodEffect();
	}

	private static boolean isFinite(Vector3d v) {
		return Double.isFinite(v.x) && Double.isFinite(v.y) && Double.isFinite(v.z);
	}
}
