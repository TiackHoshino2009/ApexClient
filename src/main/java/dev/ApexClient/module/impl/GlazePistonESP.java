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
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;

public class GlazePistonESP extends Module {
   private NumberSetting minPistons;
   private NumberSetting chunkRange;
   private BooleanSetting tracers;
   private final Set<ChunkPos> pistonChunks = new HashSet<>();
   private int cooldown = 0;

   @Override
   public String getName() {
      return "PistonESP";
   }

   @Override
   public String getDescription() {
      return "Glaze highlights chunks with piston/redstone farms and stash contraptions.";
   }

   @Override
   public void init() {
      this.setModuleInfo(266, -1, ModuleCategory.GLAZE);
      this.minPistons = new NumberSetting(1, 1.0, 20.0, 2.0, 1.0) {
         @Override
         public String getLabel() {
            return "Min Pistons";
         }

         @Override
         public String getDescription() {
            return "Minimum pistons per chunk";
         }
      };
      this.chunkRange = new NumberSetting(2, 2.0, 20.0, 10.0, 1.0) {
         @Override
         public String getLabel() {
            return "Chunk Range";
         }

         @Override
         public String getDescription() {
            return "Chunk radius to scan";
         }
      };
      this.tracers = new BooleanSetting(3, false) {
         @Override
         public String getLabel() {
            return "Tracers";
         }

         @Override
         public String getDescription() {
            return "Draw tracers to piston chunks";
         }
      };
      this.addSettings(new Setting[]{this.minPistons, this.chunkRange, this.tracers});
   }

   @Override
   public void onEnable() {
      this.pistonChunks.clear();
      this.cooldown = 0;
   }

   @Subscribe
   public void onWorldTick(WorldTickEvent event) {
      if (this.client.world != null && this.client.player != null) {
         if (this.cooldown > 0) {
            this.cooldown--;
         } else {
            this.cooldown = 25;
            int min = this.minPistons.getInt();
            Set<ChunkPos> found = new HashSet<>();

            for (WorldChunk chunk : WorldUtils.loadedChunks()) {
               ChunkPos cp = chunk.getPos();
               if (BlockPosMath.isChunkInRange(this.chunkRange, cp.x, cp.z)) {
                  int count = 0;

                  for (ChunkSection sec : chunk.getSectionArray()) {
                     if (sec != null && !sec.isEmpty()) {
                        for (int x = 0; x < 16; x++) {
                           for (int z = 0; z < 16; z++) {
                              for (int y = 0; y < 16; y++) {
                                 Block b = sec.getBlockState(x, y, z).getBlock();
                                 if (b == Blocks.PISTON || b == Blocks.STICKY_PISTON || b == Blocks.PISTON_HEAD) {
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

            this.pistonChunks.clear();
            this.pistonChunks.addAll(found);
         }
      }
   }

   @Subscribe
   public void onRender3D(Render3DEvent event) {
      Color fill = new Color(110, 255, 110, 44);
      Color line = new Color(130, 255, 130, 230);

      for (ChunkPos cp : this.pistonChunks) {
         double x1 = cp.getStartX();
         double z1 = cp.getStartZ();
         event.renderer.box(x1, 63.0, z1, x1 + 16.0, 63.24, z1 + 16.0, fill, line, BoxRenderMode.Both, 0);
         if (this.tracers.isValue()) {
            event.renderer.line(x1 + 8.0, 63.15, z1 + 8.0, Renderer3D.cameraOrigin.x, Renderer3D.cameraOrigin.y, Renderer3D.cameraOrigin.z, line);
         }
      }
   }
}
