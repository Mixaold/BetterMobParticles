package net.bettermobparticles.compat;

//? if >=26.2 {
import net.minecraft.resources.Identifier;
//? } else {
/*import net.minecraft.resources.ResourceLocation;
*///? }

/**
 * Small version-compat shims so call sites elsewhere in the mod stay version-free.
 *
 * <p>Mojang renamed {@code net.minecraft.resources.ResourceLocation} to
 * {@code net.minecraft.resources.Identifier} for the 26.x line; both expose an identical
 * {@code fromNamespaceAndPath(String, String)} factory. Verified via {@code javap} against each
 * node's mapped Minecraft jar - see {@code docs/port-notes.md}.
 */
public final class Compat {
	private Compat() {
	}

	//? if >=26.2 {
	public static Identifier id(String namespace, String path) {
		return Identifier.fromNamespaceAndPath(namespace, path);
	}
	//? } else {
	/*public static ResourceLocation id(String namespace, String path) {
		return ResourceLocation.fromNamespaceAndPath(namespace, path);
	}
	*///? }
}
