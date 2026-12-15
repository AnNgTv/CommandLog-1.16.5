package com.duongzx.commandlog.mixin;

import com.duongzx.commandlog.CommandLogClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public class ClientPlayNetworkHandlerMixin {
    @Inject(method = "onGameMessage", at = @At("HEAD"))
    private void commandlog$onGameMessage(GameMessageS2CPacket packet, CallbackInfo ci) {
        CommandLogClient.onIncomingGameMessage(packet.getMessage());
    }
}
