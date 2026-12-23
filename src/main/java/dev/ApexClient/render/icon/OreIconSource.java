package dev.ApexClient.render.icon;

import dev.ApexClient.util.OreEntry;
import dev.ApexClient.util.world.OrePlacement;
import java.util.List;
import net.minecraft.item.ItemStack;

public class OreIconSource implements IconSource<OreEntry> {
   @Override
   public List<OreEntry> getEntries() {
      return OrePlacement.ORES;
   }

   public String getName(OreEntry entry) {
      return entry.getName();
   }

   public ItemStack getIcon(OreEntry entry) {
      return new ItemStack(entry.block().asItem());
   }

   public String getId(OreEntry entry) {
      return entry.getName();
   }
}
