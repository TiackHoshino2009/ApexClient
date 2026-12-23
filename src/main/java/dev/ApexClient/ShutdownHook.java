package dev.ApexClient;

import dev.ApexClient.event.HudRenderEvent;
import dev.ApexClient.event.Subscribe;
import dev.ApexClient.module.impl.HUD;

public class ShutdownHook {
   @Subscribe(priority = 4)
   public void onHudRender(HudRenderEvent event) {
      if (KryptonClient.kryptonClient != null) {
         HUD hud = HUD.get();
         if (hud != null) {
            if (!hud.isEnabled() || KryptonClient.minecraftClient.currentScreen == KryptonClient.kryptonClient.clickGuiScreen) {
               hud.render(event);
            }
         }
      }
   }
}
