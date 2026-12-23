package dev.ApexClient.render;

import com.mojang.blaze3d.systems.RenderPass;

public interface GlobalScissorState {
   void pushGlobalScissor(int var1, int var2, int var3, int var4);

   void popGlobalScissor();

   @Deprecated
   void applyGlobalScissor(RenderPass var1);
}
