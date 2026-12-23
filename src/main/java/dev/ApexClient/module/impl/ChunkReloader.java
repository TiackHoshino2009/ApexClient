package dev.ApexClient.module.impl;

import dev.ApexClient.event.Subscribe;
import dev.ApexClient.event.WorldTickEvent;
import dev.ApexClient.module.Module;
import dev.ApexClient.module.ModuleCategory;
import dev.ApexClient.setting.BooleanSetting;
import dev.ApexClient.setting.NumberSetting;
import dev.ApexClient.setting.Setting;

public class ChunkReloader extends Module {
   private BooleanSetting autoReload;
   private NumberSetting intervalSeconds;
   private int tickCounter = 0;

   @Override
   public String getName() {
      return "ChunkReloader";
   }

   @Override
   public String getDescription() {
      return "Reloads chunk renderers on enable or interval to spot hidden caves/bases.";
   }

   @Override
   public void init() {
      this.setModuleInfo(259, -1, ModuleCategory.BASEFINDING);
      this.autoReload = new BooleanSetting(1, false) {
         @Override
         public String getLabel() {
            return "Auto Reload";
         }

         @Override
         public String getDescription() {
            return "Automatically reload chunks on a timer";
         }
      };
      this.intervalSeconds = new NumberSetting(2, 5.0, 60.0, 15.0, 1.0) {
         @Override
         public String getLabel() {
            return "Interval (s)";
         }

         @Override
         public String getDescription() {
            return "Seconds between chunk reloads";
         }
      };
      this.intervalSeconds.setVisibility(this.autoReload::isValue);
      this.addSettings(new Setting[]{this.autoReload, this.intervalSeconds});
   }

   @Override
   public void onEnable() {
      this.tickCounter = 0;
      if (this.client.worldRenderer != null) {
         this.client.worldRenderer.reload();
      }

      if (!this.autoReload.isValue()) {
         this.setEnabled(false);
      }
   }

   @Subscribe
   public void onWorldTick(WorldTickEvent event) {
      if (this.autoReload.isValue() && this.client.worldRenderer != null) {
         this.tickCounter++;
         if (this.tickCounter >= this.intervalSeconds.getInt() * 20) {
            this.tickCounter = 0;
            this.client.worldRenderer.reload();
         }
      }
   }
}
