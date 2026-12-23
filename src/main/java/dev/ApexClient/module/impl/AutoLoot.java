package dev.ApexClient.module.impl;

import dev.ApexClient.event.Subscribe;
import dev.ApexClient.event.WorldTickEvent;
import dev.ApexClient.gui.SilentInventoryScreen;
import dev.ApexClient.module.Module;
import dev.ApexClient.module.ModuleCategory;
import dev.ApexClient.setting.KeybindSetting;
import dev.ApexClient.setting.NumberSetting;
import dev.ApexClient.setting.Setting;
import dev.ApexClient.util.InventoryUtils;
import dev.ApexClient.util.KeyUtils;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.item.Items;

public class AutoLoot extends Module {
   private KeybindSetting activateKey;
   private NumberSetting minimumTotems;
   private NumberSetting minimumPearls;
   private int delayTicks;

   @Override
   public void init() {
      this.setModuleInfo(71, -1, ModuleCategory.MISC);
      this.activateKey = new KeybindSetting(174, 71, false);
      this.minimumTotems = new NumberSetting(143, 1.0, 15.0, 0.0, 1.0);
      this.minimumPearls = new NumberSetting(55, 1.0, 15.0, 0.0, 1.0);
      Setting[] settings = new Setting[]{this.minimumTotems, this.minimumPearls, this.activateKey};
      this.addSettings(settings);
   }

   @Subscribe
   public void onWorldTick(WorldTickEvent event) {
      if (KeyUtils.isKeyDown(this.activateKey.getKey())) {
         if (!(this.client.currentScreen instanceof InventoryScreen inventoryScreen)) {
            this.client.setScreen(new SilentInventoryScreen(this.client.player));
         } else if (this.delayTicks > 0) {
            this.delayTicks--;
         } else {
            InventoryUtils.dropOne(Items.TOTEM_OF_UNDYING, inventoryScreen, this.minimumTotems.getInt());
            InventoryUtils.dropOne(Items.ENDER_PEARL, inventoryScreen, this.minimumPearls.getInt());
         }
      }
   }
}
