package dev.ApexClient.mixin;

import dev.ApexClient.KryptonClient;
import dev.ApexClient.module.impl.NameProtect;
import dev.ApexClient.module.impl.SkinProtect;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.entity.PlayerLikeEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityRenderer.class)
public abstract class PlayerEntityRendererMixin {
   @Inject(
      method = "updateRenderState(Lnet/minecraft/entity/PlayerLikeEntity;Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;F)V",
      at = @At("TAIL")
   )
   private void onUpdateRenderState(PlayerLikeEntity player, PlayerEntityRenderState state, float tickDelta, CallbackInfo ci) {
      if (KryptonClient.minecraftClient.player != null) {
         boolean self = player.getId() == KryptonClient.minecraftClient.player.getId();
         NameProtect.hideName(state, self);
         SkinProtect.replaceRenderedSkin(state, self);
      }
   }
}
