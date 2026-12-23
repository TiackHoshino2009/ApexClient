package dev.ApexClient.module.impl;

import dev.ApexClient.event.Subscribe;
import dev.ApexClient.event.WorldTickEvent;
import dev.ApexClient.module.Module;
import dev.ApexClient.module.ModuleCategory;
import dev.ApexClient.module.impl.mode.MovementDirection;
import dev.ApexClient.setting.EnumSetting;
import dev.ApexClient.setting.Setting;

public class AutoWalk extends Module {
   private EnumSetting<MovementDirection> direction;

   @Override
   public void init() {
      this.setModuleInfo(233, -1, ModuleCategory.MISC);
      this.direction = new EnumSetting<>(241, MovementDirection.Forward, MovementDirection.class);
      this.addSettings(new Setting[]{this.direction});
   }

   @Override
   public void onDisable() {
      super.onDisable();
      if (this.client.player != null) {
         this.client.options.forwardKey.setPressed(false);
         this.client.options.backKey.setPressed(false);
         this.client.options.leftKey.setPressed(false);
         this.client.options.rightKey.setPressed(false);
      }
   }

   @Subscribe
   public void onWorldTick(WorldTickEvent event) {
      if (this.client.player != null) {
         switch ((MovementDirection)this.direction.getValue()) {
            case Forward:
               this.client.options.forwardKey.setPressed(true);
               break;
            case Backward:
               this.client.options.backKey.setPressed(true);
               break;
            case Left:
               this.client.options.leftKey.setPressed(true);
               break;
            case Right:
               this.client.options.rightKey.setPressed(true);
         }
      }
   }
}
