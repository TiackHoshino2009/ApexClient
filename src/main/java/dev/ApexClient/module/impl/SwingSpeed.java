package dev.ApexClient.module.impl;

import dev.ApexClient.module.Module;
import dev.ApexClient.module.ModuleCategory;
import dev.ApexClient.setting.NumberSetting;
import dev.ApexClient.setting.Setting;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public class SwingSpeed extends Module {
   private static SwingSpeed swingSpeed;
   private NumberSetting speed;

   public static SwingSpeed getSwingSpeed() {
      return swingSpeed;
   }

   @Override
   public void init() {
      swingSpeed = this;
      this.setModuleInfo(86, -1, ModuleCategory.RENDER);
      this.speed = new NumberSetting(137, 1.0, 20.0, 15.0, 1.0);
      Setting[] settings = new Setting[]{this.speed};
      this.addSettings(settings);
   }

   public int getSwingDuration() {
      return 21 - this.speed.getInt();
   }

   public static void onGetHandSwingDuration(LivingEntity entity, CallbackInfoReturnable<Integer> callback) {
      if (entity instanceof PlayerEntity player) {
         if (player.isMainPlayer()) {
            SwingSpeed module = getSwingSpeed();
            if (module != null && module.isEnabled()) {
               callback.setReturnValue(module.getSwingDuration());
            }
         }
      }
   }
}
