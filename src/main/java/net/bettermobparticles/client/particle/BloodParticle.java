package net.bettermobparticles.client.particle;

import net.bettermobparticles.client.ClientWoundFallback;
import net.bettermobparticles.compat.Compat;
import net.bettermobparticles.config.BetterMobParticlesConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
//? if >=1.21.10 {
import net.minecraft.client.particle.SingleQuadParticle;
//? } else {
/*import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
*///? }
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.SimpleParticleType;
//? if >=1.21.10 {
import net.minecraft.util.RandomSource;
//? }
import net.minecraft.world.phys.shapes.VoxelShape;

//? if >=1.21.10 {
public class BloodParticle extends SingleQuadParticle {
//? } else {
/*public class BloodParticle extends TextureSheetParticle {
*///? }
	private static final float FADE_FRACTION = 0.35F;
	private static volatile SpriteSet cachedSprites;

	public static void spawnDirect(ClientLevel level, double x, double y, double z, double xa, double ya, double za) {
		SpriteSet sprites = cachedSprites;
		if (sprites == null) {
			return;
		}
		Minecraft.getInstance().particleEngine.add(new BloodParticle(level, x, y, z, xa, ya, za, sprites));
	}

	private BloodParticle(ClientLevel level, double x, double y, double z, double xa, double ya, double za, SpriteSet sprites) {
		//? if >=1.21.10 {
		super(level, x, y, z, sprites.get(level.getRandom()));
		//? } else {
		/*super(level, x, y, z);
		this.pickSprite(sprites);
		*///? }

		this.xd = xa;
		this.yd = ya;
		this.zd = za;

		this.gravity = 1.0F;
		//? if >=1.18.2 {
		this.friction = 0.95F;
		//? }
		this.hasPhysics = true;
		this.setSize(0.08F, 0.08F);
		this.quadSize *= 0.55F;

		int configured = BetterMobParticlesConfig.get().lifetimeTicks;
		this.lifetime = configured + this.random.nextInt(Math.max(1, configured / 4));
	}

	//? if >=1.21.10 {
	@Override
	public SingleQuadParticle.Layer getLayer() {
		return SingleQuadParticle.Layer.TRANSLUCENT;
	}
	//? } else {
	/*@Override
	public ParticleRenderType getRenderType() {
		return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
	}
	*///? }

	@Override
	public void tick() {
		super.tick();
		if (this.removed) {
			return;
		}
		//? if <1.18.2 {
		/*this.xd *= 0.96938776;
		this.yd *= 0.96938776;
		this.zd *= 0.96938776;
		*///? }
		if (this.onGround) {
			snapOntoSurface();
		}
		if (this.lifetime <= 0) {
			return;
		}
		float progress = (float) this.age / this.lifetime;
		float fadeStart = 1.0F - FADE_FRACTION;
		if (progress > fadeStart) {
			this.setAlpha(Math.max(0.0F, (1.0F - progress) / FADE_FRACTION));
		}
	}

	private void snapOntoSurface() {
		BlockPos pos = Compat.blockPos(this.x, this.y, this.z);
		VoxelShape shape = this.level.getBlockState(pos).getShape(this.level, pos);
		if (shape.isEmpty()) {
			return;
		}
		double top = pos.getY() + shape.max(Direction.Axis.Y);
		if (this.y < top) {
			this.setPos(this.x, top, this.z);
		}
	}

	public static class Provider implements ParticleProvider<SimpleParticleType> {
		private final SpriteSet sprites;

		public Provider(SpriteSet sprites) {
			this.sprites = sprites;
			BloodParticle.cachedSprites = sprites;
		}

		//? if >=1.21.10 {
		@Override
		public Particle createParticle(
				SimpleParticleType options, ClientLevel level,
				double x, double y, double z,
				double xa, double ya, double za,
				RandomSource random) {
			ClientWoundFallback.markServerModDetected();
			return new BloodParticle(level, x, y, z, xa, ya, za, this.sprites);
		}
		//? } else {
		/*@Override
		public Particle createParticle(
				SimpleParticleType options, ClientLevel level,
				double x, double y, double z,
				double xa, double ya, double za) {
			ClientWoundFallback.markServerModDetected();
			return new BloodParticle(level, x, y, z, xa, ya, za, this.sprites);
		}
		*///? }
	}
}
