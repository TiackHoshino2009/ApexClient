package dev.ApexClient.module.impl;

import dev.ApexClient.KryptonClient;
import dev.ApexClient.event.PacketReceiveEvent;
import dev.ApexClient.event.Subscribe;
import dev.ApexClient.gui.AnimationMode;
import dev.ApexClient.gui.ClickGuiScreen;
import dev.ApexClient.gui.GuiScale;
import dev.ApexClient.gui.MenuLayout;
import dev.ApexClient.gui.Theme;
import dev.ApexClient.gui.ThemePalette;
import dev.ApexClient.module.Module;
import dev.ApexClient.module.ModuleCategory;
import dev.ApexClient.module.impl.mode.BlurQuality;
import dev.ApexClient.module.impl.mode.FontChoice;
import dev.ApexClient.render.text.FontManager;
import dev.ApexClient.setting.BooleanSetting;
import dev.ApexClient.setting.ColorPaletteSetting;
import dev.ApexClient.setting.EnumSetting;
import dev.ApexClient.setting.NumberSetting;
import dev.ApexClient.setting.Setting;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.network.packet.s2c.play.OpenScreenS2CPacket;

public class ClickGUI extends Module {
   public static final ColorPaletteSetting accentColor = new ColorPaletteSetting(202, 128, 112, 255, 255);
   public static final NumberSetting guiScale = new NumberSetting(57, 0.5, 1.2, 1.1, 0.1);
   public static final NumberSetting windowAlpha = new NumberSetting(109, 0.0, 255.0, 185.0, 1.0);
   public static final BooleanSetting breathing = new BooleanSetting(230, false);
   public static final BooleanSetting rgb = new BooleanSetting(83, false);
   public static final BooleanSetting background = new BooleanSetting(210, true);
   public static final EnumSetting<FontChoice> font = new EnumSetting<>(184, FontChoice.Minecraft, FontChoice.class);
   public static final EnumSetting<ThemePalette> theme = new EnumSetting<ThemePalette>(11, ThemePalette.OBSIDIAN, ThemePalette.class) {
      @Override
      public String getLabel() {
         return "Theme";
      }

      @Override
      public String getDescription() {
         return "Select the VIP UI color palette";
      }
   };
   public static final EnumSetting<MenuLayout> menuLayout = new EnumSetting<MenuLayout>(250, MenuLayout.VIP, MenuLayout.class) {
      @Override
      public String getLabel() {
         return "Menu Layout";
      }

      @Override
      public String getDescription() {
         return "Switch between the VIP Dashboard and Classic Panels";
      }
   };
   public static final BooleanSetting blur = new BooleanSetting(139, true);
   public static final EnumSetting<BlurQuality> blurQuality = new EnumSetting<>(221, BlurQuality.Low, BlurQuality.class);
   public static final NumberSetting blurStrength = new NumberSetting(76, 1.0, 4.0, 2.5, 0.25);
   public static final NumberSetting roundness = new NumberSetting(20, 1.0, 10.0, 5.0, 1.0);
   public static final EnumSetting<AnimationMode> animations = new EnumSetting<>(146, AnimationMode.Normal, AnimationMode.class);
   public static final BooleanSetting msaa = new BooleanSetting(92, true);
   private BooleanSetting preventClose;

   @Override
   public void init() {
      this.setModuleInfo(240, 344, ModuleCategory.CLIENT);
      this.preventClose = new BooleanSetting(63, true);
      font.onChanged(ClickGUI::applyFont);
      theme.onChanged(ClickGUI::applyTheme);
      blurQuality.setVisibility(blur::isValue);
      blurStrength.setVisibility(blur::isValue);
      Setting[] settings = new Setting[]{
         menuLayout,
         guiScale,
         windowAlpha,
         background,
         this.preventClose,
         roundness,
         animations,
         msaa,
         font,
         theme,
         blur,
         blurQuality,
         blurStrength,
         rgb,
         accentColor
      };
      this.addSettings(settings);
      applyFontAndTheme();
   }

   public void applyLayout() {
      long value = this.getDataValue(0L);

      for (int i = 0; i < 6; i++) {
         GuiScale.LAYOUT[i] = (int)(value >>> 8 * i & 255L);
      }
   }

   private static void applyFontAndTheme() {
      FontManager.setFont(font.getValue().fontName);
      Theme.apply(theme.getValue());
   }

   @Override
   public void onEnable() {
      KryptonClient.kryptonClient.getMailBox().refreshIfChanged();
      KryptonClient.kryptonClient.previousScreen = this.client.currentScreen;
      Screen screen = KryptonClient.kryptonClient.clickGuiScreen;
      if (screen != null) {
         this.client.setScreenAndRender(KryptonClient.kryptonClient.clickGuiScreen);
         super.onEnable();
      } else {
         screen = this.client.currentScreen;
         if (screen instanceof InventoryScreen) {
            KryptonClient.kryptonClient.openedFromInventory = true;
         }

         super.onEnable();
      }
   }

   @Override
   public void onDisable() {
      Screen screen = this.client.currentScreen;
      if (screen instanceof ClickGuiScreen) {
         KryptonClient.kryptonClient.clickGuiScreen.close();
         this.client.setScreenAndRender(KryptonClient.kryptonClient.previousScreen);
         KryptonClient.kryptonClient.clickGuiScreen.onClosed();
         super.onDisable();
      } else {
         screen = this.client.currentScreen;
         if (screen instanceof InventoryScreen) {
            KryptonClient.kryptonClient.openedFromInventory = false;
         }

         super.onDisable();
      }
   }

   @Subscribe
   public void onPacketReceive(PacketReceiveEvent event) {
      if (KryptonClient.kryptonClient.openedFromInventory) {
         if (event.packet instanceof OpenScreenS2CPacket) {
            if (this.preventClose.isValue()) {
               event.cancel();
            }
         }
      }
   }

   private static void applyTheme() {
      Theme.apply(theme.getValue());
   }

   private static void applyFont() {
      FontManager.setFont(font.getValue().fontName);
   }
}
