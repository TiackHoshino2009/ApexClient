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
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;

public class ArrowItemFinder extends Module {
   private BooleanSetting tracers;
   private BooleanSetting valuablesOnly;

   @Override
   public String getName() {
      return "ItemFinder";
   }

   @Override
   public String getDescription() {
      return "Arrow+ highlights dropped valuable loot (totems, elytras, shulkers, netherite).";
   }

   @Override
   public void init() {
      this.setModuleInfo(262, -1, ModuleCategory.ARROW);
      this.tracers = new BooleanSetting(1, true) {
         @Override
         public String getLabel() {
            return "Tracers";
         }

         @Override
         public String getDescription() {
            return "Draw tracers to dropped items";
         }
      };
      this.valuablesOnly = new BooleanSetting(2, true) {
         @Override
         public String getLabel() {
            return "Valuables Only";
         }

         @Override
         public String getDescription() {
            return "Only highlight high-value raid loot";
         }
      };
      this.addSettings(new Setting[]{this.tracers, this.valuablesOnly});
   }

   @Subscribe
   public void onRender3D(Render3DEvent event) {
      if (this.client.world != null) {
         Color fill = new Color(90, 255, 190, 60);
         Color line = new Color(110, 255, 210, 240);

         for (Entity entity : this.client.world.getEntities()) {
            if (entity instanceof ItemEntity itemEntity && (!this.valuablesOnly.isValue() || isValuable(itemEntity.getStack().getItem()))) {
               double x = itemEntity.getX();
               double y = itemEntity.getY();
               double z = itemEntity.getZ();
               event.renderer.box(x - 0.25, y, z - 0.25, x + 0.25, y + 0.5, z + 0.25, fill, line, BoxRenderMode.Both, 0);
               if (this.tracers.isValue()) {
                  event.renderer.line(x, y + 0.25, z, Renderer3D.cameraOrigin.x, Renderer3D.cameraOrigin.y, Renderer3D.cameraOrigin.z, line);
               }
            }
         }
      }
   }

   private static boolean isValuable(Item item) {
      return item == Items.TOTEM_OF_UNDYING
         || item == Items.ELYTRA
         || item == Items.NETHERITE_INGOT
         || item == Items.NETHERITE_SWORD
         || item == Items.NETHERITE_PICKAXE
         || item == Items.NETHERITE_CHESTPLATE
         || item == Items.ENCHANTED_GOLDEN_APPLE
         || item == Items.SHULKER_BOX
         || item == Items.END_CRYSTAL;
   }
}
