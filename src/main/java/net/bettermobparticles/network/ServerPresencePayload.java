package net.bettermobparticles.network;

//? if fabric && >=1.21.11 {
import net.bettermobparticles.BetterMobParticlesMod;
import net.bettermobparticles.compat.Compat;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public enum ServerPresencePayload implements CustomPacketPayload {
	INSTANCE;

	public static final Identifier ID = Compat.id(BetterMobParticlesMod.MOD_ID, "server_present");
	public static final Type<ServerPresencePayload> TYPE = new Type<>(ID);
	public static final StreamCodec<RegistryFriendlyByteBuf, ServerPresencePayload> STREAM_CODEC =
			StreamCodec.unit(INSTANCE);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
//? } else if fabric && >=1.21 {
/*import net.bettermobparticles.BetterMobParticlesMod;
import net.bettermobparticles.compat.Compat;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public enum ServerPresencePayload implements CustomPacketPayload {
	INSTANCE;

	public static final ResourceLocation ID = Compat.id(BetterMobParticlesMod.MOD_ID, "server_present");
	public static final Type<ServerPresencePayload> TYPE = new Type<>(ID);
	public static final StreamCodec<RegistryFriendlyByteBuf, ServerPresencePayload> STREAM_CODEC =
			StreamCodec.unit(INSTANCE);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
*///? }
