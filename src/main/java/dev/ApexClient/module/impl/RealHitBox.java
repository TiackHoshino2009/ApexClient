package dev.ApexClient.module.impl;

import dev.ApexClient.module.Module;
import dev.ApexClient.module.ModuleCategory;

public class RealHitBox extends Module {
   private static RealHitBox realHitBox;

   public static RealHitBox getRealHitBox() {
      return realHitBox;
   }

   @Override
   public void init() {
      realHitBox = this;
      this.setModuleInfo(195, -1, ModuleCategory.RENDER);
   }
}
