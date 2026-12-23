package dev.ApexClient.gui.vip;

import dev.ApexClient.animation.Animations;
import dev.ApexClient.gui.ClickGuiScreen;
import dev.ApexClient.gui.GuiRenderer;
import dev.ApexClient.gui.GuiScale;
import dev.ApexClient.gui.ModuleWidget;
import dev.ApexClient.gui.Panel;
import dev.ApexClient.gui.Theme;
import dev.ApexClient.gui.setting.KeybindSettingWidget;
import dev.ApexClient.gui.setting.NumberSliderWidget;
import dev.ApexClient.gui.setting.SettingWidget;
import dev.ApexClient.module.Module;
import dev.ApexClient.render.color.Color;
import dev.ApexClient.util.ColorUtil;
import net.minecraft.client.gui.Click;
import net.minecraft.client.input.KeyInput;

public class VipInspectorPanel extends Panel {
   private static final Color KNOB_SHADOW = new Color(0, 0, 0, 110);
   private static final Color KNOB_HIGHLIGHT = new Color(255, 255, 255, 75);
   private Module inspectedModule;
   private ModuleWidget inspectedWidget;
   private int viewportX;
   private int viewportY;
   private int viewportWidth;
   private int viewportHeight;
   private double scrollOffset;
   private double targetScrollOffset;

   public VipInspectorPanel(ClickGuiScreen screen) {
      super(0, screen);
   }

   @Override
   public void init() {
   }

   @Override
   public void renderHeader(GuiRenderer renderer, float delta) {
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
      return 0;
   }

   @Override
   public int getRenderX() {
      return this.viewportX;
   }

   @Override
   public int getRenderY() {
      return (int)Math.round(this.viewportY - this.getRowHeight() - this.scrollOffset);
   }

   @Override
   public int getWidth() {
      return this.viewportWidth;
   }

   public Module getInspectedModule() {
      return this.inspectedModule;
   }

   public ModuleWidget getInspectedWidget() {
      return this.inspectedWidget;
   }

   public boolean hasModule() {
      return this.inspectedModule != null && this.inspectedWidget != null;
   }

   public void setModule(Module module) {
      if (module == null) {
         this.inspectedModule = null;
         this.inspectedWidget = null;
         this.scrollOffset = 0.0;
         this.targetScrollOffset = 0.0;
      } else {
         this.inspectedModule = module;
         this.inspectedWidget = new ModuleWidget(this, module, 0);
         this.inspectedWidget.expanded = true;
         this.inspectedWidget.collapseAll();
         this.inspectedWidget.animatedHeight = this.inspectedWidget.expandedHeight;
         this.scrollOffset = 0.0;
         this.targetScrollOffset = 0.0;
      }
   }

   public void renderInspector(GuiRenderer renderer, int x, int y, int width, int height, int mouseX, int mouseY, float delta) {
      this.viewportX = x;
      this.viewportY = y;
      this.viewportWidth = Math.max(120, width);
      this.viewportHeight = Math.max(40, height);
      if (this.hasModule()) {
         this.inspectedWidget.collapseAll();
         this.inspectedWidget.animatedHeight = this.inspectedWidget.expandedHeight;
         int totalHeight = Math.max(0, this.inspectedWidget.expandedHeight - this.getRowHeight());
         double maxScroll = Math.max(0.0, totalHeight - this.viewportHeight);
         this.targetScrollOffset = Math.max(0.0, Math.min(maxScroll, this.targetScrollOffset));
         this.scrollOffset = Animations.approach(this.scrollOffset, this.targetScrollOffset, 0.18);
         boolean mouseInsideViewport = this.isInsideViewport(mouseX, mouseY);
         int effectiveMouseX = mouseInsideViewport ? mouseX : -10000;
         int effectiveMouseY = mouseInsideViewport ? mouseY : -10000;
         renderer.pushScissorRectangle(this.viewportX, this.viewportY, this.viewportWidth, this.viewportHeight);

         try {
            for (SettingWidget widget : this.inspectedWidget.settings) {
               if (widget.setting.meetsVisibilityCondition()) {
                  double top = this.getRenderY() + widget.offsetY;
                  double bottom = top + widget.getHeight();
                  if (!(bottom < this.viewportY) && !(top > this.viewportY + this.viewportHeight)) {
                     widget.init();
                     widget.render(renderer, effectiveMouseX, effectiveMouseY, delta);
                  }
               }
            }

            this.renderSliderKnobs(renderer);
         } finally {
            renderer.popScissorRectangle();
         }

         if (maxScroll > 1.0) {
            double trackX = this.viewportX + this.viewportWidth - 4.0;
            double trackHeight = this.viewportHeight - 8.0;
            double thumbHeight = Math.max(20.0, trackHeight * ((double)this.viewportHeight / totalHeight));
            double ratio = this.scrollOffset / maxScroll;
            double thumbY = this.viewportY + 4.0 + ratio * (trackHeight - thumbHeight);
            renderer.fillRoundedRect(Theme.accent(140), trackX, thumbY, trackX + 2.5, thumbY + thumbHeight, 1.25);
         }
      }
   }

   private void renderSliderKnobs(GuiRenderer renderer) {
      for (SettingWidget widget : this.inspectedWidget.settings) {
         if (widget.setting.meetsVisibilityCondition()) {
            double top = this.getRenderY() + widget.offsetY;
            double bottom = top + widget.getHeight();
            if (!(bottom < this.viewportY) && !(top > this.viewportY + this.viewportHeight) && widget instanceof NumberSliderWidget slider) {
               double knobY = slider.getPanelY() + slider.offsetY + slider.getModuleOffset() + 40.0;
               double knobX = slider.getX() + slider.knobX;
               double radius = 3.5 + 2.0 * slider.hoverProgress;
               renderer.drawGlassCircle(KNOB_SHADOW, knobX, knobY, radius + 1.5);
               renderer.drawGlassCircle(Color.WHITE, knobX, knobY, radius);
               renderer.drawGlassCircle(KNOB_HIGHLIGHT, knobX, knobY - radius * 0.2, radius * 0.55);
            }
         }
      }
   }

   public boolean isInsideViewport(double mouseX, double mouseY) {
      return mouseX >= this.viewportX
         && mouseX <= this.viewportX + this.viewportWidth
         && mouseY >= this.viewportY
         && mouseY <= this.viewportY + this.viewportHeight;
   }

   public boolean handleScroll(double mouseX, double mouseY, double verticalAmount) {
      if (this.hasModule() && this.isInsideViewport(mouseX, mouseY)) {
         this.targetScrollOffset -= verticalAmount * 28.0;
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void mouseClicked(Click click, boolean doubled) {
      if (this.hasModule() && this.isInsideViewport(click.x(), click.y())) {
         for (SettingWidget widget : this.inspectedWidget.settings) {
            if (widget.setting.meetsVisibilityCondition()) {
               widget.mouseClicked(click, doubled);
            }
         }
      }
   }

   @Override
   public void mouseDragged(Click click, double deltaX, double deltaY) {
      if (this.hasModule()) {
         for (SettingWidget widget : this.inspectedWidget.settings) {
            if (widget.setting.meetsVisibilityCondition()) {
               widget.mouseDragged(click, deltaX, deltaY);
            }
         }
      }
   }

   @Override
   public void mouseReleased(Click click) {
      if (this.hasModule()) {
         for (SettingWidget widget : this.inspectedWidget.settings) {
            if (widget.setting.meetsVisibilityCondition()) {
               widget.mouseReleased(click);
            }
         }
      }
   }

   @Override
   public void keyPressed(KeyInput input) {
      if (this.hasModule()) {
         for (SettingWidget widget : this.inspectedWidget.settings) {
            if (widget.setting.meetsVisibilityCondition()) {
               widget.keyPressed(input);
            }
         }
      }
   }

   public boolean forwardKey(KeyInput input) {
      if (!this.hasModule()) {
         return false;
      }

      for (SettingWidget widget : this.inspectedWidget.settings) {
         if (widget instanceof KeybindSettingWidget keybind && keybind.onKey(input)) {
            return true;
         }
      }

      return false;
   }

   public boolean forwardMouseButton(int button) {
      if (!this.hasModule()) {
         return false;
      }

      for (SettingWidget widget : this.inspectedWidget.settings) {
         if (widget instanceof KeybindSettingWidget keybind && keybind.onMouseButton(button)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public void reset() {
      if (this.inspectedWidget != null) {
         this.inspectedWidget.reset();
      }
   }
}
