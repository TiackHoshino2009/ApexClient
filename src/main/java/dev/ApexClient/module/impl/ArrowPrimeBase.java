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
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.WorldChunk;

public class ArrowPrimeBase extends Module {
   private NumberSetting maxY;
   private NumberSetting chunkRange;
   private BooleanSetting tracers;
   private final Set<ChunkPos> primeChunks = new HashSet<>();
   private int cooldown = 0;

   @Override
   public String getName() {
      return "PrimeBase";
   }

   @Override
   public String getDescription() {
      return "Arrow+ deep underground base detector below Y threshold.";
   }

   @Override
   public void init() {
      this.setModuleInfo(261, -1, ModuleCategory.ARROW);
      this.maxY = new NumberSetting(1, -64.0, 64.0, 20.0, 4.0) {
         @Override
         public String getLabel() {
            return "Max Y";
         }

         @Override
         public String getDescription() {
            return "Maximum Y level for underground prime bases";
         }
      };
      this.chunkRange = new NumberSetting(2, 2.0, 24.0, 12.0, 1.0) {
         @Override
         public String getLabel() {
            return "Chunk Range";
         }

         @Override
         public String getDescription() {
            return "Chunk scan radius";
         }
      };
      this.tracers = new BooleanSetting(3, true) {
         @Override
         public String getLabel() {
            return "Tracers";
         }

         @Override
         public String getDescription() {
            return "Draw tracers to prime underground base chunks";
         }
      };
      this.addSettings(new Setting[]{this.maxY, this.chunkRange, this.tracers});
   }

   @Override
   public void onEnable() {
      this.primeChunks.clear();
      this.cooldown = 0;
   }

   @Subscribe
   public void onWorldTick(WorldTickEvent event) {
      if (this.client.world != null && this.client.player != null) {
         if (this.cooldown > 0) {
            this.cooldown--;
         } else {
            this.cooldown = 25;
            int maxYVal = this.maxY.getInt();
            Set<ChunkPos> found = new HashSet<>();

            for (WorldChunk chunk : WorldUtils.loadedChunks()) {
               ChunkPos cp = chunk.getPos();
               if (BlockPosMath.isChunkInRange(this.chunkRange, cp.x, cp.z)) {
                  int score = 0;

                  for (BlockPos pos : chunk.getBlockEntityPositions()) {
                     if (pos.getY() <= maxYVal) {
                        BlockEntity be = this.client.world.getBlockEntity(pos);
                        if (be instanceof MobSpawnerBlockEntity || be instanceof ShulkerBoxBlockEntity) {
                           score += 2;
                        } else if (be instanceof ChestBlockEntity) {
                           score++;
                        }
                     }
                  }

                  if (score >= 3) {
                     found.add(cp);
                  }
               }
            }

            this.primeChunks.clear();
            this.primeChunks.addAll(found);
         }
      }
   }

   @Subscribe
   public void onRender3D(Render3DEvent event) {
      Color fill = new Color(255, 110, 60, 50);
      Color line = new Color(255, 130, 80, 235);

      for (ChunkPos cp : this.primeChunks) {
         double x1 = cp.getStartX();
         double z1 = cp.getStartZ();
         event.renderer.box(x1, 63.0, z1, x1 + 16.0, 63.25, z1 + 16.0, fill, line, BoxRenderMode.Both, 0);
         if (this.tracers.isValue()) {
            event.renderer.line(x1 + 8.0, 63.15, z1 + 8.0, Renderer3D.cameraOrigin.x, Renderer3D.cameraOrigin.y, Renderer3D.cameraOrigin.z, line);
         }
      }
   }
}
