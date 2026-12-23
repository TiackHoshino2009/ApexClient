package dev.ApexClient.module.impl;

import dev.ApexClient.event.Render3DEvent;
import dev.ApexClient.event.Subscribe;
import dev.ApexClient.event.WorldTickEvent;
import dev.ApexClient.module.Module;
import dev.ApexClient.module.ModuleCategory;
import dev.ApexClient.render.ChunkRenderUtil;
import dev.ApexClient.render.color.Color;
import dev.ApexClient.setting.BooleanSetting;
import dev.ApexClient.setting.NumberSetting;
import dev.ApexClient.setting.Setting;
import dev.ApexClient.util.WorldUtils;
import dev.ApexClient.util.world.BlockPosMath;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.block.entity.DropperBlockEntity;
import net.minecraft.block.entity.HopperBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.WorldChunk;

public class StashFinder extends Module {
   private NumberSetting minBlocks;
   private NumberSetting maxY;
   private NumberSetting chunkRange;
   private BooleanSetting tracers;
   private BooleanSetting chatAlert;
   private final List<BlockPos> stashTargets = new ArrayList<>();
   private final Set<Long> alertedChunks = new HashSet<>();
   private int scanCooldown = 0;

   @Override
   public String getName() {
      return "StashFinder";
   }

   @Override
   public String getDescription() {
      return "Finds hidden stash chunks (shulkers, sorters, chests) and highlights full chunks.";
   }

   @Override
   public void init() {
      this.setModuleInfo(253, -1, ModuleCategory.BASEFINDING);
      this.minBlocks = new NumberSetting(1, 2.0, 30.0, 3.0, 1.0) {
         @Override
         public String getLabel() {
            return "Min Stash Blocks";
         }

         @Override
         public String getDescription() {
            return "Minimum stash blocks per chunk to trigger";
         }
      };
      this.maxY = new NumberSetting(2, -64.0, 320.0, 128.0, 4.0) {
         @Override
         public String getLabel() {
            return "Max Y Level";
         }

         @Override
         public String getDescription() {
            return "Ignore blocks above this Y level";
         }
      };
      this.chunkRange = new NumberSetting(3, 2.0, 32.0, 14.0, 1.0) {
         @Override
         public String getLabel() {
            return "Chunk Range";
         }

         @Override
         public String getDescription() {
            return "Chunk radius to scan for stashes";
         }
      };
      this.tracers = new BooleanSetting(4, true) {
         @Override
         public String getLabel() {
            return "Tracers";
         }

         @Override
         public String getDescription() {
            return "Draw tracer lines to detected stashes";
         }
      };
      this.chatAlert = new BooleanSetting(5, true) {
         @Override
         public String getLabel() {
            return "Chat Alert";
         }

         @Override
         public String getDescription() {
            return "Print stash coordinates to chat";
         }
      };
      this.addSettings(new Setting[]{this.minBlocks, this.maxY, this.chunkRange, this.tracers, this.chatAlert});
   }

   @Override
   public void onEnable() {
      this.stashTargets.clear();
      this.alertedChunks.clear();
      this.scanCooldown = 0;
   }

   @Override
   public void onDisable() {
      this.stashTargets.clear();
   }

   @Subscribe
   public void onWorldTick(WorldTickEvent event) {
      if (this.client.world != null && this.client.player != null) {
         if (this.scanCooldown > 0) {
            this.scanCooldown--;
         } else {
            this.scanCooldown = 25;
            List<BlockPos> targets = new ArrayList<>();
            int threshold = this.minBlocks.getInt();
            int maxYVal = this.maxY.getInt();

            for (WorldChunk chunk : WorldUtils.loadedChunks()) {
               if (BlockPosMath.isChunkInRange(this.chunkRange, chunk.getPos().x, chunk.getPos().z)) {
                  List<BlockPos> inChunk = new ArrayList<>();

                  for (BlockPos pos : chunk.getBlockEntityPositions()) {
                     if (pos.getY() <= maxYVal) {
                        BlockEntity be = this.client.world.getBlockEntity(pos);
                        if (be instanceof ShulkerBoxBlockEntity
                           || be instanceof ChestBlockEntity
                           || be instanceof HopperBlockEntity
                           || be instanceof DropperBlockEntity
                           || be instanceof DispenserBlockEntity) {
                           inChunk.add(pos);
                        }
                     }
                  }

                  if (inChunk.size() >= threshold) {
                     BlockPos first = inChunk.get(0);
                     targets.add(first);
                     long key = chunk.getPos().toLong();
                     if (this.chatAlert.isValue() && this.alertedChunks.add(key)) {
                        this.client
                           .player
                           .sendMessage(
                              Text.literal(
                                 "§a[ApexClient++] §eStash found at §f"
                                    + first.getX()
                                    + ", "
                                    + first.getY()
                                    + ", "
                                    + first.getZ()
                                    + " §7("
                                    + inChunk.size()
                                    + " blocks in chunk)"
                              ),
                              false
                           );
                     }
                  }
               }
            }

            this.stashTargets.clear();
            this.stashTargets.addAll(targets);
         }
      }
   }

   @Subscribe
   public void onRender3D(Render3DEvent event) {
      if (!this.stashTargets.isEmpty()) {
         Color fill = new Color(85, 255, 165, 36);
         Color line = new Color(95, 255, 180, 235);
         Set<Long> renderedChunks = new HashSet<>();
         boolean drawTracer = this.tracers.isValue();

         for (BlockPos pos : this.stashTargets) {
            int cx = pos.getX() >> 4;
            int cz = pos.getZ() >> 4;
            long key = (long)cx << 32 ^ cz & 4294967295L;
            if (renderedChunks.add(key)) {
               ChunkRenderUtil.drawVipChunk(event.renderer, cx << 4, cz << 4, 63.02, fill, line, drawTracer);
            }
         }
      }
   }
}
