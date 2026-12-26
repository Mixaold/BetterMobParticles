package net.bettermobparticles.compat;

//? if fabric {
import net.fabricmc.loader.api.FabricLoader;
//? } else if forge {
/*import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLPaths;
*///? } else if neoforge {
/*import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLPaths;
*///? }
//? if fabric && >=1.21 {
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.RegistryFriendlyByteBuf;
//? }

import net.minecraft.core.BlockPos;
//? if >=1.20.1 {
import net.minecraft.core.registries.BuiltInRegistries;
//? } else {
/*import net.minecraft.core.Registry;
*///? }
import net.minecraft.network.chat.Component;
//? if <1.19 {
/*import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
*///? }
//? if >=1.21.11 {
import net.minecraft.resources.Identifier;
//? } else {
/*import net.minecraft.resources.ResourceLocation;
*///? }
//? if >=1.18.2 {
import net.minecraft.tags.TagKey;
//? } else {
/*import net.minecraft.tags.Tag;
*///? }
//? if >=1.19.2 {
import net.minecraft.util.RandomSource;
//? }
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.nio.file.Path;
//? if <1.19.2 {
/*import java.util.Random;
*///? }

public final class Compat {
	private Compat() {
	}

	//? if >=1.21.11 {
	public static Identifier id(String namespace, String path) {
		return Identifier.fromNamespaceAndPath(namespace, path);
	}
	//? } else if >=1.21 {
	/*public static ResourceLocation id(String namespace, String path) {
		return ResourceLocation.fromNamespaceAndPath(namespace, path);
	}
	*///? } else {
	/*public static ResourceLocation id(String namespace, String path) {
		return new ResourceLocation(namespace, path);
	}
	*///? }

	public static Path configDir() {
		//? if fabric {
		return FabricLoader.getInstance().getConfigDir();
		//? } else {
		/*return FMLPaths.CONFIGDIR.get();
		*///? }
	}

	public static boolean isModLoaded(String modId) {
		//? if fabric {
		return FabricLoader.getInstance().isModLoaded(modId);
		//? } else if forge && >=26.1 {
		/*return ModList.isLoaded(modId);
		*///? } else {
		/*return ModList.get().isLoaded(modId);
		*///? }
	}

	public static boolean isClothConfigLoaded() {
		return isModLoaded("cloth-config") || isModLoaded("cloth-config2") || isModLoaded("cloth_config");
	}

	public static Level level(Entity entity) {
		//? if >=1.20.1 {
		return entity.level();
		//? } else {
		/*return entity.level;
		*///? }
	}

	//? if >=1.19.2 {
	public static RandomSource random(Level level) {
		return level.getRandom();
	}
	//? } else {
	/*public static Random random(Level level) {
		return level.getRandom();
	}
	*///? }

	public static BlockPos blockPos(double x, double y, double z) {
		//? if >=1.20.1 {
		return BlockPos.containing(x, y, z);
		//? } else {
		/*return new BlockPos(x, y, z);
		*///? }
	}

	public static Component translatable(String key) {
		//? if >=1.19.2 {
		return Component.translatable(key);
		//? } else {
		/*return new TranslatableComponent(key);
		*///? }
	}

	public static Component literal(String text) {
		//? if >=1.19.2 {
		return Component.literal(text);
		//? } else {
		/*return new TextComponent(text);
		*///? }
	}

	public static String entityTypePath(EntityType<?> type) {
		//? if >=1.20.1 {
		return BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath();
		//? } else {
		/*return Registry.ENTITY_TYPE.getKey(type).getPath();
		*///? }
	}

	//? if >=26.1 {
	public static boolean isType(LivingEntity target, TagKey<EntityType<?>> tag) {
		return target.is(tag);
	}

	public static boolean isItem(ItemStack stack, TagKey<Item> tag) {
		return stack.is(tag);
	}
	//? } else if >=1.18.2 {
	/*public static boolean isType(LivingEntity target, TagKey<EntityType<?>> tag) {
		return target.getType().is(tag);
	}

	public static boolean isItem(ItemStack stack, TagKey<Item> tag) {
		return stack.is(tag);
	}
	*///? } else {
	/*public static boolean isType(LivingEntity target, Tag<EntityType<?>> tag) {
		return target.getType().is(tag);
	}

	public static boolean isItem(ItemStack stack, Tag<Item> tag) {
		return !stack.isEmpty() && tag.contains(stack.getItem());
	}
	*///? }

	//? if fabric && >=26.1 {
	public static PayloadTypeRegistry<RegistryFriendlyByteBuf> playC2S() {
		return PayloadTypeRegistry.serverboundPlay();
	}
	//? } else if fabric && >=1.21 {
	/*public static PayloadTypeRegistry<RegistryFriendlyByteBuf> playC2S() {
		return PayloadTypeRegistry.playC2S();
	}
	*///? }
}
