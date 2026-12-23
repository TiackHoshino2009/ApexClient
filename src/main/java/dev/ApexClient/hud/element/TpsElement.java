package dev.ApexClient.hud.element;

import dev.ApexClient.hud.HudElement;
import dev.ApexClient.hud.HudElementRenderer;
import dev.ApexClient.module.impl.HUD;
import dev.ApexClient.render.text.FontManager;
import dev.ApexClient.render.text.TextRenderer;
import dev.ApexClient.setting.BooleanSetting;
import dev.ApexClient.setting.PositionSetting;
import net.minecraft.client.gui.DrawContext;

public class TpsElement implements HudElement {
   private final BooleanSetting enabled;
   private final PositionSetting position;
   private double lastTps = Double.NaN;
   private String text = "";
   private float textWidth;
   private long fontVersion = -1L;

   public TpsElement(BooleanSetting enabled, PositionSetting position) {
      this.enabled = enabled;
      this.position = position;
   }

   @Override
   public void render(HUD hud, DrawContext context, int screenWidth, int screenHeight) {
      if (this.enabled.isValue()) {
         double tps = Math.round(hud.getServerTps() * 10.0) / 10.0;
         long fontVersion = FontManager.getGeneration();
         if (this.lastTps != tps || this.fontVersion != fontVersion) {
            this.lastTps = tps;
            this.fontVersion = fontVersion;
            this.text = tps + " Ticks";
            this.textWidth = (int)TextRenderer.get().getWidth(this.text);
         }

         HudElementRenderer.drawTextElement(hud, "ticks", this.text, this.textWidth, this.position, "TPS");
      }
   }
}
