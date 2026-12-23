package dev.ApexClient.module.impl;

import dev.ApexClient.event.Subscribe;
import dev.ApexClient.event.WorldTickEvent;
import dev.ApexClient.module.Module;
import dev.ApexClient.module.ModuleCategory;
import dev.ApexClient.module.impl.mode.TeleportRequestType;
import dev.ApexClient.setting.EnumSetting;
import dev.ApexClient.setting.NumberRangeSetting;
import dev.ApexClient.setting.Setting;
import dev.ApexClient.setting.StringSetting;

public class AutoTpa extends Module {
   private NumberRangeSetting delay;
   private EnumSetting<TeleportRequestType> mode;
   private StringSetting player;
   private int delayTicks;

   @Override
   public void init() {
      this.setModuleInfo(224, -1, ModuleCategory.MISC);
      this.delay = new NumberRangeSetting(44, 1.0, 80.0, 1.0, 10.0, 30.0);
      this.mode = new EnumSetting<>(245, TeleportRequestType.Tpahere, TeleportRequestType.class);
      StringSetting playerSetting = new StringSetting(110, "DrDonutt");
      this.player = playerSetting.withoutSharing();
      Setting[] settings = new Setting[]{this.mode, this.delay, this.player};
      this.addSettings(settings);
   }

   @Subscribe
   public void onWorldTick(WorldTickEvent event) {
      if (this.delayTicks > 0) {
         this.delayTicks--;
      } else {
         String command = this.mode.getValue().equals(TeleportRequestType.Tpa) ? "tpa " : "tpahere ";
         this.client.getNetworkHandler().sendChatCommand(command + this.player.getValue());
         this.delayTicks = this.delay.randomInt();
      }
   }
}
