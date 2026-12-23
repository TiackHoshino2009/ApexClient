package dev.ApexClient.hud.element;

import dev.ApexClient.hud.HudElement;
import dev.ApexClient.hud.HudElementRenderer;
import dev.ApexClient.module.impl.HUD;
import dev.ApexClient.render.text.FontManager;
import dev.ApexClient.render.text.TextRenderer;
import dev.ApexClient.setting.BooleanSetting;
import dev.ApexClient.setting.PositionSetting;
import net.minecraft.client.gui.DrawContext;

public class BpsElement implements HudElement {
   private final BooleanSetting enabled;
   private final PositionSetting position;
   private double lastBps = Double.NaN;
   private String text = "";
   private float textWidth;
   private long fontVersion = -1L;

   public BpsElement(BooleanSetting enabled, PositionSetting position) {
      this.enabled = enabled;
      this.position = position;
   }

   @Override
   public void render(HUD hud, DrawContext context, int screenWidth, int screenHeight) {
      if (this.enabled.isValue()) {
         double bps = Math.round(hud.getBlocksPerSecond() * 10.0) / 10.0;
         long fontVersion = FontManager.getGeneration();
         if (this.lastBps != bps || this.fontVersion != fontVersion) {
            this.lastBps = bps;
            this.fontVersion = fontVersion;
            this.text = bps + " Bps";
            this.textWidth = (int)TextRenderer.get().getWidth(this.text);
         }

         HudElementRenderer.drawTextElement(hud, "bps", this.text, this.textWidth, this.position, "BPS");
      }
   }
}
