package net.bettermobparticles.legacy;

import io.netty.buffer.ByteBuf;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Random;

public final class WoundPacket112 implements IMessage {
	public static final byte EFFECT_BLOOD = 0;
	public static final byte EFFECT_FIRE = 1;
	public static final byte EFFECT_BONE = 2;
	public static final byte EFFECT_SLIME = 3;
	public static final byte EFFECT_METAL = 4;
	public static final byte EFFECT_SNOW = 5;
	public static final byte EFFECT_WHITE = 6;

	public byte effectId;
	public double x, y, z;
	public float dx, dy, dz;
	public short count;
	public float force;

	public WoundPacket112() {
	}

	public WoundPacket112(byte effectId, Vec3d at, Vec3d dir, int count, float force) {
		this.effectId = effectId;
		this.x = at.x;
		this.y = at.y;
		this.z = at.z;
		this.dx = (float) dir.x;
		this.dy = (float) dir.y;
		this.dz = (float) dir.z;
		this.count = (short) Math.max(1, Math.min(64, count));
		this.force = force;
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		this.effectId = buf.readByte();
		this.x = buf.readDouble();
		this.y = buf.readDouble();
		this.z = buf.readDouble();
		this.dx = buf.readFloat();
		this.dy = buf.readFloat();
		this.dz = buf.readFloat();
		this.count = buf.readShort();
		this.force = buf.readFloat();
	}

	@Override
	public void toBytes(ByteBuf buf) {
		buf.writeByte(this.effectId);
		buf.writeDouble(this.x);
		buf.writeDouble(this.y);
		buf.writeDouble(this.z);
		buf.writeFloat(this.dx);
		buf.writeFloat(this.dy);
		buf.writeFloat(this.dz);
		buf.writeShort(this.count);
		buf.writeFloat(this.force);
	}

	public static final class Handler implements IMessageHandler<WoundPacket112, IMessage> {
		@Override
		public IMessage onMessage(final WoundPacket112 msg, MessageContext ctx) {
			if (FMLCommonHandler.instance().getSide() == Side.CLIENT) {
				ClientParticleSpawner.enqueue(msg);
			}
			return null;
		}
	}

	@SideOnly(Side.CLIENT)
	public static final class ClientParticleSpawner {
		private static final ResourceLocation[] BLOOD_LOCS = new ResourceLocation[] {
				new ResourceLocation(BetterMobParticles112.MOD_ID, "particle/blood_0"),
				new ResourceLocation(BetterMobParticles112.MOD_ID, "particle/blood_1"),
				new ResourceLocation(BetterMobParticles112.MOD_ID, "particle/blood_2")
		};
		static final TextureAtlasSprite[] BLOOD_SPRITES = new TextureAtlasSprite[3];

		@SubscribeEvent
		public static void onTextureStitch(TextureStitchEvent.Pre event) {
			for (int i = 0; i < BLOOD_LOCS.length; i++) {
				BLOOD_SPRITES[i] = event.getMap().registerSprite(BLOOD_LOCS[i]);
			}
		}

		static void enqueue(final WoundPacket112 msg) {
			Minecraft.getMinecraft().addScheduledTask(new Runnable() {
				@Override
				public void run() {
					spawnClient(msg);
				}
			});
		}

		private static void spawnClient(WoundPacket112 msg) {
			Minecraft mc = Minecraft.getMinecraft();
			World world = mc.world;
			if (world == null || !Config112.enabled) {
				return;
			}
			Random rand = world.rand;
			Vec3d dir = new Vec3d(msg.dx, msg.dy, msg.dz);
			if (dir.lengthSquared() > 1.0E-8) {
				dir = dir.normalize();
			} else {
				dir = new Vec3d(0.0, 1.0, 0.0);
			}

			switch (msg.effectId) {
				case EFFECT_BLOOD:
					emitBlood(world, rand, msg.x, msg.y, msg.z, dir, msg.count, msg.force, 0.55);
					break;
				case EFFECT_FIRE:
					emitVanilla(world, rand, EnumParticleTypes.FLAME, 0, msg.x, msg.y, msg.z, dir, Math.max(1, Math.round(msg.count * 0.35F)), msg.force * 0.5F, 0.40);
					emitVanilla(world, rand, EnumParticleTypes.LAVA, 0, msg.x, msg.y, msg.z, dir, Math.max(1, Math.round(msg.count * 0.20F)), msg.force * 0.5F, 0.30);
					break;
				case EFFECT_BONE:
					emitVanilla(world, rand, EnumParticleTypes.BLOCK_CRACK, Block.getStateId(Blocks.BONE_BLOCK.getDefaultState()), msg.x, msg.y, msg.z, dir, Math.max(1, Math.round(msg.count * 0.8F)), msg.force, 0.50);
					break;
				case EFFECT_SLIME:
					emitVanilla(world, rand, EnumParticleTypes.SLIME, 0, msg.x, msg.y, msg.z, dir, msg.count, msg.force, 0.60);
					break;
				case EFFECT_METAL:
					emitVanilla(world, rand, EnumParticleTypes.BLOCK_CRACK, Block.getStateId(Blocks.IRON_BLOCK.getDefaultState()), msg.x, msg.y, msg.z, dir, msg.count, msg.force * 1.15F, 0.85);
					emitVanilla(world, rand, EnumParticleTypes.CRIT, 0, msg.x, msg.y, msg.z, dir, Math.max(1, Math.round(msg.count * 0.4F)), msg.force * 1.15F, 0.90);
					break;
				case EFFECT_SNOW:
					emitVanilla(world, rand, EnumParticleTypes.SNOWBALL, 0, msg.x, msg.y, msg.z, dir, msg.count, msg.force, 0.75);
					break;
				case EFFECT_WHITE:
					emitVanilla(world, rand, EnumParticleTypes.CLOUD, 0, msg.x, msg.y, msg.z, dir, Math.max(1, Math.round(msg.count * 0.7F)), msg.force * 0.7F, 0.60);
					break;
				default:
					emitBlood(world, rand, msg.x, msg.y, msg.z, dir, msg.count, msg.force, 0.55);
					break;
			}
		}

		private static void emitBlood(World world, Random rand, double x, double y, double z, Vec3d dir, int count, float force, double scatter) {
			Minecraft mc = Minecraft.getMinecraft();
			Vec3d spray = dir.scale(force);
			double cone = spray.length() * scatter;
			for (int i = 0; i < count; i++) {
				double scale = 0.55 + rand.nextDouble() * 0.9;
				double vx = spray.x * scale + (rand.nextDouble() - 0.5) * cone;
				double vy = spray.y * scale + (rand.nextDouble() - 0.5) * cone;
				double vz = spray.z * scale + (rand.nextDouble() - 0.5) * cone;
				double px = x + (rand.nextDouble() - 0.5) * 0.1;
				double py = y + (rand.nextDouble() - 0.5) * 0.1;
				double pz = z + (rand.nextDouble() - 0.5) * 0.1;
				TextureAtlasSprite sprite = BLOOD_SPRITES[rand.nextInt(BLOOD_SPRITES.length)];
				mc.effectRenderer.addEffect(new BloodParticle112(world, px, py, pz, vx, vy, vz, sprite));
			}
		}

		private static void emitVanilla(World world, Random rand, EnumParticleTypes type, int extra, double x, double y, double z, Vec3d dir, int count, float force, double scatter) {
			Vec3d spray = dir.scale(force);
			double cone = spray.length() * scatter;
			for (int i = 0; i < count; i++) {
				double scale = 0.55 + rand.nextDouble() * 0.9;
				double vx = spray.x * scale + (rand.nextDouble() - 0.5) * cone;
				double vy = spray.y * scale + (rand.nextDouble() - 0.5) * cone;
				double vz = spray.z * scale + (rand.nextDouble() - 0.5) * cone;
				double px = x + (rand.nextDouble() - 0.5) * 0.1;
				double py = y + (rand.nextDouble() - 0.5) * 0.1;
				double pz = z + (rand.nextDouble() - 0.5) * 0.1;
				if (extra != 0) {
					world.spawnParticle(type, px, py, pz, vx, vy, vz, extra);
				} else {
					world.spawnParticle(type, px, py, pz, vx, vy, vz);
				}
			}
		}
	}

	@SideOnly(Side.CLIENT)
	public static final class BloodParticle112 extends Particle {
		private static final float FADE_FRACTION = 0.35F;

		BloodParticle112(World world, double x, double y, double z, double vx, double vy, double vz, TextureAtlasSprite sprite) {
			super(world, x, y, z, 0.0, 0.0, 0.0);
			this.motionX = vx;
			this.motionY = vy;
			this.motionZ = vz;
			this.particleGravity = 1.0F;
			this.canCollide = true;
			this.setSize(0.08F, 0.08F);
			this.particleScale *= 0.55F;
			int configured = Math.max(1, Config112.lifetimeTicks);
			this.particleMaxAge = configured + this.rand.nextInt(Math.max(1, configured / 4));
			if (sprite != null) {
				this.setParticleTexture(sprite);
			}
		}

		@Override
		public int getFXLayer() {
			return 1;
		}

		@Override
		public void onUpdate() {
			this.prevPosX = this.posX;
			this.prevPosY = this.posY;
			this.prevPosZ = this.posZ;
			if (this.particleAge++ >= this.particleMaxAge) {
				this.setExpired();
				return;
			}
			this.motionY -= 0.04 * (double) this.particleGravity;
			this.move(this.motionX, this.motionY, this.motionZ);
			this.motionX *= 0.95;
			this.motionY *= 0.95;
			this.motionZ *= 0.95;
			if (this.onGround) {
				this.motionX *= 0.7;
				this.motionZ *= 0.7;
				snapOntoSurface();
			}
			float progress = (float) this.particleAge / (float) Math.max(1, this.particleMaxAge);
			float fadeStart = 1.0F - FADE_FRACTION;
			if (progress > fadeStart) {
				this.setAlphaF(Math.max(0.0F, (1.0F - progress) / FADE_FRACTION));
			}
		}

		private void snapOntoSurface() {
			BlockPos pos = new BlockPos(this.posX, this.posY, this.posZ);
			AxisAlignedBB bb = this.world.getBlockState(pos).getBoundingBox(this.world, pos);
			if (bb != null) {
				double top = (double) pos.getY() + bb.maxY;
				if (this.posY < top) {
					this.setPosition(this.posX, top, this.posZ);
				}
			}
		}
	}
}
