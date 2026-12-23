package dev.ApexClient.module.impl;

import dev.ApexClient.discord.discordipc.DiscordIPC;
import dev.ApexClient.discord.discordipc.RichPresence;
import dev.ApexClient.event.Subscribe;
import dev.ApexClient.event.WorldTickEvent;
import dev.ApexClient.module.Module;
import dev.ApexClient.module.ModuleCategory;
import dev.ApexClient.setting.BooleanSetting;
import dev.ApexClient.setting.Setting;

public class DiscordPresence extends Module {
   private static final RichPresence presence = new RichPresence();
   private BooleanSetting showServer;

   @Override
   public void init() {
      this.setModuleInfo(0, -1, ModuleCategory.CLIENT);
      this.showServer = new BooleanSetting(242, true);
      Setting[] settings = new Setting[]{this.showServer};
      this.addSettings(settings);
      this.setKeybind(-1);
   }

   @Override
   public void onEnable() {
      super.onEnable();
      DiscordIPC.start(null);
      long startSeconds = System.currentTimeMillis() / 1000L;
      presence.setStart(startSeconds);
      presence.setLargeImage("ApexLogo", "[1.21.11] ApexClient Release 0.01");
      presence.setFirstButton("ApexClient", "https://apexclient.dev");
      System.out.println("Discord RPC JSON: " + presence.toJson().toString());
   }

   @Override
   public void onDisable() {
      super.onDisable();
      DiscordIPC.stop();
   }

   @Subscribe
   public void onWorldTick(WorldTickEvent event) {
      try {
         if (this.client.player == null || this.client.world == null) {
            presence.setDetails("In Menu");
            presence.setState("Idle");
            DiscordIPC.setActivity(presence);
            return;
         }

         String state = this.clientName();
         presence.setDetails(state);
         DiscordIPC.setActivity(presence);
      } catch (Exception var3) {
      }
   }

   private String clientName() {
      return "ApexClient Free Edition";
   }
}
