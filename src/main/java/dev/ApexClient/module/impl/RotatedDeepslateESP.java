package dev.ApexClient.module.impl;

import dev.ApexClient.event.Render3DEvent;
import dev.ApexClient.event.Subscribe;
import dev.ApexClient.event.WorldTickEvent;
import dev.ApexClient.module.Module;
import dev.ApexClient.module.ModuleCategory;
import dev.ApexClient.render.BoxRenderMode;
import dev.ApexClient.render.Renderer3D;
import dev.ApexClient.render.color.Color;
import dev.ApexClient.setting.BooleanSetting;
import dev.ApexClient.setting.NumberSetting;
import dev.ApexClient.setting.Setting;
import dev.ApexClient.util.WorldUtils;
import dev.ApexClient.util.world.BlockPosMath;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction.Axis;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;

public class RotatedDeepslateESP extends Module {
   private NumberSetting minBlocks;
   private NumberSetting chunkRange;
   private BooleanSetting tracers;
   private final Set<ChunkPos> flaggedChunks = new HashSet<>();
   private int scanCooldown = 0;

   @Override
   public String getName() {
      return "RotatedDeepslate";
   }

   @Override
   public String getDescription() {
      return "Detects player-placed rotated deepslate chunks to locate hidden underground bases.";
   }

   @Override
   public void init() {
      this.setModuleInfo(256, -1, ModuleCategory.BASEFINDING);
      this.minBlocks = new NumberSetting(1, 1.0, 25.0, 3.0, 1.0) {
         @Override
         public String getLabel() {
            return "Min Rotated";
         }

         @Override
         public String getDescription() {
            return "Minimum rotated deepslate blocks per chunk";
         }
      };
      this.chunkRange = new NumberSetting(2, 2.0, 24.0, 10.0, 1.0) {
         @Override
         public String getLabel() {
            return "Chunk Range";
         }

         @Override
         public String getDescription() {
            return "Radius of chunks to scan";
         }
      };
      this.tracers = new BooleanSetting(3, false) {
         @Override
         public String getLabel() {
            return "Tracers";
         }

         @Override
         public String getDescription() {
            return "Draw tracer lines to rotated deepslate chunks";
         }
      };
      this.addSettings(new Setting[]{this.minBlocks, this.chunkRange, this.tracers});
   }

   @Override
   public void onEnable() {
      this.flaggedChunks.clear();
      this.scanCooldown = 0;
   }

   @Override
   public void onDisable() {
      this.flaggedChunks.clear();
   }

   @Subscribe
   public void onWorldTick(WorldTickEvent event) {
      if (this.client.world != null && this.client.player != null) {
         if (this.scanCooldown > 0) {
            this.scanCooldown--;
         } else {
            this.scanCooldown = 25;
            int min = this.minBlocks.getInt();
            Set<ChunkPos> found = new HashSet<>();

            for (WorldChunk chunk : WorldUtils.loadedChunks()) {
               ChunkPos cp = chunk.getPos();
               if (BlockPosMath.isChunkInRange(this.chunkRange, cp.x, cp.z)) {
                  int count = 0;

                  for (ChunkSection section : chunk.getSectionArray()) {
                     if (section != null && !section.isEmpty()) {
                        for (int x = 0; x < 16; x++) {
                           for (int z = 0; z < 16; z++) {
                              for (int y = 0; y < 16; y++) {
                                 BlockState state = section.getBlockState(x, y, z);
                                 if (state.isOf(Blocks.DEEPSLATE) && state.contains(Properties.AXIS) && state.get(Properties.AXIS) != Axis.Y) {
                                    if (++count >= min) {
                                       found.add(cp);
                                       break;
                                    }
                                 }
                              }

                              if (count >= min) {
                                 break;
                              }
                           }

                           if (count >= min) {
                              break;
                           }
                        }

                        if (count >= min) {
                           break;
                        }
                     }
                  }
               }
            }

            this.flaggedChunks.clear();
            this.flaggedChunks.addAll(found);
         }
      }
   }

   @Subscribe
   public void onRender3D(Render3DEvent event) {
      Color fill = new Color(90, 210, 255, 45);
      Color line = new Color(110, 225, 255, 225);

      for (ChunkPos cp : this.flaggedChunks) {
         double x1 = cp.getStartX();
         double z1 = cp.getStartZ();
         event.renderer.box(x1, 63.0, z1, x1 + 16.0, 63.22, z1 + 16.0, fill, line, BoxRenderMode.Both, 0);
         if (this.tracers.isValue()) {
            event.renderer.line(x1 + 8.0, 63.1, z1 + 8.0, Renderer3D.cameraOrigin.x, Renderer3D.cameraOrigin.y, Renderer3D.cameraOrigin.z, line);
         }
      }
   }
}
