package dev.ApexClient.module.impl;

import dev.ApexClient.event.BlockAttackEvent;
import dev.ApexClient.event.Subscribe;
import dev.ApexClient.event.WorldTickEvent;
import dev.ApexClient.module.Module;
import dev.ApexClient.module.ModuleCategory;
import dev.ApexClient.setting.BooleanSetting;
import dev.ApexClient.setting.NumberSetting;
import dev.ApexClient.setting.Setting;
import dev.ApexClient.util.InventoryUtils;
import java.util.function.Predicate;
import net.minecraft.block.BambooBlock;
import net.minecraft.block.BambooShootBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.LeavesBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ShearsItem;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.ItemTags;

public class AutoTool extends Module {
   private BooleanSetting antiBreak;
   private NumberSetting antiBreakPercentage;
   private boolean switchPending;
   private int switchDelayTicks;
   private int bestSlot;

   @Override
   public void init() {
      this.setModuleInfo(53, -1, ModuleCategory.MISC);
      this.antiBreak = new BooleanSetting(240, true);
      this.antiBreakPercentage = new NumberSetting(217, 1.0, 100.0, 5.0, 1.0);
      this.antiBreakPercentage.setVisibility(this.antiBreak::isValue);
      Setting[] settings = new Setting[]{this.antiBreak, this.antiBreakPercentage};
      this.addSettings(settings);
   }

   public static double getToolScore(ItemStack stack, BlockState state, Predicate<ItemStack> toolPredicate) {
      if (!toolPredicate.test(stack)) {
         return -1.0;
      } else if (!isTool(stack)) {
         return -1.0;
      } else {
         return !stack.isSuitableFor(state)
               && (!stack.isIn(ItemTags.SWORDS) || !(state.getBlock() instanceof BambooBlock) && !(state.getBlock() instanceof BambooShootBlock))
               && (!(stack.getItem() instanceof ShearsItem) || !(state.getBlock() instanceof LeavesBlock))
               && !state.isIn(BlockTags.WOOL)
            ? -1.0
            : 0.0 + stack.getMiningSpeedMultiplier(state) * 1000.0F;
      }
   }

   public static boolean isTool(ItemStack stack) {
      return stack.isIn(ItemTags.AXES)
         || stack.isIn(ItemTags.HOES)
         || stack.isIn(ItemTags.PICKAXES)
         || stack.isIn(ItemTags.SHOVELS)
         || stack.getItem() instanceof ShearsItem;
   }

   @Subscribe
   public void onWorldTick(WorldTickEvent event) {
      if (this.switchDelayTicks <= 0 && this.switchPending && this.bestSlot != -1) {
         InventoryUtils.selectSlot(this.bestSlot);
         this.switchPending = false;
      } else {
         this.switchDelayTicks--;
      }
   }

   @Subscribe
   public void onBlockAttack(BlockAttackEvent event) {
      BlockState state = this.client.world.getBlockState(event.position);
      ItemStack held = this.client.player.getMainHandStack();
      double bestScore = -1.0;
      this.bestSlot = -1;

      for (int slot = 0; slot < 9; slot++) {
         ItemStack candidate = this.client.player.getInventory().getStack(slot);
         double score = getToolScore(candidate, state, this::isUsable);
         if (!(score < 0.0) && score > bestScore) {
            bestScore = score;
            this.bestSlot = slot;
         }
      }

      if (this.bestSlot != -1 && bestScore > getToolScore(held, state, stack -> this.isUsable(stack)) || this.isNearlyBroken(held) || !isTool(held)) {
         InventoryUtils.selectSlot(this.bestSlot);
      }

      ItemStack current = this.client.player.getMainHandStack();
      if (this.isNearlyBroken(current) && isTool(current)) {
         this.client.options.attackKey.setPressed(false);
         event.cancel();
      }
   }

   private boolean isNearlyBroken(ItemStack stack) {
      if (!this.antiBreak.isValue()) {
         return false;
      }

      int remaining = stack.getMaxDamage() - stack.getDamage();
      return remaining < stack.getMaxDamage() * this.antiBreakPercentage.getInt() / 100;
   }

   private boolean isUsable(ItemStack stack) {
      return !this.isNearlyBroken(stack);
   }
}
