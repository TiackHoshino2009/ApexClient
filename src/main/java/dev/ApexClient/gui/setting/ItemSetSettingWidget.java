package dev.ApexClient.gui.setting;

import dev.ApexClient.KryptonClient;
import dev.ApexClient.gui.GuiRenderer;
import dev.ApexClient.gui.ModuleWidget;
import dev.ApexClient.gui.popup.ItemPickerScreen;
import dev.ApexClient.setting.ItemSetSetting;
import dev.ApexClient.setting.Setting;
import net.minecraft.client.gui.Click;

public class ItemSetSettingWidget extends SettingWidget {
   private final ItemSetSetting<?> itemSetSetting;
   private static final String SELECTED_SUFFIX = " selected";

   public ItemSetSettingWidget(ModuleWidget owner, Setting setting, int offsetY) {
      super(owner, setting, offsetY);
      this.itemSetSetting = (ItemSetSetting<?>)setting;
   }

   @Override
   public void renderContent(GuiRenderer renderer, int mouseX, int mouseY, float delta) {
      this.renderValueBox(renderer, mouseX, mouseY, this.itemSetSetting.getValues().size() + " selected");
   }

   @Override
   public void mouseClicked(Click click, boolean doubleClick) {
      if (this.isHovered(click.x(), click.y()) && click.button() == 0) {
         KryptonClient.minecraftClient.setScreen(ItemPickerScreen.forItemSet(this.itemSetSetting));
      }

      super.mouseClicked(click, doubleClick);
   }
}
