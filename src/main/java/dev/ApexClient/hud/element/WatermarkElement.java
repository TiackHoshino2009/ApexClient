package dev.ApexClient.hud.element;

import dev.ApexClient.KryptonClient;
import dev.ApexClient.gui.GlassRenderer;
import dev.ApexClient.gui.Theme;
import dev.ApexClient.hud.HudElement;
import dev.ApexClient.hud.HudElementRenderer;
import dev.ApexClient.module.impl.HUD;
import dev.ApexClient.render.Renderer2D;
import dev.ApexClient.render.color.Color;
import dev.ApexClient.render.svg.SvgIconBaker;
import dev.ApexClient.render.text.FontManager;
import dev.ApexClient.render.text.TextRenderer;
import dev.ApexClient.setting.BooleanSetting;
import dev.ApexClient.setting.PositionSetting;
import net.minecraft.client.gui.DrawContext;

public class WatermarkElement implements HudElement {
   private static final Color VIP_GOLD = new Color(255, 202, 82, 255);
   private static final Color VIP_GOLD_BG = new Color(255, 202, 82, 36);
   private static final Color GLASS_BG = new Color(10, 12, 20, 210);
   private static final Color MUTED_TEXT = new Color(195, 204, 222, 235);
   private final BooleanSetting enabled;
   private final BooleanSetting showText;
   private final PositionSetting position;
   private long fontGeneration = -1L;
   private float titleWidth;
   private float relWidth;

   public WatermarkElement(BooleanSetting enabled, BooleanSetting showText, PositionSetting position) {
      this.enabled = enabled;
      this.showText = showText;
      this.position = position;
   }

   @Override
   public void render(HUD hud, DrawContext context, int screenWidth, int screenHeight) {
      if (this.enabled.isValue()) {
         boolean showLogo = SvgIconBaker.isReady("logo");
         boolean showText = this.showText.isValue() || !showLogo;
         float logoSize = 20.300001F;
         if (this.fontGeneration != FontManager.getGeneration()) {
            this.fontGeneration = FontManager.getGeneration();
            this.titleWidth = (float)TextRenderer.get().getWidth("ApexClient");
            this.relWidth = (float)TextRenderer.get().getWidth("REL 0.01");
         }

         String fpsText = KryptonClient.minecraftClient.getCurrentFps() + " FPS";
         float fpsWidth = (float)TextRenderer.get().getWidth(fpsText);
         float width = 22.0F + (showLogo ? logoSize + 5.0F : 0.0F) + (showText ? this.titleWidth + 8.0F : 0.0F) + (this.relWidth + 10.0F) + 8.0F + fpsWidth;
         float widthWithoutText = width - (showText ? (int)this.titleWidth : 0);
         float x = hud.resolveX(this.position, hud.nextTopRowX(width), width);
         float y = hud.resolveY(this.position, 8.0F, 26.0F);
         hud.registerElement("Watermark", x, y, width, 26.0F);
         hud.layoutElement("Watermark", this.position, x, y, width, widthWithoutText, showText ? "ApexClient" : null, null, null);
         Color accent = hud.getColor();
         GlassRenderer.drawPanel(
            x, y, x + width, y + 26.0F, 9.0, 9.0, 9.0, 9.0, GLASS_BG, new Color(accent.r, accent.g, accent.b, 130), Theme.GLASS_EDGE, 1.1, true, true, 1.0
         );
         Renderer2D.fillRoundedRect(accent, x + 3.0, y + 6.0, x + 5.5, y + 20.0, 1.25);
         float drawX = x + 11.0F;
         float centerY = y + 13.0F;
         if (showLogo) {
            float scaledSize = HudElementRenderer.toPixels(logoSize);
            HudElementRenderer.drawIcon("logo", drawX - (scaledSize - logoSize) / 2.0F, centerY - scaledSize / 2.0F, scaledSize, accent);
            drawX += logoSize + 5.0F;
         }

         if (showText) {
            TextRenderer.get().draw("ApexClient", drawX, centerY - TextRenderer.get().getHeight() / 2.0, Color.WHITE, false);
            drawX += this.titleWidth + 7.0F;
         }

         float relPillW = this.relWidth + 10.0F;
         Renderer2D.fillRoundedRect(VIP_GOLD_BG, drawX, y + 5.5, drawX + relPillW, y + 20.5, 4.5);
         TextRenderer.get().draw("REL 0.01", drawX + 5.0F, centerY - TextRenderer.get().getHeight() / 2.0, VIP_GOLD, false);
         drawX += relPillW + 7.0F;
         TextRenderer.get().draw(fpsText, drawX, centerY - TextRenderer.get().getHeight() / 2.0, MUTED_TEXT, false);
      }
   }
}
