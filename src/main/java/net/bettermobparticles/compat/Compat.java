package net.bettermobparticles.compat;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
//? if >=1.21.11 {
import net.minecraft.resources.Identifier;
//? } else {
/*import net.minecraft.resources.ResourceLocation;
*///? }

/**
 * Small version-compat shims so call sites elsewhere in the mod stay version-free.
 *
 * <p>Mojang renamed {@code net.minecraft.resources.ResourceLocation} to
 * {@code net.minecraft.resources.Identifier} starting with the 1.21.11 node (verified via
 * {@code javap} against every node's mapped Minecraft jar: 1.21.1-1.21.10 still have
 * {@code ResourceLocation}, only 1.21.11 and 26.2 have {@code Identifier}); both expose an
 * identical {@code fromNamespaceAndPath(String, String)} factory. See {@code docs/port-notes.md}.
 */
public final class Compat {
	private Compat() {
	}

	//? if >=1.21.11 {
	public static Identifier id(String namespace, String path) {
		return Identifier.fromNamespaceAndPath(namespace, path);
	}
	//? } else {
	/*public static ResourceLocation id(String namespace, String path) {
		return ResourceLocation.fromNamespaceAndPath(namespace, path);
	}
	*///? }

	/**
	 * Whether an entity's type carries the given entity-type tag.
	 *
	 * <p>26.1+ ({@code 26.1.2}, {@code 26.2}, {@code 26.3}) has a convenience
	 * {@code Entity.is(TagKey<EntityType<?>>)} overload via {@code TypedInstance<EntityType<?>>}
	 * and calling it directly is what the original 26.2 source does. 1.21.1-1.21.11 lack that
	 * overload (only {@code Entity.is(Entity)} exists - verified via javap); {@code EntityType.is(TagKey)}
	 * is present on every node, but calling it through {@code target.getType().is(tag)} fails to
	 * compile on 26.1+ with a wildcard-capture error the compiler reports on the captured
	 * {@code EntityType<?>} from {@code getType()} - so which call is used is genuinely
	 * version-dependent, not just a style choice. See docs/port-notes.md.
	 */
	//? if >=26.1 {
	public static boolean isType(LivingEntity target, TagKey<EntityType<?>> tag) {
		return target.is(tag);
	}

	public static PayloadTypeRegistry<RegistryFriendlyByteBuf> playC2S() {
		return PayloadTypeRegistry.serverboundPlay();
	}
	//? } else {
	/*public static boolean isType(LivingEntity target, TagKey<EntityType<?>> tag) {
		return target.getType().is(tag);
	}

	public static PayloadTypeRegistry<RegistryFriendlyByteBuf> playC2S() {
		return PayloadTypeRegistry.playC2S();
	}
	*///? }
}
