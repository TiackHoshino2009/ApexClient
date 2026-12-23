package dev.ApexClient.module.impl;

import dev.ApexClient.event.Render3DEvent;
import dev.ApexClient.event.Subscribe;
import dev.ApexClient.module.Module;
import dev.ApexClient.module.ModuleCategory;
import dev.ApexClient.render.BoxRenderMode;
import dev.ApexClient.render.Renderer3D;
import dev.ApexClient.render.color.Color;
import dev.ApexClient.setting.BooleanSetting;
import dev.ApexClient.setting.Setting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;

public class GlazeInvisESP extends Module {
   private BooleanSetting tracers;

   @Override
   public String getName() {
      return "InvisESP";
   }

   @Override
   public String getDescription() {
      return "Glaze reveals invisible players through walls with glowing hitboxes.";
   }

   @Override
   public void init() {
      this.setModuleInfo(272, -1, ModuleCategory.GLAZE);
      this.tracers = new BooleanSetting(1, true) {
         @Override
         public String getLabel() {
            return "Tracers";
         }

         @Override
         public String getDescription() {
            return "Draw tracers to invisible players";
         }
      };
      this.addSettings(new Setting[]{this.tracers});
   }

   @Subscribe
   public void onRender3D(Render3DEvent event) {
      if (this.client.world != null && this.client.player != null) {
         Color fill = new Color(255, 70, 175, 55);
         Color line = new Color(255, 105, 200, 240);

         for (Entity entity : this.client.world.getEntities()) {
            if (entity instanceof PlayerEntity p && p != this.client.player && p.isInvisible()) {
               Box b = p.getBoundingBox();
               event.renderer.box(b.minX, b.minY, b.minZ, b.maxX, b.maxY, b.maxZ, fill, line, BoxRenderMode.Both, 0);
               if (this.tracers.isValue()) {
                  event.renderer
                     .line(p.getX(), p.getY() + 1.0, p.getZ(), Renderer3D.cameraOrigin.x, Renderer3D.cameraOrigin.y, Renderer3D.cameraOrigin.z, line);
               }
            }
         }
      }
   }
}
