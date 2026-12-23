package dev.ApexClient.module.impl;

import dev.ApexClient.event.HudRenderEvent;
import dev.ApexClient.event.Render3DEvent;
import dev.ApexClient.event.Subscribe;
import dev.ApexClient.event.WorldTickEvent;
import dev.ApexClient.gui.GlassRenderer;
import dev.ApexClient.gui.Theme;
import dev.ApexClient.module.Module;
import dev.ApexClient.module.ModuleCategory;
import dev.ApexClient.render.ChunkRenderUtil;
import dev.ApexClient.render.color.Color;
import dev.ApexClient.render.text.TextRenderer;
import dev.ApexClient.setting.BooleanSetting;
import dev.ApexClient.setting.NumberSetting;
import dev.ApexClient.setting.Setting;
import dev.ApexClient.util.WorldUtils;
import dev.ApexClient.util.world.BlockPosMath;
import dev.ApexClient.util.world.ChunkScanPool;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BarrelBlockEntity;
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BrewingStandBlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.block.entity.DropperBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.entity.HopperBlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Direction.Axis;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;

public class SusChunkV3 extends Module {
   private static SusChunkV3 INSTANCE;
   private NumberSetting minPercent;
   private NumberSetting scanRange;
   private NumberSetting fillAlpha;
   private BooleanSetting showHud;
   private BooleanSetting aimTooltip;
   private BooleanSetting tracers;
   private BooleanSetting chatAlert;
   private BooleanSetting amethyst;
   private BooleanSetting kelp;
   private BooleanSetting caveVines;
   private BooleanSetting beeNest;
   private BooleanSetting rotatedDeepslate;
   private BooleanSetting spawners;
   private BooleanSetting shulkers;
   private BooleanSetting storages;
   private BooleanSetting vaultBlocks;
   private volatile List<SusChunkV3.SusChunkResult> results = List.of();
   private volatile Map<ChunkPos, SusChunkV3.SusChunkResult> resultMap = Map.of();
   private final Set<Long> alertedChunks = new HashSet<>();
   private final AtomicBoolean scanning = new AtomicBoolean(false);
   private int scanCooldown = 0;

   public static SusChunkV3 getInstance() {
      return INSTANCE;
   }

   @Override
   public String getName() {
      return "SusChunk V3";
   }

   @Override
   public String getDescription() {
      return "Async 0-100% base suspicion chunk scanner with crosshair % & VIP HUD.";
   }

   @Override
   public void init() {
      INSTANCE = this;
      this.setModuleInfo(254, -1, ModuleCategory.BASEFINDING);
      this.minPercent = labelNum(1, 10.0, 95.0, 25.0, 5.0, "Min Base %", "Minimum suspicion % to highlight a chunk");
      this.scanRange = labelNum(2, 2.0, 24.0, 12.0, 1.0, "Scan Chunks", "Chunk radius to analyze");
      this.fillAlpha = labelNum(3, 10.0, 180.0, 38.0, 2.0, "Fill Alpha", "Chunk highlight fill opacity");
      this.showHud = labelBool(4, true, "Show % HUD", "Display top suspicious chunks % list on HUD");
      this.aimTooltip = labelBool(5, true, "Aim Chunk %", "Show % when aiming/pointing at a chunk");
      this.tracers = labelBool(6, true, "Tracers", "Draw tracer lines to high-probability base chunks");
      this.chatAlert = labelBool(7, true, "Chat Alert", "Alert in chat when a chunk scores >= 60%");
      this.amethyst = labelBool(8, true, "Amethyst", "Detect amethyst clusters/buds");
      this.kelp = labelBool(9, true, "Kelp", "Detect unnatural kelp growth");
      this.caveVines = labelBool(10, true, "Cave Vines", "Detect unnatural cave vines");
      this.beeNest = labelBool(11, true, "Bee Nest", "Detect honey-filled bee nests");
      this.rotatedDeepslate = labelBool(12, true, "Rotated Deepslate", "Detect player-rotated deepslate");
      this.spawners = labelBool(13, true, "Spawners", "Include mob spawners in % score");
      this.shulkers = labelBool(14, true, "Shulkers", "Include shulker boxes in % score");
      this.storages = labelBool(15, true, "Storages", "Include chests, barrels, hoppers in % score");
      this.vaultBlocks = labelBool(16, true, "Obsidian / Vault", "Include obsidian & respawn anchors in % score");
      this.addSettings(
         new Setting[]{
            this.minPercent,
            this.scanRange,
            this.fillAlpha,
            this.showHud,
            this.aimTooltip,
            this.tracers,
            this.chatAlert,
            this.amethyst,
            this.kelp,
            this.caveVines,
            this.beeNest,
            this.rotatedDeepslate,
            this.spawners,
            this.shulkers,
            this.storages,
            this.vaultBlocks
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
      this.results = List.of();
      this.resultMap = Map.of();
      this.alertedChunks.clear();
      this.scanCooldown = 0;
   }

   @Override
   public void onDisable() {
      this.results = List.of();
      this.resultMap = Map.of();
   }

   public int getChunkPercent(ChunkPos cp) {
      SusChunkV3.SusChunkResult r = this.resultMap.get(cp);
      return r != null ? r.percent() : 0;
   }

   @Subscribe
   public void onWorldTick(WorldTickEvent event) {
      if (this.client.world != null && this.client.player != null) {
         if (this.scanCooldown > 0) {
            this.scanCooldown--;
         } else if (this.scanning.compareAndSet(false, true)) {
            this.scanCooldown = 25;
            List<WorldChunk> snapshot = new ArrayList<>();

            for (WorldChunk chunk : WorldUtils.loadedChunks()) {
               if (BlockPosMath.isChunkInRange(this.scanRange, chunk.getPos().x, chunk.getPos().z)) {
                  snapshot.add(chunk);
               }
            }

            int threshold = this.minPercent.getInt();
            BlockPos playerPos = this.client.player.getBlockPos();
            boolean useAmethyst = this.amethyst.isValue();
            boolean useKelp = this.kelp.isValue();
            boolean useVines = this.caveVines.isValue();
            boolean useBee = this.beeNest.isValue();
            boolean useDeepslate = this.rotatedDeepslate.isValue();
            boolean useSpawners = this.spawners.isValue();
            boolean useShulkers = this.shulkers.isValue();
            boolean useStorages = this.storages.isValue();
            boolean useVault = this.vaultBlocks.isValue();
            boolean alert = this.chatAlert.isValue();
            ChunkScanPool.submit(
               () -> {
                  try {
                     List<SusChunkV3.SusChunkResult> found = new ArrayList<>();
                     Map<ChunkPos, SusChunkV3.SusChunkResult> map = new HashMap<>();

                     for (WorldChunk chunk : snapshot) {
                        if (this.client.world == null) {
                           break;
                        }

                        ChunkPos cp = chunk.getPos();
                        int score = 0;
                        int storageCount = 0;
                        int spawnerCount = 0;
                        int shulkerCount = 0;
                        Iterator anomalies = chunk.getBlockEntityPositions().iterator();

                        while (true) {
                           if (!anomalies.hasNext()) {
                              int anomaliesx = 0;

                              for (ChunkSection section : chunk.getSectionArray()) {
                                 if (section != null && !section.isEmpty()) {
                                    for (int x = 0; x < 16; x += 2) {
                                       for (int z = 0; z < 16; z += 2) {
                                          for (int y = 0; y < 16; y += 2) {
                                             BlockState state = section.getBlockState(x, y, z);
                                             Block b = state.getBlock();
                                             if (useDeepslate
                                                && b == Blocks.DEEPSLATE
                                                && state.contains(Properties.AXIS)
                                                && state.get(Properties.AXIS) != Axis.Y) {
                                                anomaliesx++;
                                             } else if (!useVault || b != Blocks.OBSIDIAN && b != Blocks.CRYING_OBSIDIAN && b != Blocks.RESPAWN_ANCHOR) {
                                                if (useKelp && b == Blocks.KELP) {
                                                   anomaliesx++;
                                                } else if (!useVines || b != Blocks.CAVE_VINES && b != Blocks.CAVE_VINES_PLANT) {
                                                   if (!useAmethyst
                                                      || b != Blocks.AMETHYST_CLUSTER && b != Blocks.LARGE_AMETHYST_BUD && b != Blocks.MEDIUM_AMETHYST_BUD) {
                                                      if (useBee && b == Blocks.BEE_NEST) {
                                                         anomaliesx++;
                                                      }
                                                   } else {
                                                      anomaliesx++;
                                                   }
                                                } else {
                                                   anomaliesx++;
                                                }
                                             } else {
                                                anomaliesx++;
                                             }

                                             if (anomaliesx >= 12) {
                                                break;
                                             }
                                          }

                                          if (anomaliesx >= 12) {
                                             break;
                                          }
                                       }

                                       if (anomaliesx >= 12) {
                                          break;
                                       }
                                    }

                                    if (anomaliesx >= 12) {
                                       score += anomaliesx * 4;
                                       int pct = Math.min(100, score);
                                       if (pct >= threshold) {
                                          String reason;
                                          if (spawnerCount > 0) {
                                             reason = spawnerCount + " Spawner";
                                          } else if (shulkerCount > 0) {
                                             reason = shulkerCount + " Shulker";
                                          } else if (storageCount > 0) {
                                             reason = storageCount + " Storage";
                                          } else {
                                             reason = anomaliesx + " Blocks";
                                          }

                                          int cx = cp.getStartX() + 8;
                                          int cz = cp.getStartZ() + 8;
                                          int dist = (int)Math.hypot(cx - playerPos.getX(), cz - playerPos.getZ());
                                          SusChunkV3.SusChunkResult res = new SusChunkV3.SusChunkResult(cp, pct, dist, reason);
                                          found.add(res);
                                          map.put(cp, res);
                                          if (alert && pct >= 60 && this.alertedChunks.add(cp.toLong())) {
                                             this.client
                                                .execute(
                                                   () -> {
                                                      if (this.client.player != null) {
                                                         this.client
                                                            .player
                                                            .sendMessage(
                                                               Text.literal(
                                                                  "§6[ApexClient] §eSusChunk V3: §c"
                                                                     + pct
                                                                     + "% Base §7at chunk ["
                                                                     + cp.x
                                                                     + ", "
                                                                     + cp.z
                                                                     + "] §f(X:"
                                                                     + cx
                                                                     + " Z:"
                                                                     + cz
                                                                     + ") §8["
                                                                     + reason
                                                                     + "]"
                                                               ),
                                                               false
                                                            );
                                                      }
                                                   }
                                                );
                                          }
                                       }
                                       break;
                                    }
                                 }
                              }
                           }

                           BlockPos pos = (BlockPos)anomalies.next();
                           BlockEntity be = this.client.world.getBlockEntity(pos);
                           if (be instanceof ShulkerBoxBlockEntity && useShulkers) {
                              score += 25;
                              shulkerCount++;
                           } else if (be instanceof MobSpawnerBlockEntity && useSpawners) {
                              score += 22;
                              spawnerCount++;
                           } else if (be instanceof BeaconBlockEntity && useStorages) {
                              score += 30;
                           } else if ((be instanceof ChestBlockEntity || be instanceof BarrelBlockEntity) && useStorages) {
                              score += 7;
                              storageCount++;
                           } else if ((be instanceof HopperBlockEntity || be instanceof DropperBlockEntity || be instanceof DispenserBlockEntity)
                              && useStorages) {
                              score += 6;
                              storageCount++;
                           } else if ((be instanceof EnderChestBlockEntity || be instanceof BrewingStandBlockEntity) && useStorages) {
                              score += 9;
                              storageCount++;
                           }
                        }
                     }

                     found.sort(Comparator.comparingInt(SusChunkV3.SusChunkResult::percent).reversed());
                     this.results = List.copyOf(found);
                     this.resultMap = Map.copyOf(map);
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
      List<SusChunkV3.SusChunkResult> list = this.results;
      if (!list.isEmpty()) {
         int alpha = this.fillAlpha.getInt();
         boolean drawTracers = this.tracers.isValue();

         for (SusChunkV3.SusChunkResult r : list) {
            Color line = colorForPercent(r.percent(), 235);
            Color fill = colorForPercent(r.percent(), alpha);
            ChunkRenderUtil.drawVipChunk(event.renderer, r.pos(), fill, line, drawTracers);
         }
      }
   }

   @Subscribe
   public void onHudRender(HudRenderEvent event) {
      if (this.client != null && this.client.getWindow() != null) {
         int screenWidth = this.client.getWindow().getScaledWidth();
         int screenHeight = this.client.getWindow().getScaledHeight();
         TextRenderer tr = TextRenderer.get();
         if (this.aimTooltip.isValue() && this.client.player != null) {
            ChunkPos aimed = this.getAimedChunk();
            if (aimed != null) {
               SusChunkV3.SusChunkResult r = this.resultMap.get(aimed);
               if (r != null) {
                  int pct = r.percent();
                  String badgeText = "Chunk [" + aimed.x + ", " + aimed.z + "]  •  " + pct + "% BASE (" + r.reason() + ")";
                  double bw = tr.getWidth(badgeText) + 20.0;
                  double bx = (screenWidth - bw) * 0.5;
                  double by = screenHeight * 0.5 + 18.0;
                  Color pctColor = colorForPercent(pct, 255);
                  Color border = colorForPercent(pct, 160);
                  GlassRenderer.drawPanel(
                     bx, by, bx + bw, by + 20.0, 7.0, 7.0, 7.0, 7.0, new Color(10, 12, 20, 205), border, Theme.GLASS_EDGE, 1.1, true, true, 1.0
                  );
                  tr.draw(badgeText, bx + 10.0, by + 5.0, pctColor, false);
               }
            }
         }

         List<SusChunkV3.SusChunkResult> list = this.results;
         if (this.showHud.isValue() && !list.isEmpty()) {
            int shown = Math.min(5, list.size());
            float panelW = 210.0F;
            float rowH = 15.0F;
            float panelH = 26.0F + shown * rowH + 6.0F;
            float x = screenWidth - panelW - 10.0F;
            float y = 46.0F;
            GlassRenderer.drawPanel(
               x, y, x + panelW, y + panelH, 9.0, 9.0, 9.0, 9.0, new Color(10, 12, 20, 200), Theme.accent(125), Theme.GLASS_EDGE, 1.1, true, true, 1.0
            );
            tr.draw("SUSCHUNK V3 • BASE %", x + 10.0, y + 7.0, Theme.accent(), false);

            for (int i = 0; i < shown; i++) {
               SusChunkV3.SusChunkResult r = list.get(i);
               double ry = y + 24.0 + i * rowH;
               Color pctColor = colorForPercent(r.percent(), 255);
               String line = r.percent() + "%  •  [" + r.pos().x + ", " + r.pos().z + "]  (" + r.distance() + "m)";
               tr.draw(line, x + 10.0, ry, pctColor, false);
            }
         }
      }
   }

   private ChunkPos getAimedChunk() {
      if (this.client.crosshairTarget != null && this.client.crosshairTarget.getType() == Type.BLOCK) {
         BlockHitResult bhr = (BlockHitResult)this.client.crosshairTarget;
         return new ChunkPos(bhr.getBlockPos());
      }

      if (this.client.player == null) {
         return null;
      }

      Vec3d eye = this.client.player.getEyePos();
      Vec3d dir = this.client.player.getRotationVec(1.0F);
      if (Math.abs(dir.y) > 0.01) {
         double t = (63.0 - eye.y) / dir.y;
         if (t > 0.0 && t < 300.0) {
            int wx = (int)Math.floor(eye.x + dir.x * t);
            int wz = (int)Math.floor(eye.z + dir.z * t);
            return new ChunkPos(wx >> 4, wz >> 4);
         }
      }

      return this.client.player.getChunkPos();
   }

   private static Color colorForPercent(int pct, int alpha) {
      if (pct >= 75) {
         return new Color(255, 65, 115, alpha);
      } else {
         return pct >= 50 ? new Color(255, 155, 50, alpha) : new Color(75, 235, 190, alpha);
      }
   }

   private record SusChunkResult(ChunkPos pos, int percent, int distance, String reason) {
   }
}
