package dev.ApexClient.util.world;

import dev.ApexClient.KryptonClient;
import dev.ApexClient.setting.NumberSetting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

public class BlockPosMath {
   private BlockPosMath() {
   }

   public static boolean isChunkInRange(NumberSetting range, int chunkX, int chunkZ) {
      if (KryptonClient.minecraftClient.player == null) {
         return false;
      }

      int radius = range.getInt();
      return Math.abs(chunkX - (KryptonClient.minecraftClient.player.getBlockX() >> 4)) > radius
         ? false
         : Math.abs(chunkZ - (KryptonClient.minecraftClient.player.getBlockZ() >> 4)) <= radius;
   }

   public static boolean isInRange(NumberSetting range, BlockPos pos) {
      return isChunkInRange(range, pos.getX() >> 4, pos.getZ() >> 4);
   }

   public static boolean isInRange(NumberSetting range, double x, double z) {
      return isChunkInRange(range, MathHelper.floor(x) >> 4, MathHelper.floor(z) >> 4);
   }
}
