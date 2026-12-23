package dev.ApexClient.gui.setting;

import dev.ApexClient.KryptonClient;
import dev.ApexClient.gui.GuiRenderer;
import dev.ApexClient.gui.ModuleWidget;
import dev.ApexClient.gui.popup.ValueEditorScreen;
import dev.ApexClient.setting.Setting;
import dev.ApexClient.setting.StringSetting;
import net.minecraft.client.gui.Click;

public class StringSettingWidget extends SettingWidget {
   private final StringSetting stringSetting;

   public StringSettingWidget(ModuleWidget owner, Setting setting, int offsetY) {
      super(owner, setting, offsetY);
      this.stringSetting = (StringSetting)setting;
   }

   @Override
   public void renderContent(GuiRenderer renderer, int mouseX, int mouseY, float delta) {
      String text = this.stringSetting.getValue().isEmpty() ? "Edit..." : this.stringSetting.getValue();
      this.renderValueBox(renderer, mouseX, mouseY, text);
   }

   @Override
   public void mouseClicked(Click click, boolean doubleClick) {
      if (this.isHovered(click.x(), click.y()) && click.button() == 0) {
         KryptonClient.minecraftClient.setScreen(new ValueEditorScreen(this.stringSetting));
      }

      super.mouseClicked(click, doubleClick);
   }
}
