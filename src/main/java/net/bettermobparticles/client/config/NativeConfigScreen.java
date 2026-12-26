package net.bettermobparticles.client.config;

import net.bettermobparticles.compat.Compat;
import net.bettermobparticles.config.BetterMobParticlesConfig;
//? if <1.20.1 {
/*import com.mojang.blaze3d.vertex.PoseStack;
*///? }
//? if >=1.20.1 && <1.20.4 {
/*import net.minecraft.client.gui.GuiGraphics;
*///? }
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
//? if >=1.20.4 {
import net.minecraft.client.gui.components.StringWidget;
//? }
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.function.IntConsumer;

/**
 * Pure vanilla settings screen used whenever Cloth Config is absent (or unavailable for the
 * active Forge version). Supports every Better Mob Particles option with live save & reset.
 */
public final class NativeConfigScreen extends Screen {
	private final Screen parent;

	public NativeConfigScreen(Screen parent) {
		super(Compat.translatable("bettermobparticles.config.title"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		BetterMobParticlesConfig cfg = BetterMobParticlesConfig.get();
		int cx = this.width / 2;
		int w = 220;
		int x = cx - w / 2;
		int y = 36;
		int step = 24;

		//? if >=1.20.4 {
		addWidgetSafe(new StringWidget(cx - 110, 12, 220, 14, this.title, this.font));
		//? }

		addWidgetSafe(makeButton(x, y, w, 20, boolLabel("enabled", cfg.enabled), btn -> {
			cfg.enabled = !cfg.enabled;
			btn.setMessage(boolLabel("enabled", cfg.enabled));
		}));
		y += step;

		addWidgetSafe(new IntSlider(x, y, w, 20, "particleCount", 0, 32, cfg.particleCount,
				v -> cfg.particleCount = v));
		y += step;

		addWidgetSafe(new IntSlider(x, y, w, 20, "lifetimeTicks", 5, 200, cfg.lifetimeTicks,
				v -> cfg.lifetimeTicks = v));
		y += step;

		addWidgetSafe(new IntSlider(x, y, w, 20, "force", 0, 100, Math.round(cfg.force * 100.0F),
				v -> cfg.force = v / 100.0F));
		y += step;

		addWidgetSafe(makeButton(x, y, w, 20, boolLabel("meleeEnabled", cfg.melee.enabled), btn -> {
			cfg.melee.enabled = !cfg.melee.enabled;
			btn.setMessage(boolLabel("meleeEnabled", cfg.melee.enabled));
		}));
		y += step;

		addWidgetSafe(new IntSlider(x, y, w, 20, "barehandChance", 0, 100, Math.round(cfg.melee.barehandChance * 100.0F),
				v -> cfg.melee.barehandChance = v / 100.0F));
		y += step + 8;

		addWidgetSafe(makeButton(cx - 110, y, 105, 20, Compat.literal("Reset"), btn -> {
			BetterMobParticlesConfig.resetDefaults();
			setScreenSafe(new NativeConfigScreen(this.parent));
		}));
		addWidgetSafe(makeButton(cx + 5, y, 105, 20, CommonComponents.GUI_DONE, btn -> onClose()));
	}

	private void addWidgetSafe(AbstractWidget widget) {
		//? if >=1.18.2 {
		this.addRenderableWidget(widget);
		//? } else {
		/*this.addButton(widget);
		*///? }
	}

	private static Button makeButton(int x, int y, int w, int h, Component label, Button.OnPress onPress) {
		//? if >=1.20.1 {
		return Button.builder(label, onPress).bounds(x, y, w, h).build();
		//? } else {
		/*return new Button(x, y, w, h, label, onPress);
		*///? }
	}

	private static Component boolLabel(String key, boolean val) {
		String base = Compat.translatable("bettermobparticles.config." + key).getString();
		String onOff = (val ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF).getString();
		return Compat.literal(base + ": " + onOff);
	}

	private void setScreenSafe(Screen target) {
		if (this.minecraft == null) {
			return;
		}
		//? if >=26.2 {
		this.minecraft.gui.setScreen(target);
		//? } else {
		/*this.minecraft.setScreen(target);
		*///? }
	}

	@Override
	public void onClose() {
		BetterMobParticlesConfig.save();
		setScreenSafe(this.parent);
	}

	//? if >=1.20.1 && <1.20.4 {
	/*@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		this.renderBackground(graphics);
		graphics.drawCenteredString(this.font, this.title, this.width / 2, 16, 0xFFFFFF);
		super.render(graphics, mouseX, mouseY, partialTick);
	}
	*///? } else if <1.20.1 {
	/*@Override
	public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
		this.renderBackground(poseStack);
		drawCenteredString(poseStack, this.font, this.title, this.width / 2, 16, 0xFFFFFF);
		super.render(poseStack, mouseX, mouseY, partialTick);
	}
	*///? }

	private static final class IntSlider extends AbstractSliderButton {
		private final String key;
		private final int min;
		private final int max;
		private final IntConsumer setter;

		IntSlider(int x, int y, int w, int h, String key, int min, int max, int initial, IntConsumer setter) {
			super(x, y, w, h, Compat.literal(""), (double) (Math.max(min, Math.min(max, initial)) - min) / (double) Math.max(1, max - min));
			this.key = key;
			this.min = min;
			this.max = max;
			this.setter = setter;
			updateMessage();
		}

		private int currentInt() {
			return (int) Math.round(this.min + this.value * (this.max - this.min));
		}

		@Override
		protected void updateMessage() {
			String base = Compat.translatable("bettermobparticles.config." + this.key).getString();
			this.setMessage(Compat.literal(base + ": " + currentInt()));
		}

		@Override
		protected void applyValue() {
			this.setter.accept(currentInt());
		}
	}
}
