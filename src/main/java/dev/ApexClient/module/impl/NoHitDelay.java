package dev.ApexClient.module.impl;

import dev.ApexClient.event.AttackEvent;
import dev.ApexClient.event.BlockBreakingEvent;
import dev.ApexClient.event.Subscribe;
import dev.ApexClient.module.Module;
import dev.ApexClient.module.ModuleCategory;
import dev.ApexClient.setting.BlockListSetting;
import dev.ApexClient.setting.BooleanSetting;
import dev.ApexClient.setting.ItemSetting;
import dev.ApexClient.setting.Setting;
import java.util.HashSet;
import net.minecraft.block.Block;
import net.minecraft.item.Items;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;

public class NoHitDelay extends Module {
   private BooleanSetting onlyItem;
   private ItemSetting item;
   private BooleanSetting air;
   private BooleanSetting blocks;
   private BlockListSetting whitelistBlocks;

   @Override
   public void init() {
      this.setModuleInfo(193, -1, ModuleCategory.COMBAT);
      this.onlyItem = new BooleanSetting(251, true);
      this.item = new ItemSetting(50, Items.AIR);
      this.air = new BooleanSetting(92, true);
      this.blocks = new BooleanSetting(191, false);
      this.whitelistBlocks = new BlockListSetting(4, new HashSet<>());
      Setting[] settings = new Setting[]{this.onlyItem, this.item, this.air, this.blocks, this.whitelistBlocks};
      this.addSettings(settings);
   }

   private boolean isHoldingItem() {
      boolean onlySelected = this.onlyItem.isValue();
      return !onlySelected ? true : this.client.player.getMainHandStack().getItem() == this.item.getValue();
   }

   @Subscribe
   public void onAttack(AttackEvent event) {
      boolean itemMatches = this.isHoldingItem();
      if (itemMatches) {
         switch (this.client.crosshairTarget.getType()) {
            case MISS:
               if (this.air.isValue()) {
                  event.cancel();
               }

               return;
            case BLOCK:
               if (!this.blocks.isValue()) {
                  return;
               } else if (this.whitelistBlocks.getValues().isEmpty()) {
                  event.cancel();
                  return;
               } else {
                  BlockHitResult blockHit = (BlockHitResult)this.client.crosshairTarget;
                  Block block = this.client.world.getBlockState(blockHit.getBlockPos()).getBlock();
                  if (this.whitelistBlocks.getValues().contains(block)) {
                     return;
                  }

                  event.cancel();
                  return;
               }
         }
      }
   }

   @Subscribe
   public void onBlockBreaking(BlockBreakingEvent event) {
      if (this.isHoldingItem()) {
         if (this.client.crosshairTarget.getType() == Type.BLOCK) {
            if (this.blocks.isValue()) {
               if (this.whitelistBlocks.getValues().isEmpty()) {
                  event.cancel();
               } else {
                  BlockHitResult blockHit = (BlockHitResult)this.client.crosshairTarget;
                  Block block = this.client.world.getBlockState(blockHit.getBlockPos()).getBlock();
                  if (!this.whitelistBlocks.getValues().contains(block)) {
                     event.cancel();
                  }
               }
            }
         }
      }
   }
}
