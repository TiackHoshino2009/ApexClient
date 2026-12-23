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
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;

public class BedrockVoidESP extends Module {
   private NumberSetting chunkRange;
   private BooleanSetting tracers;
   private final Set<ChunkPos> flaggedChunks = new HashSet<>();
   private int scanCooldown = 0;

   @Override
   public String getName() {
      return "BedrockVoidESP";
   }

   @Override
   public String getDescription() {
      return "Highlights chunks with unnatural air holes dug near bedrock.";
   }

   @Override
   public void init() {
      this.setModuleInfo(255, -1, ModuleCategory.BASEFINDING);
      this.chunkRange = new NumberSetting(1, 2.0, 20.0, 10.0, 1.0) {
         @Override
         public String getLabel() {
            return "Chunk Range";
         }

         @Override
         public String getDescription() {
            return "Radius of chunks to scan for bedrock holes";
         }
      };
      this.tracers = new BooleanSetting(2, false) {
         @Override
         public String getLabel() {
            return "Tracers";
         }

         @Override
         public String getDescription() {
            return "Draw tracer lines to flagged bedrock chunks";
         }
      };
      this.addSettings(new Setting[]{this.chunkRange, this.tracers});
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
            this.scanCooldown = 30;
            boolean nether = this.client.world.getRegistryKey() == World.NETHER;
            int minY = nether ? 1 : -63;
            int maxY = nether ? 4 : -60;
            Set<ChunkPos> found = new HashSet<>();
            Mutable mut = new Mutable();

            for (WorldChunk chunk : WorldUtils.loadedChunks()) {
               ChunkPos cp = chunk.getPos();
               if (BlockPosMath.isChunkInRange(this.chunkRange, cp.x, cp.z)) {
                  int airCount = 0;

                  for (int y = minY; y <= maxY; y++) {
                     for (int x = 0; x < 16; x += 2) {
                        for (int z = 0; z < 16; z += 2) {
                           mut.set(cp.getStartX() + x, y, cp.getStartZ() + z);
                           if (chunk.getBlockState(mut).isOf(Blocks.AIR)) {
                              if (++airCount >= 4) {
                                 found.add(cp);
                                 break;
                              }
                           }
                        }

                        if (airCount >= 4) {
                           break;
                        }
                     }

                     if (airCount >= 4) {
                        break;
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
      Color fill = new Color(180, 60, 255, 45);
      Color line = new Color(200, 90, 255, 225);

      for (ChunkPos cp : this.flaggedChunks) {
         double x1 = cp.getStartX();
         double z1 = cp.getStartZ();
         event.renderer.box(x1, 63.0, z1, x1 + 16.0, 63.2, z1 + 16.0, fill, line, BoxRenderMode.Both, 0);
         if (this.tracers.isValue()) {
            event.renderer.line(x1 + 8.0, 63.1, z1 + 8.0, Renderer3D.cameraOrigin.x, Renderer3D.cameraOrigin.y, Renderer3D.cameraOrigin.z, line);
         }
      }
   }
}
