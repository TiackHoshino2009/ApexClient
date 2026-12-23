package dev.ApexClient.mixin;

import dev.ApexClient.KryptonClient;
import dev.ApexClient.event.AttackEvent;
import dev.ApexClient.event.BlockBreakingEvent;
import dev.ApexClient.event.ClientTickEvent;
import dev.ApexClient.event.EventBus;
import dev.ApexClient.event.ItemUseEvent;
import dev.ApexClient.event.PostItemUseEvent;
import dev.ApexClient.event.ScreenOpenEvent;
import dev.ApexClient.event.WorldTickEvent;
import dev.ApexClient.module.impl.FriendsModule;
import dev.ApexClient.render.BlurRenderer;
import dev.ApexClient.render.FullscreenQuad;
import dev.ApexClient.render.svg.SvgIconBaker;
import dev.ApexClient.render.text.FontManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.Window;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.EntityHitResult;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public class MinecraftClientMixin {
   @Shadow
   @Nullable
   public ClientWorld world;
   @Shadow
   @Final
   private Window window;
   @Shadow
   private int itemUseCooldown;

   @Inject(method = "tick", at = @At("HEAD"))
   private void onTick(CallbackInfo ci) {
      EventBus.post(new ClientTickEvent());
      if (this.world != null) {
         EventBus.post(new WorldTickEvent());
      }
   }

   @Inject(method = "doItemUse", at = @At("RETURN"), cancellable = true)
   private void onDoItemUseReturn(CallbackInfo ci) {
      PostItemUseEvent event = new PostItemUseEvent(this.itemUseCooldown);
      EventBus.post(event);
      if (event.isCancelled()) {
         ci.cancel();
      }

      this.itemUseCooldown = event.cooldown;
   }

   @Inject(method = "doItemUse", at = @At("HEAD"), cancellable = true)
   private void onDoItemUseHead(CallbackInfo ci) {
      ItemUseEvent event = new ItemUseEvent(this.itemUseCooldown);
      EventBus.post(event);
      if (event.isCancelled()) {
         ci.cancel();
      }

      this.itemUseCooldown = event.cooldown;
   }

   @Inject(method = "doAttack", at = @At("HEAD"), cancellable = true)
   private void onDoAttack(CallbackInfoReturnable<Boolean> cir) {
      AttackEvent event = new AttackEvent();
      EventBus.post(event);
      if (event.isCancelled()) {
         cir.cancel();
         cir.setReturnValue(false);
      } else {
         FriendsModule friends = (FriendsModule)KryptonClient.kryptonClient.moduleManager.getModule(FriendsModule.class);
         if (friends.antiAttack.isValue()) {
            if (KryptonClient.minecraftClient.player != null && KryptonClient.minecraftClient.currentScreen == null) {
               if (KryptonClient.minecraftClient.crosshairTarget instanceof EntityHitResult entityHit) {
                  if (entityHit.getEntity() instanceof PlayerEntity player) {
                     if (friends.isFriend(player)) {
                        event.cancel();
                     }
                  }
               }
            }
         }
      }
   }

   @Inject(method = "handleBlockBreaking", at = @At("HEAD"), cancellable = true)
   private void onHandleBlockBreaking(boolean breaking, CallbackInfo ci) {
      BlockBreakingEvent event = new BlockBreakingEvent();
      EventBus.post(event);
      if (event.isCancelled()) {
         ci.cancel();
      }
   }

   @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
   private void onSetScreen(Screen screen, CallbackInfo ci) {
      ScreenOpenEvent event = new ScreenOpenEvent(screen);
      EventBus.post(event);
      if (event.isCancelled()) {
         ci.cancel();
      }
   }

   @Inject(method = "stop", at = @At("HEAD"))
   private void onStop(CallbackInfo ci) {
      if (KryptonClient.kryptonClient != null && KryptonClient.kryptonClient.getConfigService() != null) {
         KryptonClient.kryptonClient.getConfigService().saveActiveConfig();
      }
   }

   @Inject(method = "close", at = @At("HEAD"))
   private void onClose(CallbackInfo ci) {
      BlurRenderer.close();
      FullscreenQuad.close();
      FontManager.unload();
      SvgIconBaker.close();
   }
}
