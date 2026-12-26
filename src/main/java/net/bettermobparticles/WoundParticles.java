package net.bettermobparticles;

import net.bettermobparticles.compat.Compat;
import net.bettermobparticles.config.BetterMobParticlesConfig;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
//? if >=1.18.2 {
import net.minecraft.tags.EntityTypeTags;
//? }
//? if >=1.19.2 {
import net.minecraft.util.RandomSource;
//? }
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

//? if <1.19.2 {
/*import java.util.Random;
*///? }

public final class WoundParticles {
	private WoundParticles() {
	}

	private static final class Effect {
		final ParticleOptions particle;
		final double scatter;
		final float countScale;
		final float forceScale;
		final boolean risesUp;

		Effect(ParticleOptions particle, double scatter, float countScale, float forceScale, boolean risesUp) {
			this.particle = particle;
			this.scatter = scatter;
			this.countScale = countScale;
			this.forceScale = forceScale;
			this.risesUp = risesUp;
		}

		Effect(ParticleOptions particle, double scatter, float countScale) {
			this(particle, scatter, countScale, 1.0F, false);
		}
	}

	private static volatile Effect cachedBlood;

	private static Effect bloodEffect() {
		Effect e = cachedBlood;
		if (e == null) {
			e = new Effect(BetterMobParticlesMod.bloodParticle(), 0.55, 1.0F);
			cachedBlood = e;
		}
		return e;
	}

	private static final Effect FIRE = new Effect(ParticleTypes.FLAME, 0.40, 0.35F, 0.5F, false);
	private static final Effect EMBER = new Effect(ParticleTypes.LAVA, 0.30, 0.20F, 0.5F, false);
	private static final Effect BONE = new Effect(
			new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BONE_BLOCK.defaultBlockState()), 0.50, 0.8F);
	private static final Effect SLIME = new Effect(ParticleTypes.ITEM_SLIME, 0.60, 1.0F);
	private static final Effect METAL = new Effect(
			new BlockParticleOption(ParticleTypes.BLOCK, Blocks.IRON_BLOCK.defaultBlockState()), 0.85, 1.0F, 1.15F, false);
	private static final Effect METAL_SPARK = new Effect(ParticleTypes.CRIT, 0.9, 0.4F, 1.15F, false);
	//? if >=1.18.2 {
	private static final Effect SNOW = new Effect(ParticleTypes.SNOWFLAKE, 0.75, 1.0F);
	private static final Effect COPPER = new Effect(
			new BlockParticleOption(ParticleTypes.BLOCK, Blocks.RAW_COPPER_BLOCK.defaultBlockState()), 0.65, 0.7F);
	//? } else {
	/*private static final Effect SNOW = new Effect(ParticleTypes.ITEM_SNOWBALL, 0.75, 1.0F);
	private static final Effect COPPER = new Effect(
			new BlockParticleOption(ParticleTypes.BLOCK, Blocks.GOLD_BLOCK.defaultBlockState()), 0.65, 0.7F);
	*///? }
	private static final Effect WHITE = new Effect(ParticleTypes.WHITE_ASH, 0.60, 1.0F);
	//? if >=1.21 {
	private static final Effect AIR = new Effect(ParticleTypes.SMALL_GUST, 0.6, 0.6F, 0.8F, true);
	//? } else {
	/*private static final Effect AIR = new Effect(ParticleTypes.CLOUD, 0.6, 0.6F, 0.8F, true);
	*///? }
	//? if >=26.2 {
	private static final Effect SULFUR = new Effect(
			new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SULFUR.defaultBlockState()), 0.55, 1.0F);
	//? } else {
	/*private static final Effect SULFUR = new Effect(
			new BlockParticleOption(ParticleTypes.BLOCK, Blocks.YELLOW_CONCRETE_POWDER.defaultBlockState()), 0.55, 1.0F);
	*///? }
	//? if >=1.21.3 {
	private static final Effect WOOD = new Effect(
			new BlockParticleOption(ParticleTypes.BLOCK, Blocks.CREAKING_HEART.defaultBlockState()), 0.55, 0.8F);
	//? } else {
	/*private static final Effect WOOD = new Effect(
			new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DARK_OAK_LOG.defaultBlockState()), 0.55, 0.8F);
	*///? }

	public static void spawn(ServerLevel level, LivingEntity target, Vec3 at, Vec3 spray) {
		spawn(level, target, at, spray, 1.0F);
	}

	@FunctionalInterface
	public interface ParticleEmitter {
		void emit(ParticleOptions particle, double x, double y, double z, double vx, double vy, double vz);
	}

	public static void spawn(ServerLevel level, LivingEntity target, Vec3 at, Vec3 spray, float intensity) {
		spawnWithEmitter(Compat.random(level), target, at, spray, intensity, false,
				(particle, x, y, z, vx, vy, vz) -> level.sendParticles(particle, x, y, z, 0, vx, vy, vz, 1.0));
	}

	public static void spawnWithEmitter(
			//? if >=1.19.2 {
			RandomSource random,
			//? } else {
			/*Random random,
			*///? }
			LivingEntity target,
			Vec3 at,
			Vec3 spray,
			float intensity,
			boolean useBuiltinFallback,
			ParticleEmitter emitter) {
		BetterMobParticlesConfig config = BetterMobParticlesConfig.get();
		if (!config.enabled || config.particleCount <= 0) {
			return;
		}
		if (!isFinite(at) || !isFinite(spray)) {
			return;
		}

		Effect effect = effectFor(target, useBuiltinFallback);
		if (effect == null) {
			return;
		}

		Vec3 direction = effect.risesUp
				? new Vec3(0.0, 1.0, 0.0)
				: (spray.lengthSqr() > 1.0E-8 ? spray.normalize() : new Vec3(0.0, 1.0, 0.0));

		int count = Math.max(1, Math.round(config.particleCount * intensity));
		emit(random, effect, count, at, direction, config.force, emitter);
		if (effect == FIRE) {
			emit(random, EMBER, count, at, direction, config.force, emitter);
		} else if (effect == METAL) {
			emit(random, METAL_SPARK, count, at, direction, config.force, emitter);
		}
	}

	private static void emit(
			//? if >=1.19.2 {
			RandomSource random,
			//? } else {
			/*Random random,
			*///? }
			Effect effect,
			int baseCount,
			Vec3 at,
			Vec3 direction,
			float baseForce,
			ParticleEmitter emitter) {
		int count = Math.max(1, Math.round(baseCount * effect.countScale));
		Vec3 spray = direction.scale(baseForce * effect.forceScale);
		double cone = spray.length() * effect.scatter;
		for (int i = 0; i < count; i++) {
			Vec3 velocity = spray.scale(0.55 + random.nextDouble() * 0.9).add(
					(random.nextDouble() - 0.5) * cone,
					(random.nextDouble() - 0.5) * cone,
					(random.nextDouble() - 0.5) * cone);
			emitter.emit(
					effect.particle,
					at.x + (random.nextDouble() - 0.5) * 0.1,
					at.y + (random.nextDouble() - 0.5) * 0.1,
					at.z + (random.nextDouble() - 0.5) * 0.1,
					velocity.x, velocity.y, velocity.z);
		}
	}

	private static @Nullable Effect effectFor(LivingEntity target, boolean useBuiltinFallback) {
		if (Compat.isType(target, BetterMobParticlesMod.DOES_NOT_BLEED)) {
			return null;
		}
		if (Compat.isType(target, BetterMobParticlesMod.BLEEDS_FIRE)) {
			return FIRE;
		}
		if (Compat.isType(target, BetterMobParticlesMod.BLEEDS_BONE)) {
			return BONE;
		}
		if (Compat.isType(target, BetterMobParticlesMod.BLEEDS_SLIME)) {
			return SLIME;
		}
		if (Compat.isType(target, BetterMobParticlesMod.BLEEDS_METAL)) {
			return METAL;
		}
		if (Compat.isType(target, BetterMobParticlesMod.BLEEDS_COPPER)) {
			return COPPER;
		}
		if (Compat.isType(target, BetterMobParticlesMod.BLEEDS_SNOW)) {
			return SNOW;
		}
		if (Compat.isType(target, BetterMobParticlesMod.BLEEDS_WHITE)) {
			return WHITE;
		}
		if (Compat.isType(target, BetterMobParticlesMod.BLEEDS_AIR)) {
			return AIR;
		}
		if (Compat.isType(target, BetterMobParticlesMod.BLEEDS_SULFUR)) {
			return SULFUR;
		}
		if (Compat.isType(target, BetterMobParticlesMod.BLEEDS_WOOD)) {
			return WOOD;
		}
		if (useBuiltinFallback) {
			return builtinFallbackEffectFor(target);
		}
		return bloodEffect();
	}

	private static @Nullable Effect builtinFallbackEffectFor(LivingEntity target) {
		//? if >=1.18.2 {
		if (Compat.isType(target, EntityTypeTags.SKELETONS)) {
			return BONE;
		}
		//? }
		String path = Compat.entityTypePath(target.getType());
		switch (path) {
			case "armor_stand":
			case "ender_dragon":
			case "vex":
			case "allay":
			case "shulker":
			case "enderman":
				return null;
			case "skeleton":
			case "stray":
			case "wither_skeleton":
			case "bogged":
				return BONE;
			case "blaze":
			case "magma_cube":
			case "wither":
				return FIRE;
			case "slime":
				return SLIME;
			case "iron_golem":
				return METAL;
			case "copper_golem":
				return COPPER;
			case "snow_golem":
				return SNOW;
			case "ghast":
			case "happy_ghast":
				return WHITE;
			case "breeze":
				return AIR;
			case "sulfur_cube":
				return SULFUR;
			case "creaking":
				return WOOD;
			default:
				return bloodEffect();
		}
	}

	private static boolean isFinite(Vec3 v) {
		return Double.isFinite(v.x) && Double.isFinite(v.y) && Double.isFinite(v.z);
	}
}
