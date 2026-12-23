package dev.ApexClient.module.impl;

import dev.ApexClient.event.Subscribe;
import dev.ApexClient.event.WorldTickEvent;
import dev.ApexClient.module.Module;
import dev.ApexClient.module.ModuleCategory;
import dev.ApexClient.setting.BooleanSetting;
import dev.ApexClient.setting.Setting;

public class AnubisPerformance extends Module {
   private BooleanSetting fastChunkRefresh;
   private int tickCount = 0;

   @Override
   public String getName() {
      return "AnubisBoost";
   }

   @Override
   public String getDescription() {
      return "Anubis + Krypton slow-chunk fix: optimizes chunk update pacing for higher FPS.";
   }

   @Override
   public void init() {
      this.setModuleInfo(263, -1, ModuleCategory.ANUBIS);
      this.fastChunkRefresh = new BooleanSetting(1, true) {
         @Override
         public String getLabel() {
            return "Fix Slow Chunks";
         }

         @Override
         public String getDescription() {
            return "Smoothly paces chunk updates without dropping FPS";
         }
      };
      this.addSettings(new Setting[]{this.fastChunkRefresh});
   }

   @Subscribe
   public void onWorldTick(WorldTickEvent event) {
      if (this.fastChunkRefresh.isValue() && this.client.worldRenderer != null) {
         this.tickCount++;
         if (this.tickCount >= 60) {
            this.tickCount = 0;
            this.client.worldRenderer.scheduleTerrainUpdate();
         }
      }
   }
}
