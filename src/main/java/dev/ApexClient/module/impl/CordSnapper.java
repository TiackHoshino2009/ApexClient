package dev.ApexClient.module.impl;

import dev.ApexClient.discord.DiscordWebhook;
import dev.ApexClient.discord.WebhookEmbed;
import dev.ApexClient.event.Subscribe;
import dev.ApexClient.event.WorldTickEvent;
import dev.ApexClient.module.Module;
import dev.ApexClient.module.ModuleCategory;
import dev.ApexClient.render.color.Color;
import dev.ApexClient.setting.KeybindSetting;
import dev.ApexClient.setting.Setting;
import dev.ApexClient.setting.StringSetting;
import dev.ApexClient.util.KeyUtils;
import java.io.IOException;
import java.util.concurrent.CompletableFuture;

public class CordSnapper extends Module {
   private KeybindSetting activateKey;
   private StringSetting webhook;
   private int delayTicks = 0;

   @Override
   public void init() {
      this.setModuleInfo(143, -1, ModuleCategory.MISC);
      this.activateKey = new KeybindSetting(44, -1, false);
      StringSetting webhookSetting = new StringSetting(100, "");
      this.webhook = webhookSetting.withoutSharing();
      Setting[] settings = new Setting[]{this.activateKey, this.webhook};
      this.addSettings(settings);
   }

   @Subscribe
   public void onWorldTick(WorldTickEvent event) {
      if (this.client.player != null) {
         if (this.delayTicks > 0) {
            this.delayTicks--;
         } else if (KeyUtils.isKeyDown(this.activateKey.getKey())) {
            DiscordWebhook discordWebhook = new DiscordWebhook(this.webhook.value);
            int x = (int)this.client.player.getX();
            int y = (int)this.client.player.getY();
            int z = (int)this.client.player.getZ();
            WebhookEmbed embed = new WebhookEmbed()
               .setTitle("Coordinates Logged")
               .setDescription("Coordinates:")
               .addField("X", "**" + x + "**", true)
               .addField("Y", "**" + y + "**", true)
               .addField("Z", "**" + z + "**", true)
               .setColor(new Color(36, 123, 160))
               .setFooter("ApexClient++ CordSnapper", null);
            discordWebhook.addEmbed(embed);
            CompletableFuture.runAsync(() -> send(discordWebhook));
            this.delayTicks = 40;
         }
      }
   }

   private static void send(DiscordWebhook webhook) {
      try {
         webhook.execute();
      } catch (IOException var2) {
      }
   }
}
