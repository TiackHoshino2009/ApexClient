package dev.ApexClient.module;

public enum ModuleCategory {
   COMBAT("Combat", "swords"),
   MISC("Misc", "misc"),
   DONUT("Donut", "donut"),
   BASEFINDING("BaseFinding", "basefinder"),
   RENDER("Render", "render"),
   CLIENT("Client", "client"),
   ARROW("Arrow+", "swords"),
   ANUBIS("Anubis", "misc"),
   GLAZE("Glaze", "render");

   public String displayName;
   public String iconName;

   ModuleCategory(String displayName, String iconName) {
      this.displayName = displayName;
      this.iconName = iconName;
   }

   @Override
   public String toString() {
      return this.displayName;
   }
}
