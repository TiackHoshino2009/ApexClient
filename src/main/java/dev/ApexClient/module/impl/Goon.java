package dev.ApexClient.module.impl;

import dev.ApexClient.module.Module;
import dev.ApexClient.module.ModuleCategory;
import dev.ApexClient.setting.BooleanSetting;
import dev.ApexClient.setting.Setting;

public class Goon extends Module {
   private BooleanSetting hauntBeingATard;

   @Override
   public void init() {
      this.setModuleInfo(2, -1, ModuleCategory.MISC);
      this.hauntBeingATard = new BooleanSetting(1, false);
      Setting[] settings = new Setting[]{this.hauntBeingATard};
      this.addSettings(settings);
   }

   public boolean isHauntBeingATard() {
      return this.hauntBeingATard.isValue();
   }
}
