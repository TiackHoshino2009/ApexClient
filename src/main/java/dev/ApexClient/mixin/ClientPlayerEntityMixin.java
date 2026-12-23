package dev.ApexClient.mixin;

import com.mojang.authlib.GameProfile;
import dev.ApexClient.event.EventBus;
import dev.ApexClient.event.PlayerTickEvent;
import dev.ApexClient.event.SendMovementPacketsEvent;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerEntity.class)
public class ClientPlayerEntityMixin extends AbstractClientPlayerEntity {
   public ClientPlayerEntityMixin(ClientWorld clientWorld, GameProfile gameProfile) {
      super(clientWorld, gameProfile);
   }

   @Inject(method = "sendMovementPackets", at = @At("HEAD"))
   private void onSendMovementPackets(CallbackInfo ci) {
      EventBus.post(new SendMovementPacketsEvent());
   }

   @Inject(method = "tick", at = @At("HEAD"))
   private void onTick(CallbackInfo ci) {
      EventBus.post(new PlayerTickEvent());
   }
}
