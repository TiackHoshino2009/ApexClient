package dev.ApexClient.module.impl.support;

import dev.ApexClient.KryptonClient;
import dev.ApexClient.event.Subscribe;
import dev.ApexClient.event.WorldTickEvent;
import dev.ApexClient.mixin.KeyBindingAccessor;
import dev.ApexClient.mixin.MinecraftClientAccessor;
import dev.ApexClient.module.impl.AutoEat;

public class AttackHolder {
   public static AttackHolder instance;
   private boolean active = false;
   private AutoEat autoEat;
   private boolean screenOpen = false;
   private int resumeDelay = 0;
   private int heldTicks = 0;

   public AttackHolder() {
      instance = this;
   }

   public void start() {
      this.active = true;
      this.screenOpen = false;
      this.resumeDelay = 0;
      this.heldTicks = 0;
      this.pressAttack();
      if (KryptonClient.minecraftClient.options != null) {
         KryptonClient.minecraftClient.options.attackKey.setPressed(true);
      }
   }

   public void stop() {
      this.active = false;
      this.screenOpen = false;
      this.resumeDelay = 0;
      this.heldTicks = 0;
      if (KryptonClient.minecraftClient.options != null) {
         KryptonClient.minecraftClient.options.attackKey.setPressed(false);
      }

      if (KryptonClient.minecraftClient.interactionManager != null) {
         KryptonClient.minecraftClient.interactionManager.cancelBlockBreaking();
      }
   }

   public boolean isPaused() {
      return this.screenOpen || this.resumeDelay > 0;
   }

   @Subscribe
   public void onWorldTick(WorldTickEvent event) {
      if (this.active && KryptonClient.minecraftClient.options != null) {
         if (this.autoEat == null) {
            this.autoEat = (AutoEat)KryptonClient.kryptonClient.moduleManager.getModule(AutoEat.class);
         }

         if (this.autoEat.isEnabled() && this.autoEat.isEating()) {
            KryptonClient.minecraftClient.options.attackKey.setPressed(false);
         } else {
            boolean screenOpen = KryptonClient.minecraftClient.currentScreen != null;
            if (screenOpen) {
               this.screenOpen = true;
               KryptonClient.minecraftClient.options.attackKey.setPressed(false);
               if (KryptonClient.minecraftClient.interactionManager != null) {
                  KryptonClient.minecraftClient.interactionManager.cancelBlockBreaking();
               }

               this.heldTicks = 0;
            } else if (this.screenOpen) {
               this.screenOpen = false;
               this.resumeDelay = 5;
               KryptonClient.minecraftClient.options.attackKey.setPressed(false);
            } else if (this.resumeDelay > 0) {
               this.resumeDelay--;
               KryptonClient.minecraftClient.options.attackKey.setPressed(false);
               if (this.resumeDelay == 0) {
                  this.resume();
               }
            } else {
               KryptonClient.minecraftClient.options.attackKey.setPressed(true);
               this.heldTicks++;
               if (this.heldTicks >= 40) {
                  this.heldTicks = 0;
                  ((MinecraftClientAccessor)KryptonClient.minecraftClient).setAttackCooldown(0);
                  this.pressAttack();
               }
            }
         }
      }
   }

   private void resume() {
      if (KryptonClient.minecraftClient.interactionManager != null) {
         KryptonClient.minecraftClient.interactionManager.cancelBlockBreaking();
      }

      ((MinecraftClientAccessor)KryptonClient.minecraftClient).setAttackCooldown(0);
      this.pressAttack();
      if (KryptonClient.minecraftClient.options != null) {
         KryptonClient.minecraftClient.options.attackKey.setPressed(true);
      }
   }

   private void pressAttack() {
      KeyBindingAccessor attackKey = (KeyBindingAccessor)KryptonClient.minecraftClient.options.attackKey;
      attackKey.setTimesPressed(attackKey.getTimesPressed() + 1);
   }
}
