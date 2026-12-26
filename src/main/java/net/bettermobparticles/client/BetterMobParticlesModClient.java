package net.bettermobparticles.client;

import net.bettermobparticles.BetterMobParticlesMod;
import net.bettermobparticles.client.particle.BloodParticle;

//? if fabric {
import net.bettermobparticles.client.compat.ClientCompat;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
//? }
//? if forge {
/*import net.bettermobparticles.client.config.BetterMobParticlesConfigScreen;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
*///? }
//? if forge && >=1.21.6 && <26.4 {
/*import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
*///? }
//? if forge && >=26.4 {
/*import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
*///? }
//? if forge && >=1.21 && <1.21.6 {
/*import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.common.MinecraftForge;
*///? }
//? if forge && >=1.19.2 && <1.21 {
/*import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
*///? }
//? if forge && >=1.18.2 && <1.19.2 {
/*import net.minecraft.client.Minecraft;
import net.minecraftforge.client.ConfigGuiHandler;
import net.minecraftforge.client.event.ParticleFactoryRegisterEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
*///? }
//? if forge && <1.18.2 {
/*import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.ParticleFactoryRegisterEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ExtensionPoint;
import net.minecraftforge.fml.ModLoadingContext;
*///? }
//? if neoforge {
/*import net.bettermobparticles.client.config.BetterMobParticlesConfigScreen;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.common.NeoForge;
*///? }
//? if neoforge && >=26.4 {
/*import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
*///? }
//? if neoforge && >=1.21 && <26.4 {
/*import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
*///? }
//? if neoforge && <1.21 {
/*import net.neoforged.fml.ModLoadingContext;
import net.neoforged.neoforge.client.ConfigScreenHandler;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
*///? }

//? if fabric {
public class BetterMobParticlesModClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ClientCompat.registerBloodParticle(BetterMobParticlesMod.bloodParticle(), BloodParticle.Provider::new);
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientWoundFallback.clear());
		BetterMobParticlesMod.LOGGER.info("Better Mob Particles client initialized");
	}
}
//? } else if forge && >=26.4 {
/*public final class BetterMobParticlesModClient {
	private BetterMobParticlesModClient() {}

	public static void initForge(FMLJavaModLoadingContext context) {
		context.registerExtensionPoint(
				ConfigScreenHandler.ConfigScreenFactory.class,
				() -> new ConfigScreenHandler.ConfigScreenFactory((mc, parent) -> BetterMobParticlesConfigScreen.create(parent)));
		ClientPlayerNetworkEvent.LoggingOut.BUS.addListener(e -> ClientWoundFallback.clear());
		BetterMobParticlesMod.LOGGER.info("Better Mob Particles client initialized (Forge 26.4+)");
	}
}
*///? } else if forge && >=1.21.9 {
/*public final class BetterMobParticlesModClient {
	private BetterMobParticlesModClient() {}

	public static void initForge(FMLJavaModLoadingContext context) {
		RegisterParticleProvidersEvent.BUS.addListener(event ->
				event.registerSpriteSet(BetterMobParticlesMod.bloodParticle(), BloodParticle.Provider::new));
		context.registerExtensionPoint(
				ConfigScreenHandler.ConfigScreenFactory.class,
				() -> new ConfigScreenHandler.ConfigScreenFactory((mc, parent) -> BetterMobParticlesConfigScreen.create(parent)));
		ClientPlayerNetworkEvent.LoggingOut.BUS.addListener(e -> ClientWoundFallback.clear());
		BetterMobParticlesMod.LOGGER.info("Better Mob Particles client initialized (Forge)");
	}
}
*///? } else if forge && >=1.21.6 {
/*public final class BetterMobParticlesModClient {
	private BetterMobParticlesModClient() {}

	public static void initForge(FMLJavaModLoadingContext context) {
		RegisterParticleProvidersEvent.getBus(context.getModBusGroup()).addListener(event ->
				event.registerSpriteSet(BetterMobParticlesMod.bloodParticle(), BloodParticle.Provider::new));
		context.registerExtensionPoint(
				ConfigScreenHandler.ConfigScreenFactory.class,
				() -> new ConfigScreenHandler.ConfigScreenFactory((mc, parent) -> BetterMobParticlesConfigScreen.create(parent)));
		ClientPlayerNetworkEvent.LoggingOut.BUS.addListener(e -> ClientWoundFallback.clear());
		BetterMobParticlesMod.LOGGER.info("Better Mob Particles client initialized (Forge 1.21.8)");
	}
}
*///? } else if forge && >=1.21 {
/*public final class BetterMobParticlesModClient {
	private BetterMobParticlesModClient() {}

	public static void initForge(FMLJavaModLoadingContext context) {
		context.getModEventBus().addListener((RegisterParticleProvidersEvent event) ->
				event.registerSpriteSet(BetterMobParticlesMod.bloodParticle(), BloodParticle.Provider::new));
		context.registerExtensionPoint(
				ConfigScreenHandler.ConfigScreenFactory.class,
				() -> new ConfigScreenHandler.ConfigScreenFactory((mc, parent) -> BetterMobParticlesConfigScreen.create(parent)));
		MinecraftForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> ClientWoundFallback.clear());
		BetterMobParticlesMod.LOGGER.info("Better Mob Particles client initialized (Forge)");
	}
}
*///? } else if forge && >=1.20.1 {
/*public final class BetterMobParticlesModClient {
	private BetterMobParticlesModClient() {}

	public static void initForgeLegacy(IEventBus modBus) {
		modBus.addListener((RegisterParticleProvidersEvent event) ->
				event.registerSpriteSet(BetterMobParticlesMod.bloodParticle(), BloodParticle.Provider::new));
		ModLoadingContext.get().registerExtensionPoint(
				ConfigScreenHandler.ConfigScreenFactory.class,
				() -> new ConfigScreenHandler.ConfigScreenFactory((mc, parent) -> BetterMobParticlesConfigScreen.create(parent)));
		MinecraftForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> ClientWoundFallback.clear());
		BetterMobParticlesMod.LOGGER.info("Better Mob Particles client initialized (Forge)");
	}
}
*///? } else if forge && >=1.19.2 {
/*public final class BetterMobParticlesModClient {
	private BetterMobParticlesModClient() {}

	public static void initForgeLegacy(IEventBus modBus) {
		modBus.addListener((RegisterParticleProvidersEvent event) ->
				event.register(BetterMobParticlesMod.bloodParticle(), BloodParticle.Provider::new));
		ModLoadingContext.get().registerExtensionPoint(
				ConfigScreenHandler.ConfigScreenFactory.class,
				() -> new ConfigScreenHandler.ConfigScreenFactory((mc, parent) -> BetterMobParticlesConfigScreen.create(parent)));
		BetterMobParticlesMod.LOGGER.info("Better Mob Particles client initialized (Forge 1.19.2)");
	}
}
*///? } else if forge && >=1.18.2 {
/*public final class BetterMobParticlesModClient {
	private BetterMobParticlesModClient() {}

	public static void initForgeLegacy(IEventBus modBus) {
		modBus.addListener((ParticleFactoryRegisterEvent event) ->
				Minecraft.getInstance().particleEngine.register(BetterMobParticlesMod.bloodParticle(), BloodParticle.Provider::new));
		ModLoadingContext.get().registerExtensionPoint(
				ConfigGuiHandler.ConfigGuiFactory.class,
				() -> new ConfigGuiHandler.ConfigGuiFactory((mc, parent) -> BetterMobParticlesConfigScreen.create(parent)));
		BetterMobParticlesMod.LOGGER.info("Better Mob Particles client initialized (Forge 1.18.2)");
	}
}
*///? } else if forge {
/*public final class BetterMobParticlesModClient {
	private BetterMobParticlesModClient() {}

	public static void initForgeLegacy(IEventBus modBus) {
		modBus.addListener((ParticleFactoryRegisterEvent event) ->
				Minecraft.getInstance().particleEngine.register(BetterMobParticlesMod.bloodParticle(), BloodParticle.Provider::new));
		ModLoadingContext.get().registerExtensionPoint(
				ExtensionPoint.CONFIGGUIFACTORY,
				() -> (mc, parent) -> BetterMobParticlesConfigScreen.create(parent));
		BetterMobParticlesMod.LOGGER.info("Better Mob Particles client initialized (Forge 1.16.5)");
	}
}
*///? } else if neoforge && >=26.4 {
/*public final class BetterMobParticlesModClient {
	private BetterMobParticlesModClient() {}

	public static void initNeoForge(IEventBus modBus, ModContainer modContainer) {
		DependentDeferredRegister.ParticleProviders providers =
				DependentDeferredRegister.createParticleProviders(BetterMobParticlesMod.MOD_ID);
		providers.registerSpriteRegistration(BetterMobParticlesMod.BLOOD_HOLDER, BloodParticle.Provider::new);
		providers.register(modBus);
		modContainer.registerExtensionPoint(
				IConfigScreenFactory.class,
				(container, parent) -> BetterMobParticlesConfigScreen.create(parent));
		NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> ClientWoundFallback.clear());
		BetterMobParticlesMod.LOGGER.info("Better Mob Particles client initialized (NeoForge 26.4+)");
	}
}
*///? } else if neoforge && >=1.21 {
/*public final class BetterMobParticlesModClient {
	private BetterMobParticlesModClient() {}

	public static void initNeoForge(IEventBus modBus, ModContainer modContainer) {
		modBus.addListener((RegisterParticleProvidersEvent event) ->
				event.registerSpriteSet(BetterMobParticlesMod.bloodParticle(), BloodParticle.Provider::new));
		modContainer.registerExtensionPoint(
				IConfigScreenFactory.class,
				(container, parent) -> BetterMobParticlesConfigScreen.create(parent));
		NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> ClientWoundFallback.clear());
		BetterMobParticlesMod.LOGGER.info("Better Mob Particles client initialized (NeoForge)");
	}
}
*///? } else if neoforge {
/*public final class BetterMobParticlesModClient {
	private BetterMobParticlesModClient() {}

	public static void initNeoForgeLegacy(IEventBus modBus) {
		modBus.addListener((RegisterParticleProvidersEvent event) ->
				event.registerSpriteSet(BetterMobParticlesMod.bloodParticle(), BloodParticle.Provider::new));
		ModLoadingContext.get().registerExtensionPoint(
				ConfigScreenHandler.ConfigScreenFactory.class,
				() -> new ConfigScreenHandler.ConfigScreenFactory((mc, parent) -> BetterMobParticlesConfigScreen.create(parent)));
		NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> ClientWoundFallback.clear());
		BetterMobParticlesMod.LOGGER.info("Better Mob Particles client initialized (NeoForge 1.20.4)");
	}
}
*///? }
