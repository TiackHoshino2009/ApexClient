package dev.ApexClient.gui.setting;

import dev.ApexClient.gui.ModuleWidget;
import dev.ApexClient.setting.Setting;

@FunctionalInterface
public interface SettingWidgetFactory {
   SettingWidget create(ModuleWidget var1, Setting var2, int var3);
}
