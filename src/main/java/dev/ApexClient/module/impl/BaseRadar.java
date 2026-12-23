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
import net.minecraft.block.entity.BarrelBlockEntity;
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BrewingStandBlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.entity.HopperBlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.WorldChunk;

public class BaseRadar extends Module {
   private NumberSetting minStorages;
   private NumberSetting scanRange;
   private BooleanSetting tracers;
   private BooleanSetting chatAlert;
   private final List<BaseRadar.BaseCluster> clusters = new ArrayList<>();
   private final Set<Long> alertedKeys = new HashSet<>();
   private int scanCooldown = 0;

   @Override
   public String getName() {
      return "BaseRadar";
   }

   @Override
   public String getDescription() {
      return "Detects player base chunks by grouping storages and spawners in loaded chunks.";
   }

   @Override
   public void init() {
      this.setModuleInfo(251, -1, ModuleCategory.BASEFINDING);
      this.minStorages = new NumberSetting(1, 2.0, 40.0, 5.0, 1.0) {
         @Override
         public String getLabel() {
            return "Min Storages";
         }

         @Override
         public String getDescription() {
            return "Minimum storage blocks in a cluster to mark as a base";
         }
      };
      this.scanRange = new NumberSetting(2, 2.0, 32.0, 12.0, 1.0) {
         @Override
         public String getLabel() {
            return "Scan Chunks";
         }

         @Override
         public String getDescription() {
            return "Chunk radius to scan for base clusters";
         }
      };
      this.tracers = new BooleanSetting(3, true) {
         @Override
         public String getLabel() {
            return "Tracers";
         }

         @Override
         public String getDescription() {
            return "Draw tracer lines to detected base clusters";
         }
      };
      this.chatAlert = new BooleanSetting(4, true) {
         @Override
         public String getLabel() {
            return "Chat Alert";
         }

         @Override
         public String getDescription() {
            return "Log detected base coordinates in chat";
         }
      };
      this.addSettings(new Setting[]{this.minStorages, this.scanRange, this.tracers, this.chatAlert});
   }

   @Override
   public void onEnable() {
      this.clusters.clear();
      this.alertedKeys.clear();
      this.scanCooldown = 0;
   }

   @Override
   public void onDisable() {
      this.clusters.clear();
   }

   public int getDetectedCount() {
      return this.clusters.size();
   }

   @Subscribe
   public void onWorldTick(WorldTickEvent event) {
      if (this.client.world != null && this.client.player != null) {
         if (this.scanCooldown > 0) {
            this.scanCooldown--;
         } else {
            this.scanCooldown = 20;
            List<BlockPos> points = new ArrayList<>();

            for (WorldChunk chunk : WorldUtils.loadedChunks()) {
               if (BlockPosMath.isChunkInRange(this.scanRange, chunk.getPos().x, chunk.getPos().z)) {
                  for (BlockPos pos : chunk.getBlockEntityPositions()) {
                     BlockEntity be = this.client.world.getBlockEntity(pos);
                     if (isBaseBlockEntity(be)) {
                        points.add(pos);
                     }
                  }
               }
            }

            List<BaseRadar.BaseCluster> found = new ArrayList<>();
            boolean[] visited = new boolean[points.size()];
            int threshold = this.minStorages.getInt();

            for (int i = 0; i < points.size(); i++) {
               if (!visited[i]) {
                  List<BlockPos> group = new ArrayList<>();
                  List<BlockPos> queue = new ArrayList<>();
                  queue.add(points.get(i));
                  visited[i] = true;

                  while (!queue.isEmpty()) {
                     BlockPos cur = queue.remove(queue.size() - 1);
                     group.add(cur);

                     for (int j = 0; j < points.size(); j++) {
                        if (!visited[j] && points.get(j).getSquaredDistance(cur) <= 576.0) {
                           visited[j] = true;
                           queue.add(points.get(j));
                        }
                     }
                  }

                  if (group.size() >= threshold) {
                     int minX = Integer.MAX_VALUE;
                     int minY = Integer.MAX_VALUE;
                     int minZ = Integer.MAX_VALUE;
                     int maxX = Integer.MIN_VALUE;
                     int maxY = Integer.MIN_VALUE;
                     int maxZ = Integer.MIN_VALUE;

                     for (BlockPos p : group) {
                        minX = Math.min(minX, p.getX());
                        minY = Math.min(minY, p.getY());
                        minZ = Math.min(minZ, p.getZ());
                        maxX = Math.max(maxX, p.getX() + 1);
                        maxY = Math.max(maxY, p.getY() + 1);
                        maxZ = Math.max(maxZ, p.getZ() + 1);
                     }

                     BaseRadar.BaseCluster cluster = new BaseRadar.BaseCluster(minX, minY, minZ, maxX, maxY, maxZ, group.size());
                     found.add(cluster);
                     long key = (long)(cluster.centerX() >> 5) << 32 ^ cluster.centerZ() >> 5 & 4294967295L;
                     if (this.chatAlert.isValue() && this.alertedKeys.add(key)) {
                        this.client
                           .player
                           .sendMessage(
                              Text.literal(
                                 "§b[ApexClient++] §eBase detected at §f"
                                    + cluster.centerX()
                                    + ", "
                                    + cluster.centerY()
                                    + ", "
                                    + cluster.centerZ()
                                    + " §7("
                                    + cluster.count
                                    + " storages)"
                              ),
                              false
                           );
                     }
                  }
               }
            }

            this.clusters.clear();
            this.clusters.addAll(found);
         }
      }
   }

   @Subscribe
   public void onRender3D(Render3DEvent event) {
      if (!this.clusters.isEmpty()) {
         Color fill = new Color(255, 195, 65, 36);
         Color line = new Color(255, 202, 82, 235);
         Set<Long> renderedChunks = new HashSet<>();
         boolean drawTracer = this.tracers.isValue();

         for (BaseRadar.BaseCluster c : this.clusters) {
            int cx = c.centerX() >> 4;
            int cz = c.centerZ() >> 4;
            long key = (long)cx << 32 ^ cz & 4294967295L;
            if (renderedChunks.add(key)) {
               ChunkRenderUtil.drawVipChunk(event.renderer, cx << 4, cz << 4, 63.02, fill, line, drawTracer);
            }
         }
      }
   }

   private static boolean isBaseBlockEntity(BlockEntity be) {
      return be instanceof ChestBlockEntity
         || be instanceof BarrelBlockEntity
         || be instanceof ShulkerBoxBlockEntity
         || be instanceof MobSpawnerBlockEntity
         || be instanceof EnderChestBlockEntity
         || be instanceof HopperBlockEntity
         || be instanceof BeaconBlockEntity
         || be instanceof BrewingStandBlockEntity;
   }

   private record BaseCluster(int minX, int minY, int minZ, int maxX, int maxY, int maxZ, int count) {
      int centerX() {
         return (this.minX + this.maxX) / 2;
      }

      int centerY() {
         return (this.minY + this.maxY) / 2;
      }

      int centerZ() {
         return (this.minZ + this.maxZ) / 2;
      }
   }
}
