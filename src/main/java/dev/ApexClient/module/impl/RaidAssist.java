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
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BarrelBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.WorldChunk;

public class RaidAssist extends Module {
   private BooleanSetting highlightSpawners;
   private BooleanSetting highlightShulkers;
   private BooleanSetting highlightVaultWalls;
   private BooleanSetting tracers;
   private BooleanSetting spawnerAlert;
   private NumberSetting range;
   private final List<BlockPos> vaultBlocks = new ArrayList<>();
   private final Set<BlockPos> alertedSpawners = new HashSet<>();
   private int scanCooldown = 0;

   @Override
   public String getName() {
      return "RaidAssist";
   }

   @Override
   public String getDescription() {
      return "Base raiding chunk ESP: highlights chunks with spawners, shulkers, and vault walls.";
   }

   @Override
   public void init() {
      this.setModuleInfo(252, -1, ModuleCategory.BASEFINDING);
      this.highlightSpawners = new BooleanSetting(1, true) {
         @Override
         public String getLabel() {
            return "Spawner Beacon";
         }

         @Override
         public String getDescription() {
            return "Highlight mob spawners through walls";
         }
      };
      this.highlightShulkers = new BooleanSetting(2, true) {
         @Override
         public String getLabel() {
            return "Shulker Beacon";
         }

         @Override
         public String getDescription() {
            return "Highlight shulker boxes and chests during raids";
         }
      };
      this.highlightVaultWalls = new BooleanSetting(3, true) {
         @Override
         public String getLabel() {
            return "Vault Wall ESP";
         }

         @Override
         public String getDescription() {
            return "Highlight nearby obsidian and respawn anchors";
         }
      };
      this.tracers = new BooleanSetting(4, true) {
         @Override
         public String getLabel() {
            return "Priority Tracers";
         }

         @Override
         public String getDescription() {
            return "Draw tracer lines to spawners and shulker boxes";
         }
      };
      this.spawnerAlert = new BooleanSetting(5, true) {
         @Override
         public String getLabel() {
            return "Spawner Alert";
         }

         @Override
         public String getDescription() {
            return "Send chat alert when a spawner is detected";
         }
      };
      this.range = new NumberSetting(6, 2.0, 24.0, 8.0, 1.0) {
         @Override
         public String getLabel() {
            return "Chunk Range";
         }

         @Override
         public String getDescription() {
            return "Chunk radius for raid target scanning";
         }
      };
      this.addSettings(new Setting[]{this.highlightSpawners, this.highlightShulkers, this.highlightVaultWalls, this.tracers, this.spawnerAlert, this.range});
   }

   @Override
   public void onEnable() {
      this.vaultBlocks.clear();
      this.alertedSpawners.clear();
      this.scanCooldown = 0;
   }

   @Override
   public void onDisable() {
      this.vaultBlocks.clear();
   }

   @Subscribe
   public void onWorldTick(WorldTickEvent event) {
      if (this.client.world != null && this.client.player != null) {
         if (this.scanCooldown > 0) {
            this.scanCooldown--;
         } else {
            this.scanCooldown = 15;
            if (!this.highlightVaultWalls.isValue()) {
               this.vaultBlocks.clear();
            } else {
               List<BlockPos> found = new ArrayList<>();
               BlockPos origin = this.client.player.getBlockPos();
               int r = 10;

               for (int dx = -r; dx <= r; dx++) {
                  for (int dy = -6; dy <= 6; dy++) {
                     for (int dz = -r; dz <= r; dz++) {
                        BlockPos pos = origin.add(dx, dy, dz);
                        Block block = this.client.world.getBlockState(pos).getBlock();
                        if (block == Blocks.OBSIDIAN || block == Blocks.CRYING_OBSIDIAN || block == Blocks.RESPAWN_ANCHOR) {
                           found.add(pos);
                        }
                     }
                  }
               }

               this.vaultBlocks.clear();
               this.vaultBlocks.addAll(found);
            }
         }
      }
   }

   @Subscribe
   public void onRender3D(Render3DEvent event) {
      if (this.client.world != null) {
         Color spawnerFill = new Color(255, 65, 195, 55);
         Color spawnerLine = new Color(255, 95, 215, 240);
         Color shulkerFill = new Color(165, 95, 255, 55);
         Color shulkerLine = new Color(185, 125, 255, 235);
         Color chestFill = new Color(255, 175, 55, 40);
         Color chestLine = new Color(255, 190, 75, 200);
         Color vaultFill = new Color(255, 80, 80, 35);
         Color vaultLine = new Color(255, 95, 95, 170);
         Set<Long> spawnerChunks = new HashSet<>();
         Set<Long> shulkerChunks = new HashSet<>();
         Set<Long> chestChunks = new HashSet<>();

         for (WorldChunk chunk : WorldUtils.loadedChunks()) {
            if (BlockPosMath.isChunkInRange(this.range, chunk.getPos().x, chunk.getPos().z)) {
               long cKey = chunk.getPos().toLong();

               for (BlockPos pos : chunk.getBlockEntityPositions()) {
                  BlockEntity be = this.client.world.getBlockEntity(pos);
                  if (be instanceof MobSpawnerBlockEntity && this.highlightSpawners.isValue()) {
                     spawnerChunks.add(cKey);
                     if (this.spawnerAlert.isValue() && this.client.player != null && this.alertedSpawners.add(pos.toImmutable())) {
                        this.client
                           .player
                           .sendMessage(Text.literal("§d[Apex++] §fSpawner chunk at §d" + pos.getX() + ", " + pos.getY() + ", " + pos.getZ()), false);
                     }
                  } else if (be instanceof ShulkerBoxBlockEntity && this.highlightShulkers.isValue()) {
                     shulkerChunks.add(cKey);
                  } else if ((be instanceof ChestBlockEntity || be instanceof BarrelBlockEntity || be instanceof EnderChestBlockEntity)
                     && this.highlightShulkers.isValue()) {
                     chestChunks.add(cKey);
                  }
               }
            }
         }

         boolean drawTracers = this.tracers.isValue();

         for (long key : spawnerChunks) {
            int cx = (int)key;
            int cz = (int)(key >> 32);
            ChunkRenderUtil.drawVipChunk(event.renderer, cx << 4, cz << 4, 63.02, spawnerFill, spawnerLine, drawTracers);
         }

         for (long key : shulkerChunks) {
            if (!spawnerChunks.contains(key)) {
               int cx = (int)key;
               int cz = (int)(key >> 32);
               ChunkRenderUtil.drawVipChunk(event.renderer, cx << 4, cz << 4, 63.02, shulkerFill, shulkerLine, drawTracers);
            }
         }

         for (long key : chestChunks) {
            if (!spawnerChunks.contains(key) && !shulkerChunks.contains(key)) {
               int cx = (int)key;
               int cz = (int)(key >> 32);
               ChunkRenderUtil.drawVipChunk(event.renderer, cx << 4, cz << 4, 63.02, chestFill, chestLine, false);
            }
         }

         if (this.highlightVaultWalls.isValue()) {
            Set<Long> vaultChunks = new HashSet<>();

            for (BlockPos pos : this.vaultBlocks) {
               int cx = pos.getX() >> 4;
               int cz = pos.getZ() >> 4;
               vaultChunks.add((long)cz << 32 ^ cx & 4294967295L);
            }

            for (long key : vaultChunks) {
               int cx = (int)key;
               int cz = (int)(key >> 32);
               ChunkRenderUtil.drawVipChunk(event.renderer, cx << 4, cz << 4, 63.02, vaultFill, vaultLine, false);
            }
         }
      }
   }
}
