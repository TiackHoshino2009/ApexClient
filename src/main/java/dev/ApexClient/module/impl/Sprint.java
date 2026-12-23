package dev.ApexClient.module.impl;

import dev.ApexClient.event.Subscribe;
import dev.ApexClient.event.WorldTickEvent;
import dev.ApexClient.module.Module;
import dev.ApexClient.module.ModuleCategory;

public class Sprint extends Module {
   @Override
   public void init() {
      this.setModuleInfo(255, -1, ModuleCategory.MISC);
   }

   @Subscribe
   public void onWorldTick(WorldTickEvent event) {
      if (this.client.player != null) {
         if (this.client.player.forwardSpeed > 0.0F) {
            this.client.options.sprintKey.setPressed(true);
         }
      }
   }
}
