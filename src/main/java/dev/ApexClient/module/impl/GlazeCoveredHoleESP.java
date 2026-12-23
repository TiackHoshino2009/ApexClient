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
import dev.ApexClient.util.world.ChunkScanPool;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.CarpetBlock;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.world.chunk.WorldChunk;

public class GlazeCoveredHoleESP extends Module {
   private NumberSetting chunkRange;
   private BooleanSetting tracers;
   private volatile Set<ChunkPos> flagged = Set.of();
   private final AtomicBoolean scanning = new AtomicBoolean(false);
   private int cooldown = 0;

   @Override
   public String getName() {
      return "CoveredHoleESP";
   }

   @Override
   public String getDescription() {
      return "Glaze async scanner for covered 1x1 trap holes (carpet/trapdoor over shaft).";
   }

   @Override
   public void init() {
      this.setModuleInfo(271, -1, ModuleCategory.GLAZE);
      this.chunkRange = new NumberSetting(1, 2.0, 20.0, 10.0, 1.0) {
         @Override
         public String getLabel() {
            return "Chunk Range";
         }

         @Override
         public String getDescription() {
            return "Chunk radius to scan";
         }
      };
      this.tracers = new BooleanSetting(2, false) {
         @Override
         public String getLabel() {
            return "Tracers";
         }

         @Override
         public String getDescription() {
            return "Draw tracers to covered hole chunks";
         }
      };
      this.addSettings(new Setting[]{this.chunkRange, this.tracers});
   }

   @Override
   public void onEnable() {
      this.flagged = Set.of();
      this.cooldown = 0;
   }

   @Subscribe
   public void onWorldTick(WorldTickEvent event) {
      if (this.client.world != null && this.client.player != null) {
         if (this.cooldown > 0) {
            this.cooldown--;
         } else if (this.scanning.compareAndSet(false, true)) {
            this.cooldown = 30;
            List<WorldChunk> snapshot = new ArrayList<>();

            for (WorldChunk chunk : WorldUtils.loadedChunks()) {
               if (BlockPosMath.isChunkInRange(this.chunkRange, chunk.getPos().x, chunk.getPos().z)) {
                  snapshot.add(chunk);
               }
            }

            ChunkScanPool.submit(() -> {
               try {
                  Set<ChunkPos> found = new HashSet<>();
                  Mutable mut = new Mutable();

                  for (WorldChunk chunkx : snapshot) {
                     ChunkPos cp = chunkx.getPos();
                     boolean hit = false;
                     int x = 1;

                     label119:
                     while (true) {
                        if (x < 15 && !hit) {
                           int z = 1;

                           label114:
                           while (true) {
                              if (z < 15 && !hit) {
                                 for (int y = 72; y >= 20; y--) {
                                    mut.set(cp.getStartX() + x, y, cp.getStartZ() + z);
                                    Block b = chunkx.getBlockState(mut).getBlock();
                                    if (b instanceof CarpetBlock || b instanceof TrapdoorBlock) {
                                       int air = 0;

                                       for (int dy = 1; dy <= 10; dy++) {
                                          mut.set(cp.getStartX() + x, y - dy, cp.getStartZ() + z);
                                          if (!chunkx.getBlockState(mut).isOf(Blocks.AIR)) {
                                             break;
                                          }

                                          air++;
                                       }

                                       if (air >= 8) {
                                          hit = true;
                                          z += 2;
                                          continue label114;
                                       }
                                    }
                                 }
                              }

                              x += 2;
                              continue label119;
                           }
                        }

                        if (hit) {
                           found.add(cp);
                        }
                        break;
                     }
                  }

                  this.flagged = Set.copyOf(found);
               } finally {
                  this.scanning.set(false);
               }
            });
         }
      }
   }

   @Subscribe
   public void onRender3D(Render3DEvent event) {
      Color fill = new Color(255, 130, 55, 38);
      Color line = new Color(255, 160, 75, 230);
      boolean drawTracer = this.tracers.isValue();

      for (ChunkPos cp : this.flagged) {
         ChunkRenderUtil.drawVipChunk(event.renderer, cp, fill, line, drawTracer);
      }
   }
}
