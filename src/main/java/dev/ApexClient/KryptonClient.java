package dev.ApexClient;

import dev.ApexClient.asset.AssetManifest;
import dev.ApexClient.config.ConfigService;
import dev.ApexClient.config.ProfileService;
import dev.ApexClient.event.EventBus;
import dev.ApexClient.event.Subscribe;
import dev.ApexClient.event.WorldJoinEvent;
import dev.ApexClient.gui.ClickGuiScreen;
import dev.ApexClient.mail.MailBox;
import dev.ApexClient.mail.MailService;
import dev.ApexClient.module.Module;
import dev.ApexClient.module.ModuleCategory;
import dev.ApexClient.module.ModuleManager;
import dev.ApexClient.module.impl.AdminList;
import dev.ApexClient.module.impl.AimAssist;
import dev.ApexClient.module.impl.AnchorMacro;
import dev.ApexClient.module.impl.AnchorOptimizer;
import dev.ApexClient.module.impl.AntiTrap;
import dev.ApexClient.module.impl.AnubisHotkeysHUD;
import dev.ApexClient.module.impl.AnubisPerformance;
import dev.ApexClient.module.impl.AnubisTunnelHelper;
import dev.ApexClient.module.impl.ArrowFovChanger;
import dev.ApexClient.module.impl.ArrowItemFinder;
import dev.ApexClient.module.impl.ArrowPrimeBase;
import dev.ApexClient.module.impl.ArrowRadarHud;
import dev.ApexClient.module.impl.AspectRatio;
import dev.ApexClient.module.impl.AutoClicker;
import dev.ApexClient.module.impl.AutoCrystal;
import dev.ApexClient.module.impl.AutoDoubleHand;
import dev.ApexClient.module.impl.AutoEat;
import dev.ApexClient.module.impl.AutoFirework;
import dev.ApexClient.module.impl.AutoHitCrystal;
import dev.ApexClient.module.impl.AutoInvTotem;
import dev.ApexClient.module.impl.AutoJumpReset;
import dev.ApexClient.module.impl.AutoLog;
import dev.ApexClient.module.impl.AutoLoot;
import dev.ApexClient.module.impl.AutoMine;
import dev.ApexClient.module.impl.AutoPot;
import dev.ApexClient.module.impl.AutoReconnect;
import dev.ApexClient.module.impl.AutoRespawn;
import dev.ApexClient.module.impl.AutoSell;
import dev.ApexClient.module.impl.AutoSpawnerSell;
import dev.ApexClient.module.impl.AutoTool;
import dev.ApexClient.module.impl.AutoTotem;
import dev.ApexClient.module.impl.AutoTpa;
import dev.ApexClient.module.impl.AutoWalk;
import dev.ApexClient.module.impl.BaseRadar;
import dev.ApexClient.module.impl.BedrockVoidESP;
import dev.ApexClient.module.impl.BlockESP;
import dev.ApexClient.module.impl.BlockNotifier;
import dev.ApexClient.module.impl.BlockOutline;
import dev.ApexClient.module.impl.ChatMacro;
import dev.ApexClient.module.impl.ChunkReloader;
import dev.ApexClient.module.impl.ClickGUI;
import dev.ApexClient.module.impl.CordSnapper;
import dev.ApexClient.module.impl.Crosshair;
import dev.ApexClient.module.impl.CrystalOptimizer;
import dev.ApexClient.module.impl.DiscordPresence;
import dev.ApexClient.module.impl.DoubleAnchor;
import dev.ApexClient.module.impl.ElytraGlide;
import dev.ApexClient.module.impl.ElytraSwap;
import dev.ApexClient.module.impl.FakePay;
import dev.ApexClient.module.impl.FakePlayer;
import dev.ApexClient.module.impl.FakeStats;
import dev.ApexClient.module.impl.FastPlace;
import dev.ApexClient.module.impl.FreeLook;
import dev.ApexClient.module.impl.Freecam;
import dev.ApexClient.module.impl.FriendsModule;
import dev.ApexClient.module.impl.Fullbright;
import dev.ApexClient.module.impl.GlazeCoveredHoleESP;
import dev.ApexClient.module.impl.GlazeDrownedTridentESP;
import dev.ApexClient.module.impl.GlazeHoleTunnelESP;
import dev.ApexClient.module.impl.GlazeInvisESP;
import dev.ApexClient.module.impl.GlazePistonESP;
import dev.ApexClient.module.impl.Goon;
import dev.ApexClient.module.impl.HUD;
import dev.ApexClient.module.impl.HitBox;
import dev.ApexClient.module.impl.HoleESP;
import dev.ApexClient.module.impl.HoverTotem;
import dev.ApexClient.module.impl.InventoryHUD;
import dev.ApexClient.module.impl.ItemDropper;
import dev.ApexClient.module.impl.JumpCircles;
import dev.ApexClient.module.impl.KeyPearl;
import dev.ApexClient.module.impl.KeyWindCharge;
import dev.ApexClient.module.impl.LightFinder;
import dev.ApexClient.module.impl.MaceBomber;
import dev.ApexClient.module.impl.MaceSwap;
import dev.ApexClient.module.impl.MobESP;
import dev.ApexClient.module.impl.MusicHUD;
import dev.ApexClient.module.impl.NameProtect;
import dev.ApexClient.module.impl.NameTags;
import dev.ApexClient.module.impl.NetheriteFinder;
import dev.ApexClient.module.impl.NoHitDelay;
import dev.ApexClient.module.impl.OreSim;
import dev.ApexClient.module.impl.PearlTrajectory;
import dev.ApexClient.module.impl.PlayerESP;
import dev.ApexClient.module.impl.PotionRefill;
import dev.ApexClient.module.impl.Proxy;
import dev.ApexClient.module.impl.Radio;
import dev.ApexClient.module.impl.RaidAssist;
import dev.ApexClient.module.impl.RealHitBox;
import dev.ApexClient.module.impl.RegionMapModule;
import dev.ApexClient.module.impl.RotatedDeepslateESP;
import dev.ApexClient.module.impl.SeedChunkFinder;
import dev.ApexClient.module.impl.ShieldBreaker;
import dev.ApexClient.module.impl.SkinProtect;
import dev.ApexClient.module.impl.SpawnerProtect;
import dev.ApexClient.module.impl.SpawnerSniper;
import dev.ApexClient.module.impl.SpearSwap;
import dev.ApexClient.module.impl.Sprint;
import dev.ApexClient.module.impl.StaffDetector;
import dev.ApexClient.module.impl.StashFinder;
import dev.ApexClient.module.impl.StaticHitBoxes;
import dev.ApexClient.module.impl.StorageESP;
import dev.ApexClient.module.impl.SusChunkFinder;
import dev.ApexClient.module.impl.SusChunkLeakestan;
import dev.ApexClient.module.impl.SusChunkV2;
import dev.ApexClient.module.impl.SusChunkV3;
import dev.ApexClient.module.impl.SuspiciousESP;
import dev.ApexClient.module.impl.SwingSpeed;
import dev.ApexClient.module.impl.TargetHUD;
import dev.ApexClient.module.impl.TotemOffhand;
import dev.ApexClient.module.impl.TriggerBot;
import dev.ApexClient.module.impl.TunnelBaseFinder;
import dev.ApexClient.module.impl.WeatherNotifier;
import dev.ApexClient.module.impl.support.AttackHolder;
import dev.ApexClient.render.FullscreenQuad;
import dev.ApexClient.render.Renderer2D;
import dev.ApexClient.render.svg.SvgIconBaker;
import dev.ApexClient.render.text.FontManager;
import dev.ApexClient.setting.KeybindSetting;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class KryptonClient {
   public static final MatrixStack matrixStack = new MatrixStack();
   public static final MinecraftClient minecraftClient = MinecraftClient.getInstance();
   public static KryptonClient kryptonClient;
   public static volatile String streamToken;
   public static int activeConfigId = 0;
   public ConfigService configService;
   private MailBox mailBox;
   public ModuleManager moduleManager;
   private EventBus eventBus;
   public boolean openedFromInventory;
   public ClickGuiScreen clickGuiScreen;
   public Screen previousScreen;
   public ExecutorService executor;

   public static Identifier id(String path) {
      return Identifier.of("krypton", path);
   }

   public static void clearStreamToken() {
      streamToken = null;
   }

   public ProfileService getConfigService() {
      return this.configService;
   }

   public MailService getMailBox() {
      return this.mailBox;
   }

   public ModuleManager getModuleManager() {
      return this.moduleManager;
   }

   public EventBus getEventBus() {
      return this.eventBus;
   }

   public ClickGuiScreen getClickGuiScreen() {
      return this.clickGuiScreen;
   }

   public void initialize() {
      this.eventBus = new EventBus();
      EventBus.setInstance(this.eventBus);
      this.moduleManager = new ModuleManager();
      this.registerModule(new AimAssist());
      this.registerModule(new AnchorMacro());
      this.registerModule(new AutoCrystal());
      this.registerModule(new AutoDoubleHand());
      this.registerModule(new AutoHitCrystal());
      this.registerModule(new AutoInvTotem());
      this.registerModule(new AutoJumpReset());
      this.registerModule(new AutoPot());
      this.registerModule(new AnchorOptimizer());
      this.registerModule(new AutoTotem());
      this.registerModule(new CrystalOptimizer());
      this.registerModule(new DoubleAnchor());
      this.registerModule(new ElytraSwap());
      this.registerModule(new HitBox());
      this.registerModule(new HoverTotem());
      this.registerModule(new MaceBomber());
      this.registerModule(new MaceSwap());
      this.registerModule(new NoHitDelay());
      this.registerModule(new PotionRefill());
      this.registerModule(new ShieldBreaker());
      this.registerModule(new SpearSwap());
      this.registerModule(new StaticHitBoxes());
      this.registerModule(new TotemOffhand());
      this.registerModule(new TriggerBot());
      this.registerModule(new AutoClicker());
      this.registerModule(new AutoEat());
      this.registerModule(new AutoFirework());
      this.registerModule(new AutoLog());
      this.registerModule(new AutoLoot());
      this.registerModule(new AutoMine());
      this.registerModule(new AutoReconnect());
      this.registerModule(new AutoRespawn());
      this.registerModule(new AutoTool());
      this.registerModule(new AutoTpa());
      this.registerModule(new AutoWalk());
      this.registerModule(new CordSnapper());
      this.registerModule(new ElytraGlide());
      this.registerModule(new FakePlayer());
      this.registerModule(new FastPlace());
      this.registerModule(new Freecam());
      this.registerModule(new KeyPearl());
      this.registerModule(new KeyWindCharge());
      this.registerModule(new NameProtect());
      this.registerModule(new SkinProtect());
      this.registerModule(new Sprint());
      this.registerModule(new Goon());
      this.registerModule(new WeatherNotifier());
      this.registerModule(new AdminList());
      this.registerModule(new AntiTrap());
      this.registerModule(new AutoSell());
      this.registerModule(new AutoSpawnerSell());
      this.registerModule(new FakePay());
      this.registerModule(new FakeStats());
      this.registerModule(new ItemDropper());
      this.registerModule(new NetheriteFinder());
      this.registerModule(new SpawnerProtect());
      this.registerModule(new HoleESP());
      this.registerModule(new LightFinder());
      this.registerModule(new SusChunkFinder());
      this.registerModule(new SusChunkV2());
      this.registerModule(new SusChunkV3());
      this.registerModule(new SusChunkLeakestan());
      this.registerModule(new RegionMapModule());
      this.registerModule(new SuspiciousESP());
      this.registerModule(new TunnelBaseFinder());
      this.registerModule(new BaseRadar());
      this.registerModule(new RaidAssist());
      this.registerModule(new StashFinder());
      this.registerModule(new BedrockVoidESP());
      this.registerModule(new RotatedDeepslateESP());
      this.registerModule(new SpawnerSniper());
      this.registerModule(new ChunkReloader());
      this.registerModule(new StaffDetector());
      this.registerModule(new ArrowRadarHud());
      this.registerModule(new ArrowPrimeBase());
      this.registerModule(new ArrowItemFinder());
      this.registerModule(new ArrowFovChanger());
      this.registerModule(new AnubisPerformance());
      this.registerModule(new AnubisTunnelHelper());
      this.registerModule(new AnubisHotkeysHUD());
      this.registerModule(new GlazeHoleTunnelESP());
      this.registerModule(new GlazePistonESP());
      this.registerModule(new GlazeCoveredHoleESP());
      this.registerModule(new GlazeInvisESP());
      this.registerModule(new GlazeDrownedTridentESP());
      this.registerModule(new SeedChunkFinder());
      this.registerModule(new AspectRatio());
      this.registerModule(new BlockESP());
      this.registerModule(new BlockNotifier());
      this.registerModule(new BlockOutline());
      this.registerModule(new Crosshair());
      this.registerModule(new FreeLook());
      this.registerModule(new Fullbright());
      this.registerModule(new HUD());
      this.registerModule(new InventoryHUD());
      this.registerModule(new JumpCircles());
      this.registerModule(new MobESP());
      this.registerModule(new NameTags());
      this.registerModule(new OreSim());
      this.registerModule(new PearlTrajectory());
      this.registerModule(new PlayerESP());
      this.registerModule(new RealHitBox());
      this.registerModule(new MusicHUD());
      this.registerModule(new StorageESP());
      this.registerModule(new SwingSpeed());
      this.registerModule(new TargetHUD());
      this.registerModule(new ClickGUI());
      this.registerModule(new ChatMacro());
      this.registerModule(new DiscordPresence());
      this.registerModule(new FriendsModule());
      this.registerModule(new Proxy());
      this.registerModule(new Radio());
      this.eventBus.register(this.moduleManager);
      this.eventBus.register(new AttackHolder());
      this.eventBus.register(new ShutdownHook());
      this.eventBus.register(this);

      for (Module module : this.moduleManager.getModules()) {
         KeybindSetting bind = new KeybindSetting(96, module.getKeybind(), true);
         bind.onChanged(() -> onKeybindChanged(module, bind));
         module.addSetting(bind);
      }

      this.mailBox = new MailBox();
      this.mailBox.requestMessages();
      this.configService = new ConfigService();
      this.configService.requestConfigs();
      this.openedFromInventory = false;
      minecraftClient.execute(() -> this.createClickGui());
      minecraftClient.execute(() -> initRendering());
      List<String> names = new ArrayList<>();

      for (ModuleCategory value : ModuleCategory.values()) {
         names.add(value.iconName);
      }

      for (String category : AssetManifest.ICON_NAMES) {
         names.add(category);
      }

      names.add("search");
      names.add("magnifying-glass");
      names.add("configs");
      names.add("friend");
      names.add("mail");
      names.add("shield");
      names.add("plus");
      names.add("minus");
      names.add("logo");
      SvgIconBaker.preload(names.toArray(new String[0]));
   }

   private void registerModule(Module module) {
      this.moduleManager.register(module);
   }

   private static void initRendering() {
      FullscreenQuad.init();
      FontManager.init();
      Renderer2D.init();
   }

   @Subscribe
   public void onWorldJoin(WorldJoinEvent event) {
      if (this.moduleManager != null && this.eventBus != null) {
         for (Module module : this.moduleManager.getModules()) {
            if (module.isEnabled() && !(module instanceof ClickGUI)) {
               this.eventBus.register(module);

               try {
                  module.onEnable();
               } catch (Throwable var5) {
               }
            }
         }
      }
   }

   private void createClickGui() {
      ClickGUI clickGui = (ClickGUI)this.moduleManager.getModule(ClickGUI.class);
      clickGui.applyLayout();
      this.clickGuiScreen = new ClickGuiScreen();
   }

   private static void onKeybindChanged(Module module, KeybindSetting bind) {
      int keyCode = bind.getKey();
      module.setKeybind(keyCode);
   }
}
