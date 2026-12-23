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
import net.minecraft.block.Blocks;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.world.chunk.WorldChunk;

public class GlazeHoleTunnelESP extends Module {
   private NumberSetting chunkRange;
   private BooleanSetting tracers;
   private final Set<ChunkPos> tunnelChunks = new HashSet<>();
   private int cooldown = 0;

   @Override
   public String getName() {
      return "HoleTunnelESP";
   }

   @Override
   public String getDescription() {
      return "Glaze detects 1x1 drop shafts and dug base tunnels across chunks.";
   }

   @Override
   public void init() {
      this.setModuleInfo(265, -1, ModuleCategory.GLAZE);
      this.chunkRange = new NumberSetting(1, 2.0, 20.0, 10.0, 1.0) {
         @Override
         public String getLabel() {
            return "Chunk Range";
         }

         @Override
         public String getDescription() {
            return "Chunk radius to scan for tunnels & shafts";
         }
      };
      this.tracers = new BooleanSetting(2, false) {
         @Override
         public String getLabel() {
            return "Tracers";
         }

         @Override
         public String getDescription() {
            return "Draw tracers to tunnel chunks";
         }
      };
      this.addSettings(new Setting[]{this.chunkRange, this.tracers});
   }

   @Override
   public void onEnable() {
      this.tunnelChunks.clear();
      this.cooldown = 0;
   }

   @Subscribe
   public void onWorldTick(WorldTickEvent event) {
      if (this.client.world != null && this.client.player != null) {
         if (this.cooldown > 0) {
            this.cooldown--;
         } else {
            this.cooldown = 30;
            Set<ChunkPos> found = new HashSet<>();
            Mutable mut = new Mutable();

            for (WorldChunk chunk : WorldUtils.loadedChunks()) {
               ChunkPos cp = chunk.getPos();
               if (BlockPosMath.isChunkInRange(this.chunkRange, cp.x, cp.z)) {
                  boolean hasShaft = false;

                  for (int x = 1; x < 15 && !hasShaft; x += 3) {
                     for (int z = 1; z < 15 && !hasShaft; z += 3) {
                        int airRun = 0;

                        for (int y = 55; y >= -40; y--) {
                           mut.set(cp.getStartX() + x, y, cp.getStartZ() + z);
                           if (chunk.getBlockState(mut).isOf(Blocks.AIR)) {
                              if (++airRun >= 14) {
                                 hasShaft = true;
                                 break;
                              }
                           } else {
                              airRun = 0;
                           }
                        }
                     }
                  }

                  if (hasShaft) {
                     found.add(cp);
                  }
               }
            }

            this.tunnelChunks.clear();
            this.tunnelChunks.addAll(found);
         }
      }
   }

   @Subscribe
   public void onRender3D(Render3DEvent event) {
      Color fill = new Color(65, 225, 255, 42);
      Color line = new Color(90, 240, 255, 230);

      for (ChunkPos cp : this.tunnelChunks) {
         double x1 = cp.getStartX();
         double z1 = cp.getStartZ();
         event.renderer.box(x1, 63.0, z1, x1 + 16.0, 63.24, z1 + 16.0, fill, line, BoxRenderMode.Both, 0);
         if (this.tracers.isValue()) {
            event.renderer.line(x1 + 8.0, 63.15, z1 + 8.0, Renderer3D.cameraOrigin.x, Renderer3D.cameraOrigin.y, Renderer3D.cameraOrigin.z, line);
         }
      }
   }
}
