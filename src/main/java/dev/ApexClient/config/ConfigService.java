package dev.ApexClient.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.ApexClient.KryptonClient;
import dev.ApexClient.gui.ConfigScreen;
import dev.ApexClient.module.Module;
import dev.ApexClient.module.ModuleManager;
import dev.ApexClient.module.impl.ClickGUI;
import dev.ApexClient.setting.BooleanSetting;
import dev.ApexClient.setting.ColorPaletteSetting;
import dev.ApexClient.setting.EnumSetting;
import dev.ApexClient.setting.KeybindSetting;
import dev.ApexClient.setting.NumberRangeSetting;
import dev.ApexClient.setting.NumberSetting;
import dev.ApexClient.setting.Setting;
import dev.ApexClient.setting.StringListSetting;
import dev.ApexClient.setting.StringSetting;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

public class ConfigService implements ProfileService {
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private final List<ConfigProfile> profiles = new ArrayList<>();
   private int nextId = 1;
   private boolean initialized = false;

   private Path getConfigDir() {
      Path base = KryptonClient.minecraftClient != null && KryptonClient.minecraftClient.runDirectory != null
         ? KryptonClient.minecraftClient.runDirectory.toPath()
         : Path.of(".");
      return base.resolve("config").resolve("ApexClient").resolve("configs");
   }

   private Path getIndexFile() {
      return this.getConfigDir().resolve("profiles.json");
   }

   private Path getProfileFile(int id) {
      return this.getConfigDir().resolve("profile_" + id + ".json");
   }

   private synchronized void ensureLoaded() {
      if (!this.initialized) {
         this.initialized = true;

         try {
            Files.createDirectories(this.getConfigDir());
            Path indexFile = this.getIndexFile();
            if (Files.exists(indexFile)) {
               String json = Files.readString(indexFile, StandardCharsets.UTF_8);
               JsonObject root = JsonParser.parseString(json).getAsJsonObject();
               this.nextId = root.has("nextId") ? root.get("nextId").getAsInt() : 1;
               KryptonClient.activeConfigId = root.has("activeId") ? root.get("activeId").getAsInt() : 1;
               if (root.has("profiles") && root.get("profiles").isJsonArray()) {
                  for (JsonElement el : root.getAsJsonArray("profiles")) {
                     JsonObject obj = el.getAsJsonObject();
                     int id = obj.get("id").getAsInt();
                     String name = obj.get("name").getAsString();
                     long updatedAt = obj.has("updatedAt") ? obj.get("updatedAt").getAsLong() : System.currentTimeMillis();
                     String icon = obj.has("icon") ? obj.get("icon").getAsString() : "";
                     this.profiles.add(new ConfigProfile(id, name, updatedAt, icon));
                     if (id >= this.nextId) {
                        this.nextId = id + 1;
                     }
                  }
               }
            }
         } catch (Exception var12) {
         }

         if (this.profiles.isEmpty()) {
            ConfigProfile def = new ConfigProfile(1, "Default", System.currentTimeMillis(), "minecraft:end_crystal");
            this.profiles.add(def);
            this.nextId = 2;
            KryptonClient.activeConfigId = 1;
            this.writeProfileData(1);
            this.saveIndex();
         } else {
            boolean foundActive = false;

            for (ConfigProfile p : this.profiles) {
               if (p.id() == KryptonClient.activeConfigId) {
                  foundActive = true;
                  break;
               }
            }

            if (!foundActive) {
               KryptonClient.activeConfigId = this.profiles.get(0).id();
            }

            this.applyProfileFromDisk(KryptonClient.activeConfigId);
         }
      }
   }

   private void saveIndex() {
      try {
         Files.createDirectories(this.getConfigDir());
         JsonObject root = new JsonObject();
         root.addProperty("nextId", this.nextId);
         root.addProperty("activeId", KryptonClient.activeConfigId);
         JsonArray arr = new JsonArray();

         for (ConfigProfile p : this.profiles) {
            JsonObject obj = new JsonObject();
            obj.addProperty("id", p.id());
            obj.addProperty("name", p.name());
            obj.addProperty("updatedAt", p.updatedAt());
            obj.addProperty("icon", p.icon() != null ? p.icon() : "");
            arr.add(obj);
         }

         root.add("profiles", arr);
         Files.writeString(this.getIndexFile(), GSON.toJson(root), StandardCharsets.UTF_8);
      } catch (Exception var6) {
      }
   }

   private JsonObject serializeCurrentState() {
      JsonObject root = new JsonObject();
      JsonObject modulesObj = new JsonObject();
      ModuleManager manager = KryptonClient.kryptonClient != null ? KryptonClient.kryptonClient.getModuleManager() : null;
      if (manager == null) {
         return root;
      }

      for (Module module : manager.getModules()) {
         JsonObject modObj = new JsonObject();
         boolean enabled = module.isEnabled() && !(module instanceof ClickGUI);
         modObj.addProperty("enabled", enabled);
         modObj.addProperty("keybind", module.getKeybind());
         JsonObject settingsObj = new JsonObject();
         List<Setting> settings = module.getSettings();

         for (int i = 0; i < settings.size(); i++) {
            Setting s = settings.get(i);
            String key = i + ":" + (s.settingId & 0xFF);
            if (s instanceof BooleanSetting b) {
               settingsObj.addProperty(key, b.isValue());
            } else if (s instanceof NumberSetting n) {
               settingsObj.addProperty(key, n.getValue());
            } else if (s instanceof EnumSetting<?> e) {
               settingsObj.addProperty(key, e.getIndex());
            } else if (s instanceof StringSetting str) {
               settingsObj.addProperty(key, str.getValue() != null ? str.getValue() : "");
            } else if (s instanceof KeybindSetting kb) {
               settingsObj.addProperty(key, kb.getKey());
            } else if (s instanceof ColorPaletteSetting cp) {
               settingsObj.addProperty(key, cp.getPacked());
            } else if (s instanceof NumberRangeSetting nr) {
               JsonObject r = new JsonObject();
               r.addProperty("min", nr.getLower());
               r.addProperty("max", nr.getUpper());
               settingsObj.add(key, r);
            } else if (s instanceof StringListSetting sl) {
               JsonArray arr = new JsonArray();

               for (String val : sl.getValues()) {
                  arr.add(val);
               }

               settingsObj.add(key, arr);
            }
         }

         modObj.add("settings", settingsObj);
         modulesObj.add(module.getClass().getSimpleName(), modObj);
      }

      root.add("modules", modulesObj);
      return root;
   }

   private void deserializeState(JsonObject root) {
      if (root != null && root.has("modules") && root.get("modules").isJsonObject()) {
         ModuleManager manager = KryptonClient.kryptonClient != null ? KryptonClient.kryptonClient.getModuleManager() : null;
         if (manager != null) {
            JsonObject modulesObj = root.getAsJsonObject("modules");

            for (Module module : manager.getModules()) {
               String modKey = module.getClass().getSimpleName();
               if (modulesObj.has(modKey) && modulesObj.get(modKey).isJsonObject()) {
                  JsonObject modObj = modulesObj.getAsJsonObject(modKey);
                  if (modObj.has("keybind")) {
                     module.setKeybind(modObj.get("keybind").getAsInt());
                  }

                  if (modObj.has("enabled") && !(module instanceof ClickGUI)) {
                     boolean shouldEnable = modObj.get("enabled").getAsBoolean();
                     if (shouldEnable != module.isEnabled()) {
                        try {
                           module.setEnabled(shouldEnable);
                        } catch (Throwable ignored) {
                           module.setEnabledSilently(shouldEnable);
                        }
                     }
                  }

                  if (modObj.has("settings") && modObj.get("settings").isJsonObject()) {
                     JsonObject settingsObj = modObj.getAsJsonObject("settings");
                     List<Setting> settings = module.getSettings();

                     for (int i = 0; i < settings.size(); i++) {
                        Setting s = settings.get(i);
                        String key = i + ":" + (s.settingId & 0xFF);
                        if (settingsObj.has(key)) {
                           JsonElement val = settingsObj.get(key);

                           try {
                              if (s instanceof BooleanSetting b) {
                                 b.setValue(val.getAsBoolean());
                              } else if (s instanceof NumberSetting n) {
                                 n.setValue(val.getAsDouble());
                              } else if (s instanceof EnumSetting<?> e) {
                                 e.setIndex(val.getAsInt());
                              } else if (s instanceof StringSetting str) {
                                 str.setValue(val.getAsString());
                              } else if (s instanceof KeybindSetting kb) {
                                 kb.setKey(val.getAsInt());
                              } else if (s instanceof ColorPaletteSetting cp) {
                                 int packed = val.getAsInt();
                                 cp.setColor(packed >> 16 & 0xFF, packed >> 8 & 0xFF, packed & 0xFF, packed >> 24 & 0xFF);
                              } else if (s instanceof NumberRangeSetting nr && val.isJsonObject()) {
                                 JsonObject r = val.getAsJsonObject();
                                 nr.setLower(r.get("min").getAsDouble());
                                 nr.setUpper(r.get("max").getAsDouble());
                              } else if (s instanceof StringListSetting sl && val.isJsonArray()) {
                                 List<String> list = new ArrayList<>();

                                 for (JsonElement item : val.getAsJsonArray()) {
                                    list.add(item.getAsString());
                                 }

                                 sl.setValues(list);
                              }
                           } catch (Exception var26) {
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void writeProfileData(int id) {
      try {
         Files.createDirectories(this.getConfigDir());
         JsonObject state = this.serializeCurrentState();
         Files.writeString(this.getProfileFile(id), GSON.toJson(state), StandardCharsets.UTF_8);
      } catch (Exception var3) {
      }
   }

   private boolean applyProfileFromDisk(int id) {
      Path file = this.getProfileFile(id);
      if (!Files.exists(file)) {
         return false;
      }

      try {
         String json = Files.readString(file, StandardCharsets.UTF_8);
         JsonObject root = JsonParser.parseString(json).getAsJsonObject();
         this.deserializeState(root);
         return true;
      } catch (Exception ignored) {
         return false;
      }
   }

   private void notifyScreen(int selectId, String toast) {
      if (KryptonClient.minecraftClient != null && KryptonClient.minecraftClient.currentScreen instanceof ConfigScreen cs) {
         cs.onLocalConfigsUpdated(this.profiles);
         if (toast != null) {
            cs.onLocalActionComplete(selectId, toast);
         }
      }
   }

   private void resetSetting(Setting setting, Module module) {
      setting.reset();
      if (setting instanceof KeybindSetting keybind) {
         if (keybind.isModuleKeybind()) {
            module.setKeybind(keybind.getDefaultKey());
         }
      }
   }

   private void resetAll(boolean onlyMatching) {
      ModuleManager registry = KryptonClient.kryptonClient.getModuleManager();

      for (Module module : registry.getModules()) {
         if (module.isEnabled() && !(module instanceof ClickGUI)) {
            module.setEnabled(false);
         }

         for (Setting setting : module.getSettings()) {
            if (!onlyMatching || setting.isShareable()) {
               this.resetSetting(setting, module);
            }
         }
      }
   }

   @Override
   public void loadConfig(int id) {
      this.ensureLoaded();
      if (this.applyProfileFromDisk(id)) {
         KryptonClient.activeConfigId = id;
         this.saveIndex();
         this.notifyScreen(id, "Config loaded");
      } else if (KryptonClient.minecraftClient.currentScreen instanceof ConfigScreen cs) {
         cs.onLocalActionError("Failed to load config file.");
      }
   }

   @Override
   public void saveConfig(int id, String text) {
      this.ensureLoaded();
      long now = System.currentTimeMillis();
      if (id > 0) {
         for (int i = 0; i < this.profiles.size(); i++) {
            ConfigProfile p = this.profiles.get(i);
            if (p.id() == id) {
               this.profiles.set(i, new ConfigProfile(p.id(), p.name(), now, p.icon()));
               KryptonClient.activeConfigId = id;
               this.writeProfileData(id);
               this.saveIndex();
               this.notifyScreen(id, "Config saved");
               return;
            }
         }
      } else {
         int newId = this.nextId++;
         String name = text != null && !text.isBlank() ? text.strip() : "Config " + newId;
         ConfigProfile created = new ConfigProfile(newId, name, now, "minecraft:end_crystal");
         this.profiles.add(created);
         KryptonClient.activeConfigId = newId;
         this.writeProfileData(newId);
         this.saveIndex();
         this.notifyScreen(newId, "Config saved");
      }
   }

   @Override
   public void saveActiveConfig() {
      this.ensureLoaded();
      int id = KryptonClient.activeConfigId;
      if (id <= 0 && !this.profiles.isEmpty()) {
         id = this.profiles.get(0).id();
         KryptonClient.activeConfigId = id;
      }

      if (id > 0) {
         long now = System.currentTimeMillis();

         for (int i = 0; i < this.profiles.size(); i++) {
            ConfigProfile p = this.profiles.get(i);
            if (p.id() == id) {
               this.profiles.set(i, new ConfigProfile(p.id(), p.name(), now, p.icon()));
               break;
            }
         }

         this.writeProfileData(id);
         this.saveIndex();
      }
   }

   @Override
   public void deleteConfig(int id) {
      this.ensureLoaded();
      this.profiles.removeIf(p -> p.id() == id);

      try {
         Files.deleteIfExists(this.getProfileFile(id));
      } catch (IOException var3) {
      }

      if (KryptonClient.activeConfigId == id) {
         KryptonClient.activeConfigId = this.profiles.isEmpty() ? 0 : this.profiles.get(0).id();
      }

      this.saveIndex();
      this.notifyScreen(KryptonClient.activeConfigId, "Config deleted");
   }

   @Override
   public void toggleLike(int id) {
   }

   @Override
   public void applySharedConfig(int id) {
   }

   @Override
   public void shareConfig(String text) {
      this.ensureLoaded();

      try {
         JsonObject state = this.serializeCurrentState();
         byte[] raw = GSON.toJson(state).getBytes(StandardCharsets.UTF_8);
         ByteArrayOutputStream baos = new ByteArrayOutputStream();
         GZIPOutputStream gzip = new GZIPOutputStream(baos);

         try {
            gzip.write(raw);
         } catch (Throwable var9) {
            try {
               gzip.close();
            } catch (Throwable var8) {
               var9.addSuppressed(var8);
            }

            throw var9;
         }

         gzip.close();
         String var13 = "APEX-" + Base64.getUrlEncoder().withoutPadding().encodeToString(baos.toByteArray());
         if (KryptonClient.minecraftClient != null && KryptonClient.minecraftClient.keyboard != null) {
            KryptonClient.minecraftClient.keyboard.setClipboard(var13);
         }

         if (KryptonClient.minecraftClient != null && KryptonClient.minecraftClient.currentScreen instanceof ConfigScreen cs) {
            cs.onLocalShareCreated(var13.substring(0, Math.min(10, var13.length())));
            cs.onLocalActionComplete(-1, "Config code copied to clipboard");
         }
      } catch (Exception e) {
         if (KryptonClient.minecraftClient != null && KryptonClient.minecraftClient.currentScreen instanceof ConfigScreen cs) {
            cs.onLocalActionError("Failed to export config.");
         }
      }
   }

   @Override
   public void importConfig(String text) {
      this.ensureLoaded();
      if (text != null && !text.isBlank()) {
         try {
            String trimmed = text.strip();
            if (trimmed.startsWith("APEX-")) {
               trimmed = trimmed.substring(5);
            }

            byte[] compressed = Base64.getUrlDecoder().decode(trimmed);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();

            try (GZIPInputStream gzip = new GZIPInputStream(new ByteArrayInputStream(compressed))) {
               gzip.transferTo(baos);
            }

            String json = baos.toString(StandardCharsets.UTF_8);
            JsonObject root = JsonParser.parseString(json).getAsJsonObject();
            this.deserializeState(root);
            int newId = this.nextId++;
            this.profiles.add(new ConfigProfile(newId, "Imported " + newId, System.currentTimeMillis(), "minecraft:ender_pearl"));
            KryptonClient.activeConfigId = newId;
            this.writeProfileData(newId);
            this.saveIndex();
            this.notifyScreen(newId, "Config imported");
         } catch (Exception e) {
            if (KryptonClient.minecraftClient != null && KryptonClient.minecraftClient.currentScreen instanceof ConfigScreen cs) {
               cs.onLocalActionError("Invalid ApexClient config code.");
            }
         }
      }
   }

   @Override
   public void resetSettings() {
      this.resetAll(false);
      this.saveActiveConfig();
   }

   @Override
   public void renameConfig(int id, String text) {
      this.ensureLoaded();
      if (text != null && !text.isBlank()) {
         for (int i = 0; i < this.profiles.size(); i++) {
            ConfigProfile p = this.profiles.get(i);
            if (p.id() == id) {
               this.profiles.set(i, new ConfigProfile(p.id(), text.strip(), System.currentTimeMillis(), p.icon()));
               this.saveIndex();
               this.notifyScreen(id, "Config renamed");
               return;
            }
         }
      }
   }

   @Override
   public void setConfigIcon(int id, String text) {
      this.ensureLoaded();

      for (int i = 0; i < this.profiles.size(); i++) {
         ConfigProfile p = this.profiles.get(i);
         if (p.id() == id) {
            this.profiles.set(i, new ConfigProfile(p.id(), p.name(), System.currentTimeMillis(), text));
            this.saveIndex();
            this.notifyScreen(id, "Icon updated");
            return;
         }
      }
   }

   @Override
   public void duplicateConfig(int id, String text) {
      this.ensureLoaded();
      int newId = this.nextId++;
      String name = text != null && !text.isBlank() ? text.strip() : "Config " + newId;
      String icon = "minecraft:end_crystal";

      for (ConfigProfile p : this.profiles) {
         if (p.id() == id) {
            icon = p.icon();
            break;
         }
      }

      this.profiles.add(new ConfigProfile(newId, name, System.currentTimeMillis(), icon));

      try {
         Path src = this.getProfileFile(id);
         if (Files.exists(src)) {
            Files.copy(src, this.getProfileFile(newId));
         } else {
            this.writeProfileData(newId);
         }
      } catch (IOException e) {
         this.writeProfileData(newId);
      }

      this.saveIndex();
      this.notifyScreen(newId, "Config duplicated");
   }

   @Override
   public void requestConfigs() {
      this.ensureLoaded();
      if (KryptonClient.minecraftClient != null && KryptonClient.minecraftClient.currentScreen instanceof ConfigScreen cs) {
         cs.onLocalConfigsUpdated(this.profiles);
      }
   }

   @Override
   public void requestCommunityConfigs(String text) {
      this.ensureLoaded();
      if (KryptonClient.minecraftClient != null && KryptonClient.minecraftClient.currentScreen instanceof ConfigScreen cs) {
         cs.onLocalConfigsUpdated(this.profiles);
      }
   }

   public String getActiveConfigName() {
      this.ensureLoaded();

      for (ConfigProfile p : this.profiles) {
         if (p.id() == KryptonClient.activeConfigId) {
            return p.name();
         }
      }

      return "Default";
   }
}
