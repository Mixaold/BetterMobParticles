package net.bettermobparticles;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.bettermobparticles.compat.Compat;
import net.bettermobparticles.config.BetterMobParticlesConfig;
import org.jspecify.annotations.Nullable;

/**
 * Picks and spawns the "wound" particles for a hit on a living entity, from any source of damage.
 *
 * <p>Not everything bleeds red, and spraying blood off a skeleton looks worse than spraying nothing.
 * What a given mob throws off is chosen by entity type tags rather than a hardcoded list, so a
 * datapack can correct this mod's guesses and cover modded mobs without a code change. Everything
 * except actual blood reuses a vanilla particle or a vanilla block's own texture, so no extra
 * textures are needed beyond the blood droplet itself.
 */
public final class WoundParticles {
	private WoundParticles() {
	}

	/**
	 * @param scatter width of the cone, as a FRACTION of the throw force - an absolute value makes
	 *                a hard throw come out as a thin line and a soft one as a shapeless blob
	 * @param countScale how much of the configured droplet count this effect uses
	 * @param forceScale multiplies the configured throw force for this effect specifically, so one
	 *                    mob can be tuned weaker or stronger without touching the global slider
	 * @param risesUp ignores the caller's wound direction and always throws straight up - for
	 *                 things that are not "bleeding" from a wound at all (a breeze's air burst)
	 */
	private record Effect(ParticleOptions particle, double scatter, float countScale, float forceScale, boolean risesUp) {
		Effect(ParticleOptions particle, double scatter, float countScale) {
			this(particle, scatter, countScale, 1.0F, false);
		}
	}

	private static final Effect BLOOD = new Effect(BetterMobParticlesMod.BLOOD, 0.55, 1.0F);
	// Blaze: noticeably toned down (forceScale + smaller cone + fewer particles) - a full-strength
	// blood-sized burst read as far too aggressive for what should be a small puff of embers.
	private static final Effect FIRE = new Effect(ParticleTypes.FLAME, 0.40, 0.35F, 0.5F, false);
	private static final Effect EMBER = new Effect(ParticleTypes.LAVA, 0.30, 0.20F, 0.5F, false);
	private static final Effect BONE = new Effect(
			new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BONE_BLOCK.defaultBlockState()), 0.50, 0.8F);
	private static final Effect SLIME = new Effect(ParticleTypes.ITEM_SLIME, 0.60, 1.0F);
	// Iron golem: bigger and wider than the other "block crumb" effects - a mob that size deserves
	// a more noticeable clang, not the same handful of specks a zombie's helmet would shed.
	private static final Effect METAL = new Effect(
			new BlockParticleOption(ParticleTypes.BLOCK, Blocks.IRON_BLOCK.defaultBlockState()), 0.85, 1.0F, 1.15F, false);
	private static final Effect METAL_SPARK = new Effect(ParticleTypes.CRIT, 0.9, 0.4F, 1.15F, false);
	private static final Effect SNOW = new Effect(ParticleTypes.SNOWFLAKE, 0.75, 1.0F);
	private static final Effect COPPER = new Effect(
			new BlockParticleOption(ParticleTypes.BLOCK, Blocks.RAW_COPPER_BLOCK.defaultBlockState()), 0.65, 0.7F);
	// Ghast / Happy Ghast: a gas-and-cloud creature, not flesh - white ash instead of red droplets.
	private static final Effect WHITE = new Effect(ParticleTypes.WHITE_ASH, 0.60, 1.0F);
	// Breeze: not a wound at all - a puff of air, always thrown straight up regardless of which
	// way the hit came from. Deliberately SMALL_GUST, not the plain GUST vanilla uses for a wind
	// charge's actual attack - that one is sized and paced for a dramatic single burst, and looks
	// oversized and out of place fired repeatedly as wound debris.
	private static final Effect AIR = new Effect(ParticleTypes.SMALL_GUST, 0.6, 0.6F, 0.8F, true);
	// Version gap (docs/port-notes.md): Blocks.SULFUR does not exist before 26.2 (verified via
	// javap - absent on every 1.21.1-1.21.11 node's Blocks class) because the sulfur_cube mob it
	// is themed after does not exist yet either, so this branch is unreachable through the
	// built-in bleeds_sulfur tag pre-26.2. A datapack COULD still route an existing 1.21.x mob
	// into bleeds_sulfur, so the effect stays wired up rather than deleted, with a yellow-powder
	// stand-in texture until the real block exists.
	//? if >=26.2 {
	private static final Effect SULFUR = new Effect(
			new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SULFUR.defaultBlockState()), 0.55, 1.0F);
	//? } else {
	/*private static final Effect SULFUR = new Effect(
			new BlockParticleOption(ParticleTypes.BLOCK, Blocks.YELLOW_CONCRETE_POWDER.defaultBlockState()), 0.55, 1.0F);
	*///? }
	// Creaking: a walking, grey-barked construct - its own heart block's texture reads as the
	// closest vanilla match for "wood, but the color of this specific mob".
	// Version gap (docs/port-notes.md): Blocks.CREAKING_HEART does not exist on the 1.21.1 node
	// (verified via javap - present from 1.21.3 onward). Same reasoning as SULFUR above: the
	// creaking mob doesn't exist on 1.21.1 either, so this is unreachable through the built-in
	// tag there, but a datapack could still reach it - dark oak log stands in until 1.21.3.
	//? if >=1.21.3 {
	private static final Effect WOOD = new Effect(
			new BlockParticleOption(ParticleTypes.BLOCK, Blocks.CREAKING_HEART.defaultBlockState()), 0.55, 0.8F);
	//? } else {
	/*private static final Effect WOOD = new Effect(
			new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DARK_OAK_LOG.defaultBlockState()), 0.55, 0.8F);
	*///? }

	/**
	 * @param spray direction the debris should be thrown in, normally back out along whatever hit
	 *              the entity; length is ignored - see {@link BetterMobParticlesConfig#force}
	 */
	public static void spawn(ServerLevel level, LivingEntity target, Vec3 at, Vec3 spray) {
		spawn(level, target, at, spray, 1.0F);
	}

	@FunctionalInterface
	public interface ParticleEmitter {
		void emit(ParticleOptions particle, double x, double y, double z, double vx, double vy, double vz);
	}

	/**
	 * @param intensity scales how much comes out - a bare fist opens far less than a blade
	 */
	public static void spawn(ServerLevel level, LivingEntity target, Vec3 at, Vec3 spray, float intensity) {
		spawnWithEmitter(level.getRandom(), target, at, spray, intensity, false,
				(particle, x, y, z, vx, vy, vz) -> level.sendParticles(particle, x, y, z, 0, vx, vy, vz, 1.0));
	}

	/**
	 * Shared directional wound-spray generator used both server-side ({@link ServerLevel#sendParticles})
	 * and client-side when running in client-only fallback mode on an unmodded server.
	 */
	public static void spawnWithEmitter(
			RandomSource random,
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

		// Callers pass a direction; how hard it is thrown is one setting, in one place, so tuning
		// the look does not mean hunting down a magic number at every call site.
		Vec3 direction = effect.risesUp()
				? new Vec3(0.0, 1.0, 0.0)
				: (spray.lengthSqr() > 1.0E-8 ? spray.normalize() : new Vec3(0.0, 1.0, 0.0));

		int count = Math.max(1, Math.round(config.particleCount * intensity));
		emit(random, effect, count, at, direction, config.force, emitter);
		if (effect == FIRE) {
			// A few heavier embers among the flames so a blaze hit reads as sparks knocked loose
			// rather than as the mob simply being on fire.
			emit(random, EMBER, count, at, direction, config.force, emitter);
		} else if (effect == METAL) {
			// A couple of bright sparks alongside the crumbs, the same "two effects at once" trick
			// used for fire above - iron-on-iron should flash, not just shed dust.
			emit(random, METAL_SPARK, count, at, direction, config.force, emitter);
		}
	}

	/**
	 * Emits droplet by droplet with a count of ZERO on the server (so each velocity vector is
	 * preserved) or directly into the local particle engine in client-only fallback mode.
	 */
	private static void emit(
			RandomSource random,
			Effect effect,
			int baseCount,
			Vec3 at,
			Vec3 direction,
			float baseForce,
			ParticleEmitter emitter) {
		int count = Math.max(1, Math.round(baseCount * effect.countScale()));
		Vec3 spray = direction.scale(baseForce * effect.forceScale());
		// Cone width scales with the throw, so turning the force up widens the spray instead of
		// stretching it into a thin line.
		double cone = spray.length() * effect.scatter();
		for (int i = 0; i < count; i++) {
			// Each droplet also gets its own share of the force - a real spurt has fast leaders
			// and slow stragglers, not one uniform speed.
			Vec3 velocity = spray.scale(0.55 + random.nextDouble() * 0.9).add(
					(random.nextDouble() - 0.5) * cone,
					(random.nextDouble() - 0.5) * cone,
					(random.nextDouble() - 0.5) * cone);
			emitter.emit(
					effect.particle(),
					at.x + (random.nextDouble() - 0.5) * 0.1,
					at.y + (random.nextDouble() - 0.5) * 0.1,
					at.z + (random.nextDouble() - 0.5) * 0.1,
					velocity.x, velocity.y, velocity.z);
		}
	}

	private static @Nullable Effect effectFor(LivingEntity target, boolean useBuiltinFallback) {
		// Compat.isType(...) rather than target.is(tag) directly: see Compat.isType's javadoc -
		// which of Entity.is(TagKey) / EntityType.is(TagKey) compiles is version-dependent.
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
		return BLOOD;
	}

	/**
	 * Built-in mirror of the mod's default entity-type tags for unmodded servers that never send
	 * {@code bettermobparticles:*} tags to the client.
	 */
	private static @Nullable Effect builtinFallbackEffectFor(LivingEntity target) {
		if (Compat.isType(target, EntityTypeTags.SKELETONS)) {
			return BONE;
		}
		String path = BuiltInRegistries.ENTITY_TYPE.getKey(target.getType()).getPath();
		return switch (path) {
			case "armor_stand", "ender_dragon", "vex", "allay", "shulker", "enderman" -> null;
			case "blaze", "magma_cube", "wither" -> FIRE;
			case "slime" -> SLIME;
			case "iron_golem" -> METAL;
			case "copper_golem" -> COPPER;
			case "snow_golem" -> SNOW;
			case "ghast", "happy_ghast" -> WHITE;
			case "breeze" -> AIR;
			case "sulfur_cube" -> SULFUR;
			case "creaking" -> WOOD;
			default -> BLOOD;
		};
	}

	private static boolean isFinite(Vec3 v) {
		return Double.isFinite(v.x) && Double.isFinite(v.y) && Double.isFinite(v.z);
	}
}
