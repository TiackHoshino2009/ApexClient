package dev.ApexClient.gui;

import dev.ApexClient.KryptonClient;
import dev.ApexClient.module.Module;
import dev.ApexClient.module.ModuleCategory;
import dev.ApexClient.render.color.Color;
import dev.ApexClient.util.ColorUtil;
import java.util.ArrayList;

public class CategoryPanel extends Panel {
   private final ModuleCategory category;

   public CategoryPanel(int index, ModuleCategory category, ClickGuiScreen screen) {
      super(index, screen);
      this.category = category;
      this.buildContent();
   }

   @Override
   public void init() {
      int offset = GuiScale.LAYOUT[0];

      for (Module element : new ArrayList<>(KryptonClient.kryptonClient.getModuleManager().getModulesInCategory(this.category))) {
         ModuleWidget widget = new ModuleWidget(this, element, offset);
         widget.setVisible(true);
         this.children.add(widget);
         offset += GuiScale.LAYOUT[0];
      }
   }

   @Override
   public void renderHeader(GuiRenderer renderer, float delta) {
      String icon = this.category.iconName;
      String name = this.category.displayName;
      Color color = ColorUtil.accent(255, this.category.ordinal());
      this.drawHeaderIcon(renderer, icon, name, color);
   }

   @Override
   public Color getAccent(int index) {
      return ColorUtil.accent(255, index);
   }

   @Override
   public int getRowHeight() {
      return GuiScale.LAYOUT[0];
   }

   @Override
   public int getContentOffset() {
      return GuiScale.LAYOUT[0];
   }

   public ModuleCategory getCategory() {
      return this.category;
   }
}
