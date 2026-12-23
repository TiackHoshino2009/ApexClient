package dev.ApexClient.module.impl;

import dev.ApexClient.event.Subscribe;
import dev.ApexClient.event.WorldTickEvent;
import dev.ApexClient.mixin.HandledScreenMixin;
import dev.ApexClient.module.Module;
import dev.ApexClient.module.ModuleCategory;
import dev.ApexClient.setting.BooleanSetting;
import dev.ApexClient.setting.NumberSetting;
import dev.ApexClient.setting.Setting;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;

public class HoverTotem extends Module {
   private NumberSetting tickDelay;
   private BooleanSetting hotbarTotem;
   private NumberSetting hotbarSlot;
   private BooleanSetting autoSwitchToTotem;
   private int delayTicks;

   @Override
   public void init() {
      this.setModuleInfo(145, -1, ModuleCategory.COMBAT);
      this.tickDelay = new NumberSetting(176, 0.0, 20.0, 0.0, 1.0);
      this.hotbarTotem = new BooleanSetting(162, true);
      this.hotbarSlot = new NumberSetting(116, 1.0, 9.0, 1.0, 1.0);
      this.autoSwitchToTotem = new BooleanSetting(182, false);
      this.hotbarSlot.setVisibility(this.hotbarTotem::isValue);
      this.autoSwitchToTotem.setVisibility(this.hotbarTotem::isValue);
      Setting[] settings = new Setting[]{this.tickDelay, this.hotbarTotem, this.hotbarSlot, this.autoSwitchToTotem};
      this.addSettings(settings);
   }

   @Override
   public void onEnable() {
      this.resetDelay();
      super.onEnable();
   }

   @Subscribe
   public void onWorldTick(WorldTickEvent event) {
      if (this.client.player != null) {
         if (!(this.client.currentScreen instanceof InventoryScreen inventoryScreen)) {
            this.resetDelay();
         } else {
            Slot focusedSlot = ((HandledScreenMixin)inventoryScreen).getFocusedSlot();
            int maxSlotIndex = (int)this.getDataValue(-1L);
            if (focusedSlot != null && focusedSlot.getIndex() <= maxSlotIndex) {
               if (this.autoSwitchToTotem.isValue()) {
                  this.client.player.getInventory().setSelectedSlot(this.hotbarSlot.getInt() - 1);
               }

               if (focusedSlot.getStack().getItem() == Items.TOTEM_OF_UNDYING) {
                  if (this.delayTicks > 0) {
                     this.delayTicks--;
                  } else {
                     int slotIndex = focusedSlot.getIndex();
                     int syncId = inventoryScreen.getScreenHandler().syncId;
                     if (!this.client.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) {
                        this.swapToOffhand(syncId, slotIndex);
                     } else if (this.hotbarTotem.isValue()) {
                        int hotbarIndex = this.hotbarSlot.getInt() - 1;
                        if (!this.client.player.getInventory().getStack(hotbarIndex).isOf(Items.TOTEM_OF_UNDYING)) {
                           this.swapToHotbar(syncId, slotIndex, hotbarIndex);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void swapToOffhand(int syncId, int slotIndex) {
      this.client.interactionManager.clickSlot(syncId, slotIndex, 40, SlotActionType.SWAP, this.client.player);
      this.resetDelay();
   }

   private void swapToHotbar(int syncId, int slotIndex, int hotbarIndex) {
      this.client.interactionManager.clickSlot(syncId, slotIndex, hotbarIndex, SlotActionType.SWAP, this.client.player);
      this.resetDelay();
   }

   private void resetDelay() {
      this.delayTicks = this.tickDelay.getInt();
   }
}
