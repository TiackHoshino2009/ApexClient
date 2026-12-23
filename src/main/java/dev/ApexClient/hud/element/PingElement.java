package dev.ApexClient.hud.element;

import dev.ApexClient.hud.HudElement;
import dev.ApexClient.hud.HudElementRenderer;
import dev.ApexClient.module.impl.HUD;
import dev.ApexClient.render.text.FontManager;
import dev.ApexClient.render.text.TextRenderer;
import dev.ApexClient.setting.BooleanSetting;
import dev.ApexClient.setting.PositionSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;

public class PingElement implements HudElement {
   private final BooleanSetting enabled;
   private final PositionSetting position;
   private int lastPing = Integer.MIN_VALUE;
   private String text = "0 Ping";
   private float textWidth;
   private long fontVersion = -1L;

   public PingElement(BooleanSetting enabled, PositionSetting position) {
      this.enabled = enabled;
      this.position = position;
   }

   @Override
   public void render(HUD hud, DrawContext context, int screenWidth, int screenHeight) {
      if (this.enabled.isValue()) {
         int ping = currentPing();
         long fontVersion = FontManager.getGeneration();
         if (this.lastPing != ping || this.fontVersion != fontVersion) {
            this.lastPing = ping;
            this.fontVersion = fontVersion;
            this.text = ping + " Ping";
            this.textWidth = (int)TextRenderer.get().getWidth(this.text);
         }

         HudElementRenderer.drawTextElement(hud, "ping", this.text, this.textWidth, this.position, "Ping");
      }
   }

   private static int currentPing() {
      MinecraftClient client = MinecraftClient.getInstance();
      if (client.player != null && client.getNetworkHandler() != null) {
         PlayerListEntry entry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
         if (entry != null) {
            return entry.getLatency();
         }
      }

      return 0;
   }
}
