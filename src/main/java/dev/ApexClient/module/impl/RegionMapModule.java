package dev.ApexClient.module.impl;

import dev.ApexClient.event.HudRenderEvent;
import dev.ApexClient.event.Subscribe;
import dev.ApexClient.gui.GlassRenderer;
import dev.ApexClient.gui.Theme;
import dev.ApexClient.module.Module;
import dev.ApexClient.module.ModuleCategory;
import dev.ApexClient.render.Renderer2D;
import dev.ApexClient.render.color.Color;
import dev.ApexClient.render.text.TextRenderer;
import dev.ApexClient.setting.NumberSetting;
import dev.ApexClient.setting.Setting;
import net.minecraft.util.math.ChunkPos;

public class RegionMapModule extends Module {
   private static final Color BG = new Color(10, 12, 20, 205);
   private static final Color UNLOADED = new Color(255, 255, 255, 10);
   private static final Color LOADED = new Color(255, 255, 255, 32);
   private NumberSetting mapSize;

   @Override
   public String getName() {
      return "RegionMap";
   }

   @Override
   public String getDescription() {
      return "KingMC / DonutSMP live chunk & region minimap showing SusChunk V3 base %.";
   }

   @Override
   public void init() {
      this.setModuleInfo(268, -1, ModuleCategory.BASEFINDING);
      this.mapSize = new NumberSetting(1, 90.0, 170.0, 118.0, 4.0) {
         @Override
         public String getLabel() {
            return "Map Size";
         }

         @Override
         public String getDescription() {
            return "Region minimap size on HUD";
         }
      };
      this.addSettings(new Setting[]{this.mapSize});
   }

   @Subscribe
   public void onHudRender(HudRenderEvent event) {
      if (this.client.player != null && this.client.world != null) {
         float size = this.mapSize.getFloat();
         float headerH = 22.0F;
         float x = 10.0F;
         float y = 172.0F;
         GlassRenderer.drawPanel(x, y, x + size, y + size + headerH, 9.0, 9.0, 9.0, 9.0, BG, Theme.accent(125), Theme.GLASS_EDGE, 1.1, true, true, 1.0);
         ChunkPos playerChunk = this.client.player.getChunkPos();
         int regionX = playerChunk.x >> 5;
         int regionZ = playerChunk.z >> 5;
         TextRenderer tr = TextRenderer.get();
         tr.draw("R[" + regionX + "," + regionZ + "] C[" + playerChunk.x + "," + playerChunk.z + "]", x + 8.0, y + 7.0, Theme.accent(), false);
         int grid = 11;
         float pad = 7.0F;
         float cell = (size - pad * 2.0F) / grid;
         float gx0 = x + pad;
         float gy0 = y + headerH;
         SusChunkV3 v3 = SusChunkV3.getInstance();
         int half = grid / 2;

         for (int dx = -half; dx <= half; dx++) {
            for (int dz = -half; dz <= half; dz++) {
               ChunkPos cp = new ChunkPos(playerChunk.x + dx, playerChunk.z + dz);
               float cx = gx0 + (dx + half) * cell;
               float cy = gy0 + (dz + half) * cell;
               int pct = v3 != null ? v3.getChunkPercent(cp) : 0;
               Color cellColor;
               if (dx == 0 && dz == 0) {
                  cellColor = Color.WHITE;
               } else if (pct >= 75) {
                  cellColor = new Color(255, 65, 115, 230);
               } else if (pct >= 50) {
                  cellColor = new Color(255, 155, 50, 215);
               } else if (pct >= 25) {
                  cellColor = new Color(75, 235, 190, 200);
               } else if (this.client.world.isChunkLoaded(cp.x, cp.z)) {
                  cellColor = LOADED;
               } else {
                  cellColor = UNLOADED;
               }

               Renderer2D.fillRoundedRect(cellColor, cx + 0.8, cy + 0.8, cx + cell - 0.8, cy + cell - 0.8, 1.8);
            }
         }
      }
   }
}
