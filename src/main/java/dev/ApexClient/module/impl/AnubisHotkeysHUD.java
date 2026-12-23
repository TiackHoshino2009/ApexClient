package dev.ApexClient.module.impl;

import dev.ApexClient.KryptonClient;
import dev.ApexClient.event.HudRenderEvent;
import dev.ApexClient.event.Subscribe;
import dev.ApexClient.gui.GlassRenderer;
import dev.ApexClient.gui.Theme;
import dev.ApexClient.module.Module;
import dev.ApexClient.module.ModuleCategory;
import dev.ApexClient.render.color.Color;
import dev.ApexClient.render.text.TextRenderer;
import dev.ApexClient.util.KeyUtils;
import java.util.ArrayList;
import java.util.List;

public class AnubisHotkeysHUD extends Module {
   private static final Color BG = new Color(10, 12, 20, 195);
   private static final Color ON_COLOR = new Color(85, 240, 165, 255);
   private static final Color OFF_COLOR = new Color(165, 172, 190, 220);

   @Override
   public String getName() {
      return "Hotkeys HUD";
   }

   @Override
   public String getDescription() {
      return "Anubis HUD widget listing all bound modules and their ON/OFF status.";
   }

   @Override
   public void init() {
      this.setModuleInfo(270, -1, ModuleCategory.ANUBIS);
   }

   @Subscribe
   public void onHudRender(HudRenderEvent event) {
      if (KryptonClient.kryptonClient != null && this.client.getWindow() != null) {
         List<Module> bound = new ArrayList<>();

         for (Module m : KryptonClient.kryptonClient.getModuleManager().getModules()) {
            if (!(m instanceof ClickGUI) && m.getKeybind() > 0) {
               bound.add(m);
            }
         }

         if (!bound.isEmpty()) {
            int shown = Math.min(7, bound.size());
            float panelW = 168.0F;
            float rowH = 14.0F;
            float panelH = 24.0F + shown * rowH + 6.0F;
            float x = 10.0F;
            float y = this.client.getWindow().getScaledHeight() - panelH - 12.0F;
            GlassRenderer.drawPanel(x, y, x + panelW, y + panelH, 9.0, 9.0, 9.0, 9.0, BG, Theme.accent(120), Theme.GLASS_EDGE, 1.1, true, true, 1.0);
            TextRenderer tr = TextRenderer.get();
            tr.draw("KEYBINDS", x + 9.0, y + 6.0, Theme.accent(), false);

            for (int i = 0; i < shown; i++) {
               Module m = bound.get(i);
               double ry = y + 22.0 + i * rowH;
               String key = "[" + KeyUtils.getKeyName(m.getKeybind()) + "]";
               tr.draw(m.getName(), x + 9.0, ry, m.isEnabled() ? ON_COLOR : OFF_COLOR, false);
               tr.draw(key, x + panelW - tr.getWidth(key) - 9.0, ry, Theme.TEXT_MUTED, false);
            }
         }
      }
   }
}
