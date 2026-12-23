package dev.ApexClient.module.impl;

import dev.ApexClient.module.Module;
import dev.ApexClient.module.ModuleCategory;

public class Fullbright extends Module {
   private static Fullbright fullbright;

   public static Fullbright getFullbright() {
      return fullbright;
   }

   @Override
   public void init() {
      fullbright = this;
      this.setModuleInfo(218, -1, ModuleCategory.RENDER);
   }
}
