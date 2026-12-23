package dev.ApexClient.module.impl;

import dev.ApexClient.event.KeyInputEvent;
import dev.ApexClient.event.MouseButtonEvent;
import dev.ApexClient.event.Subscribe;
import dev.ApexClient.gui.ClickGuiScreen;
import dev.ApexClient.module.KryptonScreen;
import dev.ApexClient.module.Module;
import dev.ApexClient.module.ModuleCategory;
import dev.ApexClient.setting.BooleanSetting;
import dev.ApexClient.setting.ChatMacroEntry;
import dev.ApexClient.setting.ChatMacroSetting;
import dev.ApexClient.setting.Setting;
import net.minecraft.client.gui.screen.ChatScreen;

public class ChatMacro extends Module {
   public ChatMacroSetting macros;
   public BooleanSetting workInGuis;

   @Override
   public void init() {
      this.setModuleInfo(106, -1, ModuleCategory.CLIENT);
      ChatMacroSetting macroSetting = new ChatMacroSetting();
      this.macros = macroSetting.excludeFromSharing();
      this.workInGuis = new BooleanSetting(114, false);
      Setting[] settings = new Setting[]{this.macros, this.workInGuis};
      this.addSettings(settings);
   }

   @Subscribe
   public void onKeyInput(KeyInputEvent event) {
      if (this.client.player != null) {
         if (!(this.client.currentScreen instanceof ChatScreen)) {
            if (!(this.client.currentScreen instanceof KryptonScreen)) {
               if (!(this.client.currentScreen instanceof ClickGuiScreen)) {
                  if (this.workInGuis.isValue() || this.client.currentScreen == null) {
                     if (event.action == 1) {
                        for (ChatMacroEntry macro : this.macros.getEntries()) {
                           if (macro.key == event.input.key() && macro.key != -1) {
                              this.sendMessage(macro.message);
                              return;
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @Subscribe
   public void onMouseButton(MouseButtonEvent event) {
      if (this.client.player != null) {
         if (!(this.client.currentScreen instanceof ChatScreen)) {
            if (!(this.client.currentScreen instanceof KryptonScreen)) {
               if (!(this.client.currentScreen instanceof ClickGuiScreen)) {
                  if (this.workInGuis.isValue() || this.client.currentScreen == null) {
                     if (event.action == 1) {
                        for (ChatMacroEntry macro : this.macros.getEntries()) {
                           if (macro.key == event.click.button() && macro.key != -1) {
                              this.sendMessage(macro.message);
                              return;
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void sendMessage(String message) {
      if (message != null && !message.isEmpty()) {
         if (message.startsWith("/")) {
            this.client.getNetworkHandler().sendChatCommand(message.substring(1));
         } else {
            this.client.getNetworkHandler().sendChatMessage(message);
         }
      }
   }
}
