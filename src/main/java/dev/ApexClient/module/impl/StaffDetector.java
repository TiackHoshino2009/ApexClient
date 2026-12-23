package dev.ApexClient.module.impl;

import dev.ApexClient.event.Subscribe;
import dev.ApexClient.event.WorldTickEvent;
import dev.ApexClient.module.Module;
import dev.ApexClient.module.ModuleCategory;
import dev.ApexClient.setting.BooleanSetting;
import dev.ApexClient.setting.Setting;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.Text;

public class StaffDetector extends Module {
   private static final String[] STAFF_KEYWORDS = new String[]{"mod", "admin", "staff", "helper", "owner", "dev", "jr", "sr"};
   private BooleanSetting chatAlert;
   private final Set<String> knownPlayers = new HashSet<>();
   private final Set<String> flaggedStaff = new HashSet<>();
   private int tickCooldown = 0;

   @Override
   public String getName() {
      return "StaffDetector";
   }

   @Override
   public String getDescription() {
      return "Alerts when potential staff members appear or vanish in the server tablist.";
   }

   @Override
   public void init() {
      this.setModuleInfo(258, -1, ModuleCategory.MISC);
      this.chatAlert = new BooleanSetting(1, true) {
         @Override
         public String getLabel() {
            return "Chat Alert";
         }

         @Override
         public String getDescription() {
            return "Send chat warning when staff is detected";
         }
      };
      this.addSettings(new Setting[]{this.chatAlert});
   }

   @Override
   public void onEnable() {
      this.knownPlayers.clear();
      this.flaggedStaff.clear();
      this.tickCooldown = 0;
   }

   @Subscribe
   public void onWorldTick(WorldTickEvent event) {
      if (this.client.player != null && this.client.getNetworkHandler() != null) {
         if (this.tickCooldown > 0) {
            this.tickCooldown--;
         } else {
            this.tickCooldown = 40;
            Set<String> current = new HashSet<>();

            for (PlayerListEntry entry : this.client.getNetworkHandler().getPlayerList()) {
               String name = entry.getProfile().name();
               if (name != null && !name.isEmpty()) {
                  current.add(name);
                  String lower = name.toLowerCase(Locale.ROOT);
                  String display = entry.getDisplayName() != null ? entry.getDisplayName().getString().toLowerCase(Locale.ROOT) : "";
                  boolean looksLikeStaff = false;

                  for (String kw : STAFF_KEYWORDS) {
                     if (display.contains("[" + kw) || display.contains(kw + "]") || lower.contains(kw + "_")) {
                        looksLikeStaff = true;
                        break;
                     }
                  }

                  if (looksLikeStaff && this.flaggedStaff.add(name) && this.chatAlert.isValue()) {
                     this.client.player.sendMessage(Text.literal("§c[Apex++ StaffDetector] §ePossible staff online: §f" + name), false);
                  }
               }
            }

            this.knownPlayers.clear();
            this.knownPlayers.addAll(current);
         }
      }
   }
}
