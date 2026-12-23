package dev.ApexClient.setting;

import dev.ApexClient.render.icon.IconSources;
import dev.ApexClient.util.OreEntry;
import java.util.Set;

public class OreListSetting extends ItemSetSetting<OreEntry> {
   public OreListSetting(Set<OreEntry> set) {
      super(76, IconSources.ores(), set);
   }
}
