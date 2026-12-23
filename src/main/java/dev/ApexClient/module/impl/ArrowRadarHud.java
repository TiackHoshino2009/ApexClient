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
import net.minecraft.entity.player.PlayerEntity;

public class ArrowRadarHud extends Module {
   private static final Color BG = new Color(10, 12, 20, 205);
   private static final Color AXIS = new Color(255, 255, 255, 24);
   private static final Color ENEMY = new Color(255, 70, 110, 245);
   private NumberSetting range;
   private NumberSetting size;

   @Override
   public String getName() {
      return "Arrow Radar";
   }

   @Override
   public String getDescription() {
      return "VIP player radar HUD with crisp glass frame, crosshair axes, and player count.";
   }

   @Override
   public void init() {
      this.setModuleInfo(260, -1, ModuleCategory.ARROW);
      this.range = new NumberSetting(1, 20.0, 200.0, 80.0, 5.0) {
         @Override
         public String getLabel() {
            return "Radar Range";
         }

         @Override
         public String getDescription() {
            return "Maximum player detection distance";
         }
      };
      this.size = new NumberSetting(2, 76.0, 150.0, 102.0, 4.0) {
         @Override
         public String getLabel() {
            return "Radar Size";
         }

         @Override
         public String getDescription() {
            return "Radar widget size in pixels";
         }
      };
      this.addSettings(new Setting[]{this.range, this.size});
   }

   @Subscribe
   public void onHudRender(HudRenderEvent event) {
      if (this.client.world != null && this.client.player != null) {
         float s = this.size.getFloat();
         float headerH = 20.0F;
         float x = 10.0F;
         float y = 42.0F;
         GlassRenderer.drawPanel(x, y, x + s, y + s + headerH, 9.0, 9.0, 9.0, 9.0, BG, Theme.accent(125), Theme.GLASS_EDGE, 1.1, true, true, 1.0);
         double cx = x + s * 0.5;
         double cy = y + headerH + s * 0.5;
         double maxR = this.range.getValue();
         double scale = s * 0.42 / maxR;
         float yawRad = (float)Math.toRadians(this.client.player.getYaw());
         Renderer2D.fillBox(x + 8.0, cy - 0.5, x + s - 8.0, cy + 0.5, AXIS);
         Renderer2D.fillBox(cx - 0.5, y + headerH + 6.0, cx + 0.5, y + headerH + s - 6.0, AXIS);
         Renderer2D.fillRoundedRect(Theme.accent(255), cx - 2.5, cy - 2.5, cx + 2.5, cy + 2.5, 2.5);
         int nearby = 0;

         for (PlayerEntity p : this.client.world.getPlayers()) {
            if (p != this.client.player) {
               double dx = p.getX() - this.client.player.getX();
               double dz = p.getZ() - this.client.player.getZ();
               if (!(Math.hypot(dx, dz) > maxR)) {
                  nearby++;
                  double rx = (-dx * Math.cos(yawRad) - dz * Math.sin(yawRad)) * scale;
                  double rz = (dx * Math.sin(yawRad) - dz * Math.cos(yawRad)) * scale;
                  double px = Math.max(x + 6.0, Math.min(x + s - 6.0, cx + rx));
                  double py = Math.max(y + headerH + 6.0, Math.min(y + headerH + s - 6.0, cy + rz));
                  Renderer2D.fillRoundedRect(ENEMY, px - 2.5, py - 2.5, px + 2.5, py + 2.5, 2.5);
               }
            }
         }

         TextRenderer tr = TextRenderer.get();
         tr.draw("RADAR", x + 8.0, y + 6.0, Theme.accent(), false);
         String cnt = nearby + "P";
         tr.draw(cnt, x + s - tr.getWidth(cnt) - 8.0, y + 6.0, nearby > 0 ? ENEMY : Theme.TEXT_MUTED, false);
      }
   }
}
