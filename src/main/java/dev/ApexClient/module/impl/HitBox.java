package dev.ApexClient.module.impl;

import dev.ApexClient.event.EntityHitboxEvent;
import dev.ApexClient.event.Subscribe;
import dev.ApexClient.module.Module;
import dev.ApexClient.module.ModuleCategory;
import dev.ApexClient.setting.BooleanSetting;
import dev.ApexClient.setting.NumberSetting;
import dev.ApexClient.setting.Setting;
import net.minecraft.entity.player.PlayerEntity;

public class HitBox extends Module {
   private NumberSetting expand;
   private BooleanSetting enableRender;

   @Override
   public void init() {
      this.setModuleInfo(151, -1, ModuleCategory.COMBAT);
      this.expand = new NumberSetting(148, 0.0, 2.0, 0.5, 0.05);
      this.enableRender = new BooleanSetting(222, true);
      Setting[] settings = new Setting[]{this.enableRender, this.expand};
      this.addSettings(settings);
   }

   @Subscribe
   public void onTargetingMargin(EntityHitboxEvent event) {
      if (event.entity instanceof PlayerEntity) {
         event.callback.setReturnValue((float)this.expand.getValue());
      }
   }

   public double getExpand() {
      return !this.enableRender.isValue() ? 0.0 : this.expand.getValue();
   }
}
