package net.bettermobparticles.legacy;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IProjectile;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.item.Item;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemSpade;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(modid = BetterMobParticles112.MOD_ID, name = "Better Mob Particles", version = "1.2.0", acceptableRemoteVersions = "*")
public class BetterMobParticles112 {
	public static final String MOD_ID = "bettermobparticles";
	public static final Logger LOGGER = LogManager.getLogger(MOD_ID);
	public static final SimpleNetworkWrapper NETWORK = NetworkRegistry.INSTANCE.newSimpleChannel(MOD_ID);

	@Mod.EventHandler
	public void onPreInit(FMLPreInitializationEvent event) {
		NETWORK.registerMessage(WoundPacket112.Handler.class, WoundPacket112.class, 0, Side.CLIENT);
		MinecraftForge.EVENT_BUS.register(this);
		if (FMLCommonHandler.instance().getSide() == Side.CLIENT) {
			MinecraftForge.EVENT_BUS.register(WoundPacket112.ClientParticleSpawner.class);
		}
		LOGGER.info("Better Mob Particles initialized (1.12.2 Forge)");
	}

	@SubscribeEvent
	public void onLivingDamage(LivingDamageEvent event) {
		EntityLivingBase target = event.getEntityLiving();
		if (target == null || target.getHealth() - event.getAmount() <= 0.0F) {
			return;
		}
		spawnWound(target, event.getSource(), event.getAmount());
	}

	@SubscribeEvent
	public void onLivingDeath(LivingDeathEvent event) {
		EntityLivingBase target = event.getEntityLiving();
		if (target != null) {
			spawnWound(target, event.getSource(), 1.0F);
		}
	}

	private static void spawnWound(EntityLivingBase target, DamageSource source, float damageTaken) {
		World world = target.world;
		if (world == null || world.isRemote || damageTaken <= 0.0F || !Config112.enabled || Config112.particleCount <= 0) {
			return;
		}
		byte effectId = classifyEffect(target);
		if (effectId < 0) {
			return;
		}
		Entity direct = source.getImmediateSource();
		if (isProjectile(direct)) {
			Vec3d vel = new Vec3d(direct.motionX, direct.motionY, direct.motionZ);
			Vec3d dir = vel.lengthSquared() > 1.0E-8 ? vel.normalize().scale(-1.0) : new Vec3d(0.0, 1.0, 0.0);
			Vec3d at = new Vec3d(direct.posX, direct.posY, direct.posZ);
			sendSpray(world, effectId, at, dir.add(0.0, 0.05, 0.0), 1.0F);
		} else if (direct instanceof EntityLivingBase && direct != target) {
			if (!Config112.melee.enabled) {
				return;
			}
			EntityLivingBase attacker = (EntityLivingBase) direct;
			boolean sharp = isSharp(attacker.getHeldItemMainhand());
			float intensity = 1.0F;
			if (!sharp) {
				if (world.rand.nextFloat() >= (float) Config112.melee.barehandChance) {
					return;
				}
				intensity = 0.4F;
			}
			Vec3d toTarget = new Vec3d(target.posX - attacker.posX, 0.0, target.posZ - attacker.posZ);
			Vec3d outward = toTarget.lengthSquared() > 1.0E-6 ? toTarget.normalize() : new Vec3d(0.0, 0.0, 1.0);
			Vec3d at = new Vec3d(target.posX, target.posY + target.height * 0.6, target.posZ)
					.subtract(outward.scale(target.width * 0.4));
			sendSpray(world, effectId, at, outward.scale(-0.12).add(0.0, 0.05, 0.0), intensity);
		}
	}

	private static boolean isProjectile(Entity e) {
		return e instanceof IProjectile || e instanceof EntityArrow || e instanceof EntityThrowable || e instanceof EntityFireball;
	}

	private static boolean isSharp(ItemStack stack) {
		if (stack == null || stack.isEmpty()) {
			return false;
		}
		Item item = stack.getItem();
		return item instanceof ItemSword
				|| item instanceof ItemAxe
				|| item instanceof ItemPickaxe
				|| item instanceof ItemSpade
				|| item instanceof ItemHoe;
	}

	private static byte classifyEffect(EntityLivingBase target) {
		if (target instanceof EntityArmorStand) {
			return -1;
		}
		ResourceLocation key = EntityList.getKey(target);
		if (key == null) {
			return WoundPacket112.EFFECT_BLOOD;
		}
		String path = key.getPath();
		switch (path) {
			case "armor_stand":
			case "ender_dragon":
			case "vex":
			case "shulker":
			case "enderman":
				return -1;
			case "skeleton":
			case "stray":
			case "wither_skeleton":
				return WoundPacket112.EFFECT_BONE;
			case "blaze":
			case "magma_cube":
			case "wither":
				return WoundPacket112.EFFECT_FIRE;
			case "slime":
				return WoundPacket112.EFFECT_SLIME;
			case "villager_golem":
				return WoundPacket112.EFFECT_METAL;
			case "snowman":
				return WoundPacket112.EFFECT_SNOW;
			case "ghast":
				return WoundPacket112.EFFECT_WHITE;
			default:
				return WoundPacket112.EFFECT_BLOOD;
		}
	}

	private static void sendSpray(World world, byte effectId, Vec3d at, Vec3d dir, float intensity) {
		int count = Math.max(1, Math.round(Config112.particleCount * intensity));
		WoundPacket112 pkt = new WoundPacket112(effectId, at, dir, count, (float) Config112.force);
		NETWORK.sendToAllAround(pkt, new NetworkRegistry.TargetPoint(world.provider.getDimension(), at.x, at.y, at.z, 64.0));
	}
}
