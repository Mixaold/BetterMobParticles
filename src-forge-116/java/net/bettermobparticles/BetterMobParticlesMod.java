package net.bettermobparticles;

import net.bettermobparticles.client.BetterMobParticlesClient116;
import net.bettermobparticles.config.BetterMobParticlesConfig;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particles.BasicParticleType;
import net.minecraft.particles.ParticleType;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.ITag;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Mod(BetterMobParticlesMod.MOD_ID)
public class BetterMobParticlesMod {
	public static final String MOD_ID = "bettermobparticles";
	public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

	public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES =
			DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, MOD_ID);
	public static final RegistryObject<BasicParticleType> BLOOD =
			PARTICLE_TYPES.register("blood", () -> new BasicParticleType(false));

	public static final ITag.INamedTag<EntityType<?>> DOES_NOT_BLEED = entityTag("does_not_bleed");
	public static final ITag.INamedTag<EntityType<?>> BLEEDS_FIRE = entityTag("bleeds_fire");
	public static final ITag.INamedTag<EntityType<?>> BLEEDS_BONE = entityTag("bleeds_bone");
	public static final ITag.INamedTag<EntityType<?>> BLEEDS_SLIME = entityTag("bleeds_slime");
	public static final ITag.INamedTag<EntityType<?>> BLEEDS_METAL = entityTag("bleeds_metal");
	public static final ITag.INamedTag<EntityType<?>> BLEEDS_SNOW = entityTag("bleeds_snow");
	public static final ITag.INamedTag<EntityType<?>> BLEEDS_COPPER = entityTag("bleeds_copper");
	public static final ITag.INamedTag<EntityType<?>> BLEEDS_WHITE = entityTag("bleeds_white");
	public static final ITag.INamedTag<EntityType<?>> BLEEDS_AIR = entityTag("bleeds_air");
	public static final ITag.INamedTag<EntityType<?>> BLEEDS_SULFUR = entityTag("bleeds_sulfur");
	public static final ITag.INamedTag<EntityType<?>> BLEEDS_WOOD = entityTag("bleeds_wood");
	public static final ITag.INamedTag<Item> DRAWS_BLOOD = ItemTags.createOptional(new ResourceLocation(MOD_ID, "draws_blood"));

	private static ITag.INamedTag<EntityType<?>> entityTag(String name) {
		return EntityTypeTags.createOptional(new ResourceLocation(MOD_ID, name));
	}

	private static final Set<String> LOGGED_ONCE = ConcurrentHashMap.newKeySet();

	public static void logOnce(String message, Throwable error) {
		if (LOGGED_ONCE.add(message)) {
			LOGGER.error("[{}] {} (further occurrences suppressed)", MOD_ID, message, error);
		}
	}

	public BetterMobParticlesMod() {
		BetterMobParticlesConfig.load();
		PARTICLE_TYPES.register(FMLJavaModLoadingContext.get().getModEventBus());
		MinecraftForge.EVENT_BUS.addListener(BetterMobParticlesMod::onForgeDamage);
		MinecraftForge.EVENT_BUS.addListener(BetterMobParticlesMod::onForgeDeath);
		if (FMLEnvironment.dist == Dist.CLIENT) {
			BetterMobParticlesClient116.init(FMLJavaModLoadingContext.get().getModEventBus());
		}
		LOGGER.info("Better Mob Particles initialized (Forge 1.16.5)");
	}

	private static void onForgeDamage(LivingDamageEvent event) {
		try {
			LivingEntity entity = event.getEntityLiving();
			if (entity != null && !entity.isDeadOrDying()) {
				spawnWound(entity, event.getSource(), event.getAmount());
			}
		} catch (Exception e) {
			logOnce("Failed to spawn wound particles", e);
		}
	}

	private static void onForgeDeath(LivingDeathEvent event) {
		try {
			LivingEntity entity = event.getEntityLiving();
			if (entity != null) {
				spawnWound(entity, event.getSource(), 1.0F);
			}
		} catch (Exception e) {
			logOnce("Failed to spawn wound particles on a killing blow", e);
		}
	}

	private static void spawnWound(LivingEntity target, DamageSource source, float damageTaken) {
		if (damageTaken <= 0.0F || !(target.level instanceof ServerWorld)) {
			return;
		}
		ServerWorld level = (ServerWorld) target.level;
		BetterMobParticlesConfig config = BetterMobParticlesConfig.get();
		if (!config.enabled) {
			return;
		}
		Entity direct = source.getDirectEntity();
		if (direct instanceof ProjectileEntity) {
			ProjectileEntity projectile = (ProjectileEntity) direct;
			Vector3d velocity = projectile.getDeltaMovement();
			Vector3d dir = velocity.lengthSqr() > 1.0E-8 ? velocity.normalize().scale(-1.0) : new Vector3d(0.0, 1.0, 0.0);
			WoundParticles.spawn(level, target, projectile.position(), dir.add(0.0, 0.05, 0.0), 1.0F);
		} else if (direct instanceof LivingEntity && direct != target) {
			if (!config.melee.enabled) {
				return;
			}
			LivingEntity attacker = (LivingEntity) direct;
			ItemStack held = attacker.getMainHandItem();
			boolean sharp = !held.isEmpty() && DRAWS_BLOOD.contains(held.getItem());
			float intensity = 1.0F;
			if (!sharp) {
				if (level.random.nextFloat() >= config.melee.barehandChance) {
					return;
				}
				intensity = 0.4F;
			}
			Vector3d toTarget = target.position().subtract(attacker.position());
			Vector3d facing = new Vector3d(toTarget.x, 0.0, toTarget.z);
			Vector3d outward = facing.lengthSqr() > 1.0E-6 ? facing.normalize() : new Vector3d(0.0, 0.0, 1.0);
			Vector3d at = target.position()
					.add(0.0, target.getBbHeight() * 0.6, 0.0)
					.subtract(outward.scale(target.getBbWidth() * 0.4));
			WoundParticles.spawn(level, target, at, outward.scale(-0.12).add(0.0, 0.05, 0.0), intensity);
		}
	}
}
