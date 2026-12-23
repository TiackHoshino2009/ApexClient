package dev.ApexClient.config;

public interface ProfileService {
   void requestConfigs();

   void requestCommunityConfigs(String var1);

   void loadConfig(int var1);

   void saveConfig(int var1, String var2);

   void renameConfig(int var1, String var2);

   void setConfigIcon(int var1, String var2);

   void duplicateConfig(int var1, String var2);

   void deleteConfig(int var1);

   void shareConfig(String var1);

   void importConfig(String var1);

   void toggleLike(int var1);

   void applySharedConfig(int var1);

   void resetSettings();

   void saveActiveConfig();
}
