package dev.ApexClient.setting;

import dev.ApexClient.render.icon.IconSources;
import java.util.Set;
import net.minecraft.block.Block;

public class BlockListSetting extends ItemSetSetting<Block> {
   public BlockListSetting(int id, Set<Block> set) {
      super(id, IconSources.blocks(), set);
   }
}
