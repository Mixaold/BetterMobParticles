package net.bettermobparticles;

//? if fabric {
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Registry;
//? }
//? if fabric && >=1.19.2 {
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
//? }
//? if fabric && >=1.21 {
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.bettermobparticles.network.ServerPresencePayload;
//? }
//? if fabric && >=1.20.1 {
import net.minecraft.core.registries.BuiltInRegistries;
//? }
//? if forge {
/*import net.bettermobparticles.client.BetterMobParticlesModClient;
import net.minecraft.core.particles.ParticleType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
*///? }
//? if neoforge {
/*import net.bettermobparticles.client.BetterMobParticlesModClient;
import net.minecraft.core.particles.ParticleType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
*///? }
//? if neoforge && >=1.21 {
/*import net.neoforged.fml.ModContainer;
*///? }

import net.bettermobparticles.compat.Compat;
import net.bettermobparticles.config.BetterMobParticlesConfig;
import net.minecraft.core.particles.SimpleParticleType;
//? if >=1.20.1 {
import net.minecraft.core.registries.Registries;
//? } else if >=1.18.2 {
/*import net.minecraft.core.Registry;
*///? }
import net.minecraft.server.level.ServerLevel;
//? if fabric && <1.18.2 {
/*import net.fabricmc.fabric.api.tag.TagRegistry;
import net.minecraft.tags.Tag;
*///? } else if forge && <1.18.2 {
/*import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.Tag;
*///? } else if >=1.18.2 {
import net.minecraft.tags.TagKey;
//? }
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

//? if forge || neoforge {
/*@Mod(BetterMobParticlesMod.MOD_ID)
public class BetterMobParticlesMod {
*///? } else {
public class BetterMobParticlesMod implements ModInitializer {
//? }
	public static final String MOD_ID = "bettermobparticles";

	public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

	//? if fabric && >=1.20.1 {
	public static final SimpleParticleType BLOOD = Registry.register(
			BuiltInRegistries.PARTICLE_TYPE, Compat.id(MOD_ID, "blood"), FabricParticleTypes.simple());
	//? } else if fabric {
	/*public static final SimpleParticleType BLOOD = Registry.register(
			Registry.PARTICLE_TYPE, Compat.id(MOD_ID, "blood"), FabricParticleTypes.simple());
	*///? } else if forge {
	/*public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES =
			DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, MOD_ID);
	public static final RegistryObject<SimpleParticleType> BLOOD_HOLDER =
			PARTICLE_TYPES.register("blood", () -> new SimpleParticleType(false) {});
	*///? } else if neoforge {
	/*public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES =
			DeferredRegister.create(Registries.PARTICLE_TYPE, MOD_ID);
	public static final DeferredHolder<ParticleType<?>, SimpleParticleType> BLOOD_HOLDER =
			PARTICLE_TYPES.register("blood", () -> new SimpleParticleType(false));
	*///? }

	public static SimpleParticleType bloodParticle() {
		//? if fabric {
		return BLOOD;
		//? } else {
		/*return BLOOD_HOLDER.get();
		*///? }
	}

	//? if >=1.20.1 {
	public static final TagKey<EntityType<?>> DOES_NOT_BLEED = entityTag("does_not_bleed");
	public static final TagKey<EntityType<?>> BLEEDS_FIRE = entityTag("bleeds_fire");
	public static final TagKey<EntityType<?>> BLEEDS_BONE = entityTag("bleeds_bone");
	public static final TagKey<EntityType<?>> BLEEDS_SLIME = entityTag("bleeds_slime");
	public static final TagKey<EntityType<?>> BLEEDS_METAL = entityTag("bleeds_metal");
	public static final TagKey<EntityType<?>> BLEEDS_SNOW = entityTag("bleeds_snow");
	public static final TagKey<EntityType<?>> BLEEDS_COPPER = entityTag("bleeds_copper");
	public static final TagKey<EntityType<?>> BLEEDS_WHITE = entityTag("bleeds_white");
	public static final TagKey<EntityType<?>> BLEEDS_AIR = entityTag("bleeds_air");
	public static final TagKey<EntityType<?>> BLEEDS_SULFUR = entityTag("bleeds_sulfur");
	public static final TagKey<EntityType<?>> BLEEDS_WOOD = entityTag("bleeds_wood");
	public static final TagKey<Item> DRAWS_BLOOD = TagKey.create(Registries.ITEM, Compat.id(MOD_ID, "draws_blood"));

	private static TagKey<EntityType<?>> entityTag(String name) {
		return TagKey.create(Registries.ENTITY_TYPE, Compat.id(MOD_ID, name));
	}
	//? } else if >=1.18.2 {
	/*public static final TagKey<EntityType<?>> DOES_NOT_BLEED = entityTag("does_not_bleed");
	public static final TagKey<EntityType<?>> BLEEDS_FIRE = entityTag("bleeds_fire");
	public static final TagKey<EntityType<?>> BLEEDS_BONE = entityTag("bleeds_bone");
	public static final TagKey<EntityType<?>> BLEEDS_SLIME = entityTag("bleeds_slime");
	public static final TagKey<EntityType<?>> BLEEDS_METAL = entityTag("bleeds_metal");
	public static final TagKey<EntityType<?>> BLEEDS_SNOW = entityTag("bleeds_snow");
	public static final TagKey<EntityType<?>> BLEEDS_COPPER = entityTag("bleeds_copper");
	public static final TagKey<EntityType<?>> BLEEDS_WHITE = entityTag("bleeds_white");
	public static final TagKey<EntityType<?>> BLEEDS_AIR = entityTag("bleeds_air");
	public static final TagKey<EntityType<?>> BLEEDS_SULFUR = entityTag("bleeds_sulfur");
	public static final TagKey<EntityType<?>> BLEEDS_WOOD = entityTag("bleeds_wood");
	public static final TagKey<Item> DRAWS_BLOOD = TagKey.create(Registry.ITEM_REGISTRY, Compat.id(MOD_ID, "draws_blood"));

	private static TagKey<EntityType<?>> entityTag(String name) {
		return TagKey.create(Registry.ENTITY_TYPE_REGISTRY, Compat.id(MOD_ID, name));
	}
	*///? } else if fabric {
	/*public static final Tag<EntityType<?>> DOES_NOT_BLEED = entityTag("does_not_bleed");
	public static final Tag<EntityType<?>> BLEEDS_FIRE = entityTag("bleeds_fire");
	public static final Tag<EntityType<?>> BLEEDS_BONE = entityTag("bleeds_bone");
	public static final Tag<EntityType<?>> BLEEDS_SLIME = entityTag("bleeds_slime");
	public static final Tag<EntityType<?>> BLEEDS_METAL = entityTag("bleeds_metal");
	public static final Tag<EntityType<?>> BLEEDS_SNOW = entityTag("bleeds_snow");
	public static final Tag<EntityType<?>> BLEEDS_COPPER = entityTag("bleeds_copper");
	public static final Tag<EntityType<?>> BLEEDS_WHITE = entityTag("bleeds_white");
	public static final Tag<EntityType<?>> BLEEDS_AIR = entityTag("bleeds_air");
	public static final Tag<EntityType<?>> BLEEDS_SULFUR = entityTag("bleeds_sulfur");
	public static final Tag<EntityType<?>> BLEEDS_WOOD = entityTag("bleeds_wood");
	public static final Tag<Item> DRAWS_BLOOD = TagRegistry.item(Compat.id(MOD_ID, "draws_blood"));

	private static Tag<EntityType<?>> entityTag(String name) {
		return TagRegistry.entityType(Compat.id(MOD_ID, name));
	}
	*///? } else {
	/*public static final Tag<EntityType<?>> DOES_NOT_BLEED = entityTag("does_not_bleed");
	public static final Tag<EntityType<?>> BLEEDS_FIRE = entityTag("bleeds_fire");
	public static final Tag<EntityType<?>> BLEEDS_BONE = entityTag("bleeds_bone");
	public static final Tag<EntityType<?>> BLEEDS_SLIME = entityTag("bleeds_slime");
	public static final Tag<EntityType<?>> BLEEDS_METAL = entityTag("bleeds_metal");
	public static final Tag<EntityType<?>> BLEEDS_SNOW = entityTag("bleeds_snow");
	public static final Tag<EntityType<?>> BLEEDS_COPPER = entityTag("bleeds_copper");
	public static final Tag<EntityType<?>> BLEEDS_WHITE = entityTag("bleeds_white");
	public static final Tag<EntityType<?>> BLEEDS_AIR = entityTag("bleeds_air");
	public static final Tag<EntityType<?>> BLEEDS_SULFUR = entityTag("bleeds_sulfur");
	public static final Tag<EntityType<?>> BLEEDS_WOOD = entityTag("bleeds_wood");
	public static final Tag<Item> DRAWS_BLOOD = ItemTags.createOptional(Compat.id(MOD_ID, "draws_blood"));

	private static Tag<EntityType<?>> entityTag(String name) {
		return EntityTypeTags.createOptional(Compat.id(MOD_ID, name));
	}
	*///? }

	private static final Set<String> LOGGED_ONCE = ConcurrentHashMap.newKeySet();

	public static void logOnce(String message, Throwable error) {
		if (LOGGED_ONCE.add(message)) {
			LOGGER.error("[{}] {} (further occurrences suppressed)", MOD_ID, message, error);
		}
	}

	//? if fabric && >=1.21.2 {
	@Override
	public void onInitialize() {
		BetterMobParticlesConfig.load();
		Compat.playC2S().register(ServerPresencePayload.TYPE, ServerPresencePayload.STREAM_CODEC);
		ServerPlayNetworking.registerGlobalReceiver(ServerPresencePayload.TYPE, (payload, context) -> {
		});
		ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamage, damageTaken, blocked) -> {
			try {
				spawnWound(entity, source, damageTaken, blocked);
			} catch (Exception e) {
				logOnce("Failed to spawn wound particles", e);
			}
		});
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
			try {
				spawnWound(entity, source, 1.0F, false);
			} catch (Exception e) {
				logOnce("Failed to spawn wound particles on a killing blow", e);
			}
		});
		LOGGER.info("Better Mob Particles initialized");
	}
	//? } else if fabric && >=1.21 {
	/*@Override
	public void onInitialize() {
		BetterMobParticlesConfig.load();
		Compat.playC2S().register(ServerPresencePayload.TYPE, ServerPresencePayload.STREAM_CODEC);
		ServerPlayNetworking.registerGlobalReceiver(ServerPresencePayload.TYPE, (payload, context) -> {
		});
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
			try {
				spawnWound(entity, source, 1.0F, false);
			} catch (Exception e) {
				logOnce("Failed to spawn wound particles on a killing blow", e);
			}
		});
		LOGGER.info("Better Mob Particles initialized");
	}
	*///? } else if fabric && >=1.19.2 {
	/*@Override
	public void onInitialize() {
		BetterMobParticlesConfig.load();
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
			try {
				spawnWound(entity, source, 1.0F, false);
			} catch (Exception e) {
				logOnce("Failed to spawn wound particles on a killing blow", e);
			}
		});
		LOGGER.info("Better Mob Particles initialized");
	}
	*///? } else if fabric {
	/*@Override
	public void onInitialize() {
		BetterMobParticlesConfig.load();
		LOGGER.info("Better Mob Particles initialized");
	}
	*///? } else if forge && >=1.21.6 {
	/*public BetterMobParticlesMod(FMLJavaModLoadingContext context) {
		BetterMobParticlesConfig.load();
		PARTICLE_TYPES.register(context.getModBusGroup());
		LivingDamageEvent.BUS.addListener(BetterMobParticlesMod::onForgeDamage);
		LivingDeathEvent.BUS.addListener(BetterMobParticlesMod::onForgeDeath);
		if (FMLEnvironment.dist == Dist.CLIENT) {
			BetterMobParticlesModClient.initForge(context);
		}
		LOGGER.info("Better Mob Particles initialized (Forge)");
	}

	private static void onForgeDamage(LivingDamageEvent event) {
		try {
			if (event.getEntity() != null && !event.getEntity().isDeadOrDying()) {
				spawnWound(event.getEntity(), event.getSource(), event.getAmount(), false);
			}
		} catch (Exception e) {
			logOnce("Failed to spawn wound particles", e);
		}
	}

	private static void onForgeDeath(LivingDeathEvent event) {
		try {
			if (event.getEntity() != null) {
				spawnWound(event.getEntity(), event.getSource(), 1.0F, false);
			}
		} catch (Exception e) {
			logOnce("Failed to spawn wound particles on a killing blow", e);
		}
	}
	*///? } else if forge && >=1.21 {
	/*public BetterMobParticlesMod(FMLJavaModLoadingContext context) {
		BetterMobParticlesConfig.load();
		PARTICLE_TYPES.register(context.getModEventBus());
		MinecraftForge.EVENT_BUS.addListener(BetterMobParticlesMod::onForgeDamage);
		MinecraftForge.EVENT_BUS.addListener(BetterMobParticlesMod::onForgeDeath);
		if (FMLEnvironment.dist == Dist.CLIENT) {
			BetterMobParticlesModClient.initForge(context);
		}
		LOGGER.info("Better Mob Particles initialized (Forge)");
	}

	private static void onForgeDamage(LivingDamageEvent event) {
		try {
			if (event.getEntity() != null && !event.getEntity().isDeadOrDying()) {
				spawnWound(event.getEntity(), event.getSource(), event.getAmount(), false);
			}
		} catch (Exception e) {
			logOnce("Failed to spawn wound particles", e);
		}
	}

	private static void onForgeDeath(LivingDeathEvent event) {
		try {
			if (event.getEntity() != null) {
				spawnWound(event.getEntity(), event.getSource(), 1.0F, false);
			}
		} catch (Exception e) {
			logOnce("Failed to spawn wound particles on a killing blow", e);
		}
	}
	*///? } else if forge && >=1.19.2 {
	/*public BetterMobParticlesMod() {
		BetterMobParticlesConfig.load();
		PARTICLE_TYPES.register(FMLJavaModLoadingContext.get().getModEventBus());
		MinecraftForge.EVENT_BUS.addListener(BetterMobParticlesMod::onForgeDamage);
		MinecraftForge.EVENT_BUS.addListener(BetterMobParticlesMod::onForgeDeath);
		if (FMLEnvironment.dist == Dist.CLIENT) {
			BetterMobParticlesModClient.initForgeLegacy(FMLJavaModLoadingContext.get().getModEventBus());
		}
		LOGGER.info("Better Mob Particles initialized (Forge)");
	}

	private static void onForgeDamage(LivingDamageEvent event) {
		try {
			LivingEntity entity = event.getEntity();
			if (entity != null && !entity.isDeadOrDying()) {
				spawnWound(entity, event.getSource(), event.getAmount(), false);
			}
		} catch (Exception e) {
			logOnce("Failed to spawn wound particles", e);
		}
	}

	private static void onForgeDeath(LivingDeathEvent event) {
		try {
			LivingEntity entity = event.getEntity();
			if (entity != null) {
				spawnWound(entity, event.getSource(), 1.0F, false);
			}
		} catch (Exception e) {
			logOnce("Failed to spawn wound particles on a killing blow", e);
		}
	}
	*///? } else if forge {
	/*public BetterMobParticlesMod() {
		BetterMobParticlesConfig.load();
		PARTICLE_TYPES.register(FMLJavaModLoadingContext.get().getModEventBus());
		MinecraftForge.EVENT_BUS.addListener(BetterMobParticlesMod::onForgeDamage);
		MinecraftForge.EVENT_BUS.addListener(BetterMobParticlesMod::onForgeDeath);
		if (FMLEnvironment.dist == Dist.CLIENT) {
			BetterMobParticlesModClient.initForgeLegacy(FMLJavaModLoadingContext.get().getModEventBus());
		}
		LOGGER.info("Better Mob Particles initialized (Forge)");
	}

	private static void onForgeDamage(LivingDamageEvent event) {
		try {
			LivingEntity entity = event.getEntityLiving();
			if (entity != null && !entity.isDeadOrDying()) {
				spawnWound(entity, event.getSource(), event.getAmount(), false);
			}
		} catch (Exception e) {
			logOnce("Failed to spawn wound particles", e);
		}
	}

	private static void onForgeDeath(LivingDeathEvent event) {
		try {
			LivingEntity entity = event.getEntityLiving();
			if (entity != null) {
				spawnWound(entity, event.getSource(), 1.0F, false);
			}
		} catch (Exception e) {
			logOnce("Failed to spawn wound particles on a killing blow", e);
		}
	}
	*///? } else if neoforge && >=26.1 {
	/*public BetterMobParticlesMod(IEventBus modBus, ModContainer modContainer) {
		BetterMobParticlesConfig.load();
		PARTICLE_TYPES.register(modBus);
		NeoForge.EVENT_BUS.addListener(BetterMobParticlesMod::onNeoForgeDamage);
		NeoForge.EVENT_BUS.addListener(BetterMobParticlesMod::onNeoForgeDeath);
		if (FMLEnvironment.getDist() == Dist.CLIENT) {
			BetterMobParticlesModClient.initNeoForge(modBus, modContainer);
		}
		LOGGER.info("Better Mob Particles initialized (NeoForge)");
	}

	private static void onNeoForgeDamage(LivingDamageEvent.Post event) {
		try {
			if (event.getEntity() != null && !event.getEntity().isDeadOrDying()) {
				spawnWound(event.getEntity(), event.getSource(), event.getInflictedDamage(), false);
			}
		} catch (Exception e) {
			logOnce("Failed to spawn wound particles", e);
		}
	}

	private static void onNeoForgeDeath(LivingDeathEvent event) {
		try {
			if (event.getEntity() != null) {
				spawnWound(event.getEntity(), event.getSource(), 1.0F, false);
			}
		} catch (Exception e) {
			logOnce("Failed to spawn wound particles on a killing blow", e);
		}
	}
	*///? } else if neoforge && >=1.21.9 {
	/*public BetterMobParticlesMod(IEventBus modBus, ModContainer modContainer) {
		BetterMobParticlesConfig.load();
		PARTICLE_TYPES.register(modBus);
		NeoForge.EVENT_BUS.addListener(BetterMobParticlesMod::onNeoForgeDamage);
		NeoForge.EVENT_BUS.addListener(BetterMobParticlesMod::onNeoForgeDeath);
		if (FMLEnvironment.getDist() == Dist.CLIENT) {
			BetterMobParticlesModClient.initNeoForge(modBus, modContainer);
		}
		LOGGER.info("Better Mob Particles initialized (NeoForge)");
	}

	private static void onNeoForgeDamage(LivingDamageEvent.Post event) {
		try {
			if (event.getEntity() != null && !event.getEntity().isDeadOrDying()) {
				spawnWound(event.getEntity(), event.getSource(), event.getNewDamage(), false);
			}
		} catch (Exception e) {
			logOnce("Failed to spawn wound particles", e);
		}
	}

	private static void onNeoForgeDeath(LivingDeathEvent event) {
		try {
			if (event.getEntity() != null) {
				spawnWound(event.getEntity(), event.getSource(), 1.0F, false);
			}
		} catch (Exception e) {
			logOnce("Failed to spawn wound particles on a killing blow", e);
		}
	}
	*///? } else if neoforge && >=1.21 {
	/*public BetterMobParticlesMod(IEventBus modBus, ModContainer modContainer) {
		BetterMobParticlesConfig.load();
		PARTICLE_TYPES.register(modBus);
		NeoForge.EVENT_BUS.addListener(BetterMobParticlesMod::onNeoForgeDamage);
		NeoForge.EVENT_BUS.addListener(BetterMobParticlesMod::onNeoForgeDeath);
		if (FMLEnvironment.dist == Dist.CLIENT) {
			BetterMobParticlesModClient.initNeoForge(modBus, modContainer);
		}
		LOGGER.info("Better Mob Particles initialized (NeoForge)");
	}

	private static void onNeoForgeDamage(LivingDamageEvent.Post event) {
		try {
			if (event.getEntity() != null && !event.getEntity().isDeadOrDying()) {
				spawnWound(event.getEntity(), event.getSource(), event.getNewDamage(), false);
			}
		} catch (Exception e) {
			logOnce("Failed to spawn wound particles", e);
		}
	}

	private static void onNeoForgeDeath(LivingDeathEvent event) {
		try {
			if (event.getEntity() != null) {
				spawnWound(event.getEntity(), event.getSource(), 1.0F, false);
			}
		} catch (Exception e) {
			logOnce("Failed to spawn wound particles on a killing blow", e);
		}
	}
	*///? } else if neoforge {
	/*public BetterMobParticlesMod(IEventBus modBus) {
		BetterMobParticlesConfig.load();
		PARTICLE_TYPES.register(modBus);
		NeoForge.EVENT_BUS.addListener(BetterMobParticlesMod::onNeoForgeDamage);
		NeoForge.EVENT_BUS.addListener(BetterMobParticlesMod::onNeoForgeDeath);
		if (FMLEnvironment.dist == Dist.CLIENT) {
			BetterMobParticlesModClient.initNeoForgeLegacy(modBus);
		}
		LOGGER.info("Better Mob Particles initialized (NeoForge)");
	}

	private static void onNeoForgeDamage(LivingDamageEvent event) {
		try {
			if (event.getEntity() != null && !event.getEntity().isDeadOrDying()) {
				spawnWound(event.getEntity(), event.getSource(), event.getAmount(), false);
			}
		} catch (Exception e) {
			logOnce("Failed to spawn wound particles", e);
		}
	}

	private static void onNeoForgeDeath(LivingDeathEvent event) {
		try {
			if (event.getEntity() != null) {
				spawnWound(event.getEntity(), event.getSource(), 1.0F, false);
			}
		} catch (Exception e) {
			logOnce("Failed to spawn wound particles on a killing blow", e);
		}
	}
	*///? }

	public static void spawnWound(LivingEntity target, DamageSource source, float damageTaken, boolean blocked) {
		Level lvl = Compat.level(target);
		if (blocked || damageTaken <= 0.0F || !(lvl instanceof ServerLevel)) {
			return;
		}
		ServerLevel level = (ServerLevel) lvl;
		BetterMobParticlesConfig config = BetterMobParticlesConfig.get();
		if (!config.enabled) {
			return;
		}

		Entity direct = source.getDirectEntity();
		if (direct instanceof Projectile) {
			spawnFromProjectile(level, target, (Projectile) direct);
		} else if (direct instanceof LivingEntity && direct != target) {
			spawnFromMelee(level, target, (LivingEntity) direct, config);
		}
	}

	private static void spawnFromProjectile(ServerLevel level, LivingEntity target, Projectile projectile) {
		Vec3 velocity = projectile.getDeltaMovement();
		Vec3 direction = velocity.lengthSqr() > 1.0E-8 ? velocity.normalize().scale(-1.0) : new Vec3(0.0, 1.0, 0.0);
		WoundParticles.spawn(level, target, projectile.position(), direction.add(0.0, 0.05, 0.0));
	}

	private static void spawnFromMelee(ServerLevel level, LivingEntity target, LivingEntity attacker, BetterMobParticlesConfig config) {
		if (!config.melee.enabled) {
			return;
		}
		boolean sharp = Compat.isItem(attacker.getMainHandItem(), DRAWS_BLOOD);
		float intensity = 1.0F;
		if (!sharp) {
			if (Compat.random(level).nextFloat() >= config.melee.barehandChance) {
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

		WoundParticles.spawn(level, target, at, outward.scale(-0.12).add(0.0, 0.05, 0.0), intensity);
	}
}
