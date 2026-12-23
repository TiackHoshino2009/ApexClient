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
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.WorldChunk;

public class SpawnerSniper extends Module {
   private NumberSetting chunkRange;
   private BooleanSetting tracers;
   private BooleanSetting chatAlert;
   private final Map<ChunkPos, Integer> spawnerChunks = new HashMap<>();
   private final Set<ChunkPos> alerted = new HashSet<>();
   private int scanCooldown = 0;

   @Override
   public String getName() {
      return "SpawnerSniper";
   }

   @Override
   public String getDescription() {
      return "Snipes spawner chunks with exact spawner count, tracers, and instant alerts.";
   }

   @Override
   public void init() {
      this.setModuleInfo(257, -1, ModuleCategory.BASEFINDING);
      this.chunkRange = new NumberSetting(1, 2.0, 24.0, 12.0, 1.0) {
         @Override
         public String getLabel() {
            return "Chunk Range";
         }

         @Override
         public String getDescription() {
            return "Chunk radius to snipe spawners";
         }
      };
      this.tracers = new BooleanSetting(2, true) {
         @Override
         public String getLabel() {
            return "Tracers";
         }

         @Override
         public String getDescription() {
            return "Draw tracer lines to spawner chunks";
         }
      };
      this.chatAlert = new BooleanSetting(3, true) {
         @Override
         public String getLabel() {
            return "Chat Alert";
         }

         @Override
         public String getDescription() {
            return "Send spawner chunk coordinates and count in chat";
         }
      };
      this.addSettings(new Setting[]{this.chunkRange, this.tracers, this.chatAlert});
   }

   @Override
   public void onEnable() {
      this.spawnerChunks.clear();
      this.alerted.clear();
      this.scanCooldown = 0;
   }

   @Override
   public void onDisable() {
      this.spawnerChunks.clear();
   }

   @Subscribe
   public void onWorldTick(WorldTickEvent event) {
      if (this.client.world != null && this.client.player != null) {
         if (this.scanCooldown > 0) {
            this.scanCooldown--;
         } else {
            this.scanCooldown = 20;
            Map<ChunkPos, Integer> found = new HashMap<>();

            for (WorldChunk chunk : WorldUtils.loadedChunks()) {
               ChunkPos cp = chunk.getPos();
               if (BlockPosMath.isChunkInRange(this.chunkRange, cp.x, cp.z)) {
                  int count = 0;

                  for (BlockPos pos : chunk.getBlockEntityPositions()) {
                     BlockEntity be = this.client.world.getBlockEntity(pos);
                     if (be instanceof MobSpawnerBlockEntity) {
                        count++;
                     }
                  }

                  if (count > 0) {
                     found.put(cp, count);
                     if (this.chatAlert.isValue() && this.alerted.add(cp)) {
                        this.client
                           .player
                           .sendMessage(
                              Text.literal(
                                 "§d[Apex++] §fSpawnerSniper: §d"
                                    + count
                                    + "x Spawner §7at chunk ["
                                    + cp.x
                                    + ", "
                                    + cp.z
                                    + "] §f(X:"
                                    + (cp.getStartX() + 8)
                                    + " Z:"
                                    + (cp.getStartZ() + 8)
                                    + ")"
                              ),
                              false
                           );
                     }
                  }
               }
            }

            this.spawnerChunks.clear();
            this.spawnerChunks.putAll(found);
         }
      }
   }

   @Subscribe
   public void onRender3D(Render3DEvent event) {
      Color fill = new Color(255, 70, 210, 55);
      Color line = new Color(255, 100, 230, 240);

      for (ChunkPos cp : this.spawnerChunks.keySet()) {
         double x1 = cp.getStartX();
         double z1 = cp.getStartZ();
         event.renderer.box(x1, 63.0, z1, x1 + 16.0, 63.3, z1 + 16.0, fill, line, BoxRenderMode.Both, 0);
         if (this.tracers.isValue()) {
            event.renderer.line(x1 + 8.0, 63.15, z1 + 8.0, Renderer3D.cameraOrigin.x, Renderer3D.cameraOrigin.y, Renderer3D.cameraOrigin.z, line);
         }
      }
   }
}
