package net.bettermobparticles.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.bettermobparticles.BetterMobParticlesMod;
import net.bettermobparticles.config.BetterMobParticlesConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.DialogTexts;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.AbstractSlider;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.client.particle.IAnimatedSprite;
import net.minecraft.client.particle.IParticleFactory;
import net.minecraft.client.particle.IParticleRenderType;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SpriteTexturedParticle;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particles.BasicParticleType;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.client.event.ParticleFactoryRegisterEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ExtensionPoint;
import net.minecraftforge.fml.ModLoadingContext;

import java.util.function.IntConsumer;

public final class BetterMobParticlesClient116 {
	private BetterMobParticlesClient116() {}

	public static void init(IEventBus modBus) {
		modBus.addListener((ParticleFactoryRegisterEvent event) ->
				Minecraft.getInstance().particleEngine.register(BetterMobParticlesMod.BLOOD.get(), BloodParticle116.Factory::new));
		ModLoadingContext.get().registerExtensionPoint(
				ExtensionPoint.CONFIGGUIFACTORY,
				() -> (mc, parent) -> new NativeConfigScreen116(parent));
	}

	public static final class BloodParticle116 extends SpriteTexturedParticle {
		private static final float FADE_FRACTION = 0.35F;

		BloodParticle116(ClientWorld level, double x, double y, double z, double xa, double ya, double za, IAnimatedSprite sprites) {
			super(level, x, y, z);
			this.pickSprite(sprites);
			this.xd = xa;
			this.yd = ya;
			this.zd = za;
			this.gravity = 1.0F;
			this.hasPhysics = true;
			this.setSize(0.08F, 0.08F);
			this.quadSize *= 0.55F;
			int configured = BetterMobParticlesConfig.get().lifetimeTicks;
			this.lifetime = configured + this.random.nextInt(Math.max(1, configured / 4));
		}

		@Override
		public IParticleRenderType getRenderType() {
			return IParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
		}

		@Override
		public void tick() {
			super.tick();
			if (this.removed) return;
			this.xd *= 0.96938776;
			this.yd *= 0.96938776;
			this.zd *= 0.96938776;
			if (this.onGround) {
				BlockPos pos = new BlockPos(this.x, this.y, this.z);
				VoxelShape shape = this.level.getBlockState(pos).getShape(this.level, pos);
				if (!shape.isEmpty()) {
					double top = pos.getY() + shape.max(Direction.Axis.Y);
					if (this.y < top) this.setPos(this.x, top, this.z);
				}
			}
			if (this.lifetime > 0) {
				float progress = (float) this.age / this.lifetime;
				float fadeStart = 1.0F - FADE_FRACTION;
				if (progress > fadeStart) {
					this.setAlpha(Math.max(0.0F, (1.0F - progress) / FADE_FRACTION));
				}
			}
		}

		public static final class Factory implements IParticleFactory<BasicParticleType> {
			private final IAnimatedSprite sprites;
			public Factory(IAnimatedSprite sprites) { this.sprites = sprites; }
			@Override
			public Particle createParticle(BasicParticleType type, ClientWorld level, double x, double y, double z, double xa, double ya, double za) {
				return new BloodParticle116(level, x, y, z, xa, ya, za, this.sprites);
			}
		}
	}

	public static final class NativeConfigScreen116 extends Screen {
		private final Screen parent;
		NativeConfigScreen116(Screen parent) {
			super(new TranslationTextComponent("bettermobparticles.config.title"));
			this.parent = parent;
		}

		@Override
		protected void init() {
			BetterMobParticlesConfig cfg = BetterMobParticlesConfig.get();
			int cx = this.width / 2, w = 220, x = cx - w / 2, y = 36, step = 24;
			this.addButton(new Button(x, y, w, 20, boolLabel("enabled", cfg.enabled), btn -> {
				cfg.enabled = !cfg.enabled; btn.setMessage(boolLabel("enabled", cfg.enabled));
			}));
			y += step;
			this.addButton(new IntSlider(x, y, w, 20, "particleCount", 0, 32, cfg.particleCount, v -> cfg.particleCount = v));
			y += step;
			this.addButton(new IntSlider(x, y, w, 20, "lifetimeTicks", 5, 200, cfg.lifetimeTicks, v -> cfg.lifetimeTicks = v));
			y += step;
			this.addButton(new IntSlider(x, y, w, 20, "force", 0, 100, Math.round(cfg.force * 100.0F), v -> cfg.force = v / 100.0F));
			y += step;
			this.addButton(new Button(x, y, w, 20, boolLabel("meleeEnabled", cfg.melee.enabled), btn -> {
				cfg.melee.enabled = !cfg.melee.enabled; btn.setMessage(boolLabel("meleeEnabled", cfg.melee.enabled));
			}));
			y += step;
			this.addButton(new IntSlider(x, y, w, 20, "barehandChance", 0, 100, Math.round(cfg.melee.barehandChance * 100.0F), v -> cfg.melee.barehandChance = v / 100.0F));
			y += step + 8;
			this.addButton(new Button(cx - 110, y, 105, 20, new StringTextComponent("Reset"), btn -> {
				BetterMobParticlesConfig.resetDefaults();
				if (this.minecraft != null) this.minecraft.setScreen(new NativeConfigScreen116(this.parent));
			}));
			this.addButton(new Button(cx + 5, y, 105, 20, DialogTexts.GUI_DONE, btn -> onClose()));
		}

		private static ITextComponent boolLabel(String key, boolean val) {
			String base = new TranslationTextComponent("bettermobparticles.config." + key).getString();
			String onOff = (val ? DialogTexts.OPTION_ON : DialogTexts.OPTION_OFF).getString();
			return new StringTextComponent(base + ": " + onOff);
		}

		@Override
		public void onClose() {
			BetterMobParticlesConfig.save();
			if (this.minecraft != null) this.minecraft.setScreen(this.parent);
		}

		@Override
		public void render(MatrixStack ms, int mx, int my, float pt) {
			this.renderBackground(ms);
			drawCenteredString(ms, this.font, this.title, this.width / 2, 16, 0xFFFFFF);
			super.render(ms, mx, my, pt);
		}

		private static final class IntSlider extends AbstractSlider {
			private final String key; private final int min, max; private final IntConsumer setter;
			IntSlider(int x, int y, int w, int h, String key, int min, int max, int initial, IntConsumer setter) {
				super(x, y, w, h, new StringTextComponent(""), (double)(Math.max(min, Math.min(max, initial)) - min) / (double)Math.max(1, max - min));
				this.key = key; this.min = min; this.max = max; this.setter = setter;
				updateMessage();
			}
			private int val() { return (int) Math.round(this.min + this.value * (this.max - this.min)); }
			@Override protected void updateMessage() {
				this.setMessage(new StringTextComponent(new TranslationTextComponent("bettermobparticles.config." + key).getString() + ": " + val()));
			}
			@Override protected void applyValue() { setter.accept(val()); }
		}
	}
}
