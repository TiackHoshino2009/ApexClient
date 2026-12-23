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
import net.minecraft.entity.mob.DrownedEntity;
import net.minecraft.item.Items;
import net.minecraft.util.math.Box;

public class GlazeDrownedTridentESP extends Module {
   private BooleanSetting tracers;

   @Override
   public String getName() {
      return "TridentDrownedESP";
   }

   @Override
   public String getDescription() {
      return "Glaze highlights Drowned holding Tridents for easy trident farming.";
   }

   @Override
   public void init() {
      this.setModuleInfo(273, -1, ModuleCategory.GLAZE);
      this.tracers = new BooleanSetting(1, true) {
         @Override
         public String getLabel() {
            return "Tracers";
         }

         @Override
         public String getDescription() {
            return "Draw tracers to trident drowned";
         }
      };
      this.addSettings(new Setting[]{this.tracers});
   }

   @Subscribe
   public void onRender3D(Render3DEvent event) {
      if (this.client.world != null) {
         Color fill = new Color(60, 235, 215, 55);
         Color line = new Color(90, 250, 235, 240);

         for (Entity entity : this.client.world.getEntities()) {
            if (entity instanceof DrownedEntity d && (d.getMainHandStack().isOf(Items.TRIDENT) || d.getOffHandStack().isOf(Items.TRIDENT))) {
               Box b = d.getBoundingBox();
               event.renderer.box(b.minX, b.minY, b.minZ, b.maxX, b.maxY, b.maxZ, fill, line, BoxRenderMode.Both, 0);
               if (this.tracers.isValue()) {
                  event.renderer
                     .line(d.getX(), d.getY() + 1.0, d.getZ(), Renderer3D.cameraOrigin.x, Renderer3D.cameraOrigin.y, Renderer3D.cameraOrigin.z, line);
               }
            }
         }
      }
   }
}
