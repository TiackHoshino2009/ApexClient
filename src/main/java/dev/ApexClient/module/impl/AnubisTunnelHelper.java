package dev.ApexClient.module.impl;

import dev.ApexClient.event.Render3DEvent;
import dev.ApexClient.event.Subscribe;
import dev.ApexClient.module.Module;
import dev.ApexClient.module.ModuleCategory;
import dev.ApexClient.render.BoxRenderMode;
import dev.ApexClient.render.color.Color;
import dev.ApexClient.setting.BooleanSetting;
import dev.ApexClient.setting.Setting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class AnubisTunnelHelper extends Module {
   private BooleanSetting renderGuide;

   @Override
   public String getName() {
      return "TunnelGuide";
   }

   @Override
   public String getDescription() {
      return "Anubis 1x2 / 3x3 base-raiding & tunnel-mining guide box ahead of you.";
   }

   @Override
   public void init() {
      this.setModuleInfo(264, -1, ModuleCategory.ANUBIS);
      this.renderGuide = new BooleanSetting(1, true) {
         @Override
         public String getLabel() {
            return "3x3 Tunnel Box";
         }

         @Override
         public String getDescription() {
            return "Highlight the 3x3 mining corridor ahead";
         }
      };
      this.addSettings(new Setting[]{this.renderGuide});
   }

   @Subscribe
   public void onRender3D(Render3DEvent event) {
      if (this.renderGuide.isValue() && this.client.player != null) {
         Direction facing = this.client.player.getHorizontalFacing();
         BlockPos base = this.client.player.getBlockPos().offset(facing, 2);
         Color fill = new Color(80, 195, 255, 28);
         Color line = new Color(110, 215, 255, 190);
         event.renderer
            .box(base.getX() - 1.0, base.getY(), base.getZ() - 1.0, base.getX() + 2.0, base.getY() + 3.0, base.getZ() + 2.0, fill, line, BoxRenderMode.Both, 0);
      }
   }
}
