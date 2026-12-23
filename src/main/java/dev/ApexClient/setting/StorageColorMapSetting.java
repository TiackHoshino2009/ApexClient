package dev.ApexClient.setting;

import dev.ApexClient.render.color.Color;
import dev.ApexClient.render.icon.IconSources;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.block.Block;

public class StorageColorMapSetting extends ItemColorMapSetting<Block> {
   public StorageColorMapSetting(int id, Map<Block, Color> map, List<Block> list) {
      super(id, IconSources.blocks(list), map);
   }

   public StorageColorMapSetting(int id, Map<Block, Color> map) {
      this(id, map, null);
   }

   public StorageColorMapSetting(int id) {
      this(id, new HashMap<>(), null);
   }
}
