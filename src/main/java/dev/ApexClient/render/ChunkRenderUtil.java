package dev.ApexClient.render;

import dev.ApexClient.render.color.Color;
import net.minecraft.util.math.ChunkPos;

public final class ChunkRenderUtil {
   private ChunkRenderUtil() {
   }

   public static void drawVipChunk(Renderer3D renderer, ChunkPos cp, Color fill, Color outline, boolean tracer) {
      drawVipChunk(renderer, cp.getStartX(), cp.getStartZ(), 63.02, fill, outline, tracer);
   }

   public static void drawVipChunk(Renderer3D renderer, double x1, double z1, double y, Color fill, Color outline, boolean tracer) {
      double x2 = x1 + 16.0;
      double z2 = z1 + 16.0;
      renderer.box(x1 + 0.08, y, z1 + 0.08, x2 - 0.08, y + 0.03, z2 - 0.08, fill, outline, BoxRenderMode.Both, 0);
      double tickH = 0.85;
      renderer.line(x1 + 0.08, y, z1 + 0.08, x1 + 0.08, y + tickH, z1 + 0.08, outline);
      renderer.line(x2 - 0.08, y, z1 + 0.08, x2 - 0.08, y + tickH, z1 + 0.08, outline);
      renderer.line(x1 + 0.08, y, z2 - 0.08, x1 + 0.08, y + tickH, z2 - 0.08, outline);
      renderer.line(x2 - 0.08, y, z2 - 0.08, x2 - 0.08, y + tickH, z2 - 0.08, outline);
      if (tracer) {
         renderer.line(x1 + 8.0, y + 0.05, z1 + 8.0, Renderer3D.cameraOrigin.x, Renderer3D.cameraOrigin.y, Renderer3D.cameraOrigin.z, outline);
      }
   }
}
