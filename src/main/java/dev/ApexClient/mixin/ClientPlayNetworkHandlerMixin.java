package dev.ApexClient.mixin;

import dev.ApexClient.KryptonClient;
import dev.ApexClient.event.ChunkDataEvent;
import dev.ApexClient.event.EntitySpawnEvent;
import dev.ApexClient.event.EventBus;
import dev.ApexClient.event.TotemPopEvent;
import dev.ApexClient.event.WorldJoinEvent;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.ChunkDataS2CPacket;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.network.packet.s2c.play.GameJoinS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public abstract class ClientPlayNetworkHandlerMixin {
   @Inject(method = "onChunkData", at = @At("TAIL"))
   private void onChunkData(ChunkDataS2CPacket packet, CallbackInfo ci) {
      EventBus.post(new ChunkDataEvent(packet));
   }

   @Inject(method = "onEntitySpawn", at = @At("HEAD"), cancellable = true)
   private void onEntitySpawn(EntitySpawnS2CPacket packet, CallbackInfo ci) {
      EntitySpawnEvent event = new EntitySpawnEvent(packet);
      EventBus.post(event);
      if (event.isCancelled()) {
         ci.cancel();
      }
   }

   @Inject(method = "onGameJoin", at = @At("HEAD"))
   private void onGameJoin(GameJoinS2CPacket packet, CallbackInfo ci) {
      EventBus.post(new WorldJoinEvent());
   }

   @Inject(method = "onEntityStatus", at = @At("HEAD"))
   private void onEntityStatus(EntityStatusS2CPacket packet, CallbackInfo ci) {
      if (KryptonClient.minecraftClient.player != null && KryptonClient.minecraftClient.world != null) {
         if (packet.getEntity(KryptonClient.minecraftClient.world) == KryptonClient.minecraftClient.player && packet.getStatus() == 35) {
            EventBus.post(new TotemPopEvent());
         }
      }
   }
}
