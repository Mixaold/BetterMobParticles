package net.bettermobparticles.client.mixin;

//? if >=1.20.1 {
import net.bettermobparticles.client.ClientWoundFallback;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {
	@Shadow
	private ClientLevel level;

	@Inject(method = "handleDamageEvent", at = @At("TAIL"))
	private void bettermobparticles$onDamageEvent(ClientboundDamageEventPacket packet, CallbackInfo ci) {
		ClientWoundFallback.onDamageEvent(this.level, packet);
	}
}
//? }
