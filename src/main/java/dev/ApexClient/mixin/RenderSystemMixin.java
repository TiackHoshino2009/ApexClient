package dev.ApexClient.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.ApexClient.render.MeshUniformBuffer;
import dev.ApexClient.render.blur.BlurSampleUniformBuffer;
import dev.ApexClient.render.blur.BlurUniformBuffer;
import dev.ApexClient.render.glass.GlassBatchRenderer;
import dev.ApexClient.render.glass.GlassUniformBuffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderSystem.class)
public abstract class RenderSystemMixin {
   @Inject(method = "flipFrame", at = @At("TAIL"))
   private static void onFlipFrame(CallbackInfo ci) {
      MeshUniformBuffer.clear();
      BlurUniformBuffer.clear();
      BlurSampleUniformBuffer.clear();
      GlassUniformBuffer.clear();
      GlassBatchRenderer.resetUniforms();
   }
}
