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
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.util.math.Direction.Axis;
import net.minecraft.world.LightType;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;

public class SusChunkLeakestan extends Module {
   private NumberSetting chunkRange;
   private NumberSetting sensitivity;
   private NumberSetting fillAlpha;
   private BooleanSetting tracers;
   private BooleanSetting chatAlert;
   private BooleanSetting amethyst;
   private BooleanSetting kelp;
   private BooleanSetting caveVines;
   private BooleanSetting bamboo;
   private BooleanSetting beeNest;
   private BooleanSetting lightCheck;
   private BooleanSetting rotatedDeepslate;
   private BooleanSetting raidEntities;
   private volatile Set<ChunkPos> confirmed = Set.of();
   private volatile Set<ChunkPos> suspicious = Set.of();
   private final Set<Long> alerted = new HashSet<>();
   private final AtomicBoolean scanning = new AtomicBoolean(false);
   private int cooldown = 0;

   @Override
   public String getName() {
      return "SusChunk Leakestan";
   }

   @Override
   public String getDescription() {
      return "Configurable Leakestan V7 async multi-layer chunk scanner.";
   }

   @Override
   public void init() {
      this.setModuleInfo(267, -1, ModuleCategory.BASEFINDING);
      this.chunkRange = labelNum(1, 2.0, 20.0, 10.0, 1.0, "Chunk Range", "Chunk scan radius");
      this.sensitivity = labelNum(2, 1.0, 15.0, 4.0, 1.0, "Sensitivity", "Signals needed to confirm chunk");
      this.fillAlpha = labelNum(3, 10.0, 180.0, 45.0, 2.0, "Fill Alpha", "Chunk fill opacity");
      this.tracers = labelBool(4, false, "Tracers", "Draw tracers to confirmed Leakestan chunks");
      this.chatAlert = labelBool(5, true, "Chat Alert", "Alert in chat when a chunk is confirmed");
      this.amethyst = labelBool(6, true, "Amethyst", "Detect amethyst clusters & buds");
      this.kelp = labelBool(7, true, "Kelp", "Detect unnatural kelp");
      this.caveVines = labelBool(8, true, "Cave Vines", "Detect unnatural cave vines");
      this.bamboo = labelBool(9, true, "Bamboo", "Detect unnatural bamboo");
      this.beeNest = labelBool(10, true, "Bee Nest", "Detect bee nests");
      this.lightCheck = labelBool(11, true, "Light Anomalies", "Detect unnatural underground light sources");
      this.rotatedDeepslate = labelBool(12, true, "Rotated Deepslate", "Detect player-rotated deepslate");
      this.raidEntities = labelBool(13, true, "Spawners / Shulkers", "Include spawners & shulkers");
      this.addSettings(
         new Setting[]{
            this.chunkRange,
            this.sensitivity,
            this.fillAlpha,
            this.tracers,
            this.chatAlert,
            this.amethyst,
            this.kelp,
            this.caveVines,
            this.bamboo,
            this.beeNest,
            this.lightCheck,
            this.rotatedDeepslate,
            this.raidEntities
         }
      );
   }

   private static NumberSetting labelNum(int id, double min, double max, double def, double step, String lbl, String desc) {
      return new NumberSetting(id, min, max, def, step) {
         @Override
         public String getLabel() {
            return lbl;
         }

         @Override
         public String getDescription() {
            return desc;
         }
      };
   }

   private static BooleanSetting labelBool(int id, boolean def, String lbl, String desc) {
      return new BooleanSetting(id, def) {
         @Override
         public String getLabel() {
            return lbl;
         }

         @Override
         public String getDescription() {
            return desc;
         }
      };
   }

   @Override
   public void onEnable() {
      this.confirmed = Set.of();
      this.suspicious = Set.of();
      this.alerted.clear();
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

            int thresh = this.sensitivity.getInt();
            boolean useAmethyst = this.amethyst.isValue();
            boolean useKelp = this.kelp.isValue();
            boolean useVines = this.caveVines.isValue();
            boolean useBamboo = this.bamboo.isValue();
            boolean useBee = this.beeNest.isValue();
            boolean useLight = this.lightCheck.isValue();
            boolean useDeepslate = this.rotatedDeepslate.isValue();
            boolean useRaid = this.raidEntities.isValue();
            boolean alert = this.chatAlert.isValue();
            ChunkScanPool.submit(
               () -> {
                  try {
                     Set<ChunkPos> conf = new HashSet<>();
                     Set<ChunkPos> sus = new HashSet<>();
                     Mutable mut = new Mutable();

                     for (WorldChunk chunk : snapshot) {
                        ChunkPos cp = chunk.getPos();
                        int signals = 0;
                        if (useRaid && this.client.world != null) {
                           for (BlockPos pos : chunk.getBlockEntityPositions()) {
                              BlockEntity be = this.client.world.getBlockEntity(pos);
                              if (be instanceof MobSpawnerBlockEntity || be instanceof ShulkerBoxBlockEntity) {
                                 signals += 3;
                              }
                           }
                        }

                        for (ChunkSection sec : chunk.getSectionArray()) {
                           if (sec != null && !sec.isEmpty()) {
                              for (int x = 0; x < 16; x += 2) {
                                 for (int z = 0; z < 16; z += 2) {
                                    for (int y = 0; y < 16; y += 2) {
                                       BlockState state = sec.getBlockState(x, y, z);
                                       Block b = state.getBlock();
                                       if (useDeepslate && b == Blocks.DEEPSLATE && state.contains(Properties.AXIS) && state.get(Properties.AXIS) != Axis.Y) {
                                          signals++;
                                       } else if (useKelp && b == Blocks.KELP) {
                                          signals++;
                                       } else if (!useVines || b != Blocks.CAVE_VINES && b != Blocks.CAVE_VINES_PLANT) {
                                          if (!useAmethyst || b != Blocks.AMETHYST_CLUSTER && b != Blocks.LARGE_AMETHYST_BUD) {
                                             if (useBamboo && b == Blocks.BAMBOO) {
                                                signals++;
                                             } else if (useBee && b == Blocks.BEE_NEST) {
                                                signals++;
                                             }
                                          } else {
                                             signals++;
                                          }
                                       } else {
                                          signals++;
                                       }

                                       if (signals >= thresh + 4) {
                                          break;
                                       }
                                    }

                                    if (signals >= thresh + 4) {
                                       break;
                                    }
                                 }

                                 if (signals >= thresh + 4) {
                                    break;
                                 }
                              }

                              if (signals >= thresh + 4) {
                                 break;
                              }
                           }
                        }

                        if (useLight && this.client.world != null) {
                           for (int x = 2; x < 16; x += 4) {
                              for (int z = 2; z < 16; z += 4) {
                                 mut.set(cp.getStartX() + x, 20, cp.getStartZ() + z);
                                 if (this.client.world.getLightLevel(LightType.BLOCK, mut) > 5) {
                                    signals += 2;
                                 }
                              }
                           }
                        }

                        if (signals >= thresh) {
                           conf.add(cp);
                           if (alert && this.client.player != null && this.alerted.add(cp.toLong())) {
                              this.client
                                 .execute(
                                    () -> {
                                       if (this.client.player != null) {
                                          this.client
                                             .player
                                             .sendMessage(Text.literal("§5[ApexClient] §dLeakestan confirmed chunk §f[" + cp.x + ", " + cp.z + "]"), false);
                                       }
                                    }
                                 );
                           }
                        } else if (signals >= Math.max(1, thresh / 2)) {
                           sus.add(cp);
                        }
                     }

                     this.confirmed = Set.copyOf(conf);
                     this.suspicious = Set.copyOf(sus);
                  } finally {
                     this.scanning.set(false);
                  }
               }
            );
         }
      }
   }

   @Subscribe
   public void onRender3D(Render3DEvent event) {
      int alpha = this.fillAlpha.getInt();
      Color confFill = new Color(165, 85, 255, alpha);
      Color confLine = new Color(195, 130, 255, 235);
      Color susFill = new Color(65, 215, 255, Math.max(12, alpha / 2));
      Color susLine = new Color(95, 235, 255, 180);
      boolean drawTracers = this.tracers.isValue();

      for (ChunkPos cp : this.confirmed) {
         ChunkRenderUtil.drawVipChunk(event.renderer, cp, confFill, confLine, drawTracers);
      }

      for (ChunkPos cp : this.suspicious) {
         ChunkRenderUtil.drawVipChunk(event.renderer, cp, susFill, susLine, false);
      }
   }
}
