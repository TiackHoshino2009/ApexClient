package dev.ApexClient.module.impl;

import dev.ApexClient.event.Subscribe;
import dev.ApexClient.event.WorldTickEvent;
import dev.ApexClient.module.Module;
import dev.ApexClient.module.ModuleCategory;
import dev.ApexClient.setting.NumberSetting;
import dev.ApexClient.setting.Setting;

public class ArrowFovChanger extends Module {
   private NumberSetting fov;
   private int savedFov = -1;

   @Override
   public String getName() {
      return "FOV Changer";
   }

   @Override
   public String getDescription() {
      return "Arrow+ custom FOV override (supports high or zoomed FOV).";
   }

   @Override
   public void init() {
      this.setModuleInfo(269, -1, ModuleCategory.ARROW);
      this.fov = new NumberSetting(1, 30.0, 140.0, 105.0, 1.0) {
         @Override
         public String getLabel() {
            return "Target FOV";
         }

         @Override
         public String getDescription() {
            return "Custom FOV value";
         }
      };
      this.addSettings(new Setting[]{this.fov});
   }

   @Override
   public void onEnable() {
      if (this.client != null && this.client.options != null) {
         this.savedFov = this.client.options.getFov().getValue();
         this.client.options.getFov().setValue(this.fov.getInt());
      }
   }

   @Override
   public void onDisable() {
      if (this.client != null && this.client.options != null && this.savedFov > 0) {
         this.client.options.getFov().setValue(this.savedFov);
         this.savedFov = -1;
      }
   }

   @Subscribe
   public void onWorldTick(WorldTickEvent event) {
      if (this.client != null && this.client.options != null) {
         int target = this.fov.getInt();
         if (this.client.options.getFov().getValue() != target) {
            this.client.options.getFov().setValue(target);
         }
      }
   }
}
