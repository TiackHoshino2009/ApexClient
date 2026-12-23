package dev.ApexClient.hud;

import dev.ApexClient.module.Module;
import dev.ApexClient.setting.Setting;
import java.util.List;

public record ModuleSearchResult(Module module, List<Setting> matches) {
   public Module getModule() {
      return this.module;
   }
}
