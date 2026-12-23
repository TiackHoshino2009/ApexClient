package dev.ApexClient.gui.vip;

import dev.ApexClient.KryptonClient;
import dev.ApexClient.animation.Animations;
import dev.ApexClient.gui.ClickGuiScreen;
import dev.ApexClient.gui.ConfigScreen;
import dev.ApexClient.gui.GuiRenderer;
import dev.ApexClient.gui.GuiScale;
import dev.ApexClient.gui.Theme;
import dev.ApexClient.gui.ThemePalette;
import dev.ApexClient.gui.popup.FriendsScreen;
import dev.ApexClient.gui.popup.MailScreen;
import dev.ApexClient.gui.popup.ProxySettingsScreen;
import dev.ApexClient.gui.widget.TextField;
import dev.ApexClient.gui.widget.ToggleSwitch;
import dev.ApexClient.mail.MailService;
import dev.ApexClient.module.Module;
import dev.ApexClient.module.ModuleCategory;
import dev.ApexClient.module.ModuleManager;
import dev.ApexClient.module.impl.AnubisPerformance;
import dev.ApexClient.module.impl.BaseRadar;
import dev.ApexClient.module.impl.ClickGUI;
import dev.ApexClient.module.impl.Proxy;
import dev.ApexClient.module.impl.RaidAssist;
import dev.ApexClient.module.impl.RegionMapModule;
import dev.ApexClient.module.impl.SusChunkLeakestan;
import dev.ApexClient.module.impl.SusChunkV3;
import dev.ApexClient.render.color.Color;
import dev.ApexClient.util.ColorUtil;
import dev.ApexClient.util.KeyUtils;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.network.PlayerListEntry;
import org.lwjgl.glfw.GLFW;

public class VipMenuView {
   private static final Color VIP_GOLD = new Color(255, 202, 82, 255);
   private static final Color VIP_GOLD_BG = new Color(255, 202, 82, 34);
   private static final Color VIP_GOLD_BORDER = new Color(255, 202, 82, 110);
   private static final Color CARD_BORDER_IDLE = new Color(255, 255, 255, 20);
   private static final Color SIDEBAR_DIVIDER = new Color(255, 255, 255, 18);
   private static final Color ONLINE_GREEN = new Color(56, 214, 128, 255);
   private static final ThemePalette[] HUB_THEMES = new ThemePalette[]{
      ThemePalette.OBSIDIAN, ThemePalette.ROYAL_GOLD, ThemePalette.CYBER_NAVY, ThemePalette.TOKYONIGHT, ThemePalette.CATPPUCCIN, ThemePalette.DRACULA
   };
   private final ClickGuiScreen screen;
   private final TextField searchField;
   private final VipInspectorPanel inspector;
   private final Map<Module, Float> cardHoverMap = new IdentityHashMap<>();
   private final Map<Module, Float> cardEnableMap = new IdentityHashMap<>();
   private boolean hubActive = true;
   private ModuleCategory activeCategory = ModuleCategory.COMBAT;
   private boolean activeOnly = false;
   private double windowX;
   private double windowY;
   private int windowWidth;
   private int windowHeight;
   private boolean positionInitialized = false;
   private boolean draggingWindow = false;
   private double dragOffsetX;
   private double dragOffsetY;
   private double gridScroll = 0.0;
   private double targetGridScroll = 0.0;
   private double hubScroll = 0.0;
   private double targetHubScroll = 0.0;
   private double openProgress = 0.0;
   private float sidebarIndicatorY = -1.0F;
   private long savedBannerUntil = 0L;
   private final int[] hubTabBounds = new int[4];
   private final int[] configsBounds = new int[4];
   private final int[] mailboxBounds = new int[4];
   private final int[] friendsBounds = new int[4];
   private final int[] searchBounds = new int[4];
   private final int[] clearSearchBounds = new int[4];
   private final int[] filterBounds = new int[4];
   private final int[] themeBounds = new int[4];
   private final int[] inspectorCloseBounds = new int[4];
   private final int[] inspectorToggleBounds = new int[4];
   private final int[] hubSaveBounds = new int[4];
   private final int[] hubConfigsBounds = new int[4];
   private final int[] hubDisableAllBounds = new int[4];
   private final int[][] hubQuickCardBounds = new int[6][4];
   private final int[][] hubThemeChipBounds = new int[HUB_THEMES.length][4];
   private int sidebarWidth = 178;
   private int headerHeight = 52;
   private int gridX;
   private int gridY;
   private int gridWidth;
   private int gridHeight;

   public VipMenuView(ClickGuiScreen screen) {
      this.screen = screen;
      this.searchField = new TextField("", 120);
      this.searchField.setFocused(false);
      this.searchField.setPlaceholder("Search modules...");
      this.searchField.setListener(() -> this.targetGridScroll = 0.0);
      this.inspector = new VipInspectorPanel(screen);
   }

   public void reset() {
      this.openProgress = 0.0;
      this.draggingWindow = false;
      this.searchField.setFocused(false);
      this.inspector.reset();
   }

   public void render(GuiRenderer renderer, int mouseX, int mouseY, float delta) {
      this.openProgress = Animations.approach(this.openProgress, 1.0, 0.18);
      if (this.openProgress > 0.995) {
         this.openProgress = 1.0;
      }

      int screenWidth = GuiScale.screenWidth();
      int screenHeight = GuiScale.screenHeight();
      this.windowWidth = Math.max(480, Math.min(880, screenWidth - 36));
      this.windowHeight = Math.max(340, Math.min(545, screenHeight - 32));
      this.sidebarWidth = Math.min(182, Math.max(146, (int)(this.windowWidth * 0.22)));
      if (!this.positionInitialized) {
         this.windowX = (screenWidth - this.windowWidth) / 2.0;
         this.windowY = (screenHeight - this.windowHeight) / 2.0;
         this.positionInitialized = true;
      }

      this.windowX = Math.max(8.0, Math.min(this.windowX, Math.max(8.0, screenWidth - this.windowWidth - 8.0)));
      this.windowY = Math.max(8.0, Math.min(this.windowY, Math.max(8.0, screenHeight - this.windowHeight - 8.0)));
      double slideOffset = (1.0 - this.openProgress) * 14.0;
      int x = (int)Math.round(this.windowX);
      int y = (int)Math.round(this.windowY + slideOffset);
      int w = this.windowWidth;
      int h = this.windowHeight;
      double radius = Math.max(8.0, ClickGUI.roundness.getValue() + 4.0);
      renderer.pushAlphaStack(Math.max(0.05, this.openProgress));

      try {
         this.renderWindowFrame(renderer, x, y, w, h, radius);
         this.renderSidebar(renderer, x, y, h, radius, mouseX, mouseY);
         int contentX = x + this.sidebarWidth;
         int contentW = w - this.sidebarWidth;
         this.renderTopHeader(renderer, contentX, y, contentW, mouseX, mouseY);
         this.renderBody(renderer, contentX, y + this.headerHeight, contentW, h - this.headerHeight, mouseX, mouseY, delta);
      } finally {
         renderer.popAlphaStack();
      }
   }

   private void renderWindowFrame(GuiRenderer renderer, int x, int y, int w, int h, double radius) {
      int alpha = ClickGUI.windowAlpha.getInt();
      Color windowColor = ClickGUI.blur.isValue()
         ? new Color(Theme.window().r, Theme.window().g, Theme.window().b, Math.max(145, alpha))
         : new Color(Theme.window().r, Theme.window().g, Theme.window().b, Math.max(215, alpha));
      double opacity = ClickGUI.blur.isValue() && alpha > 0 ? 1.0 : Math.max(0.84, alpha / 255.0);
      renderer.drawGlassPanel(x, y, x + w, y + h, radius, windowColor, opacity);
      Color accentGlow = Theme.accent(70);
      renderer.drawRoundedOutline(accentGlow, x, y, x + w, y + h, radius, 1.3);
      renderer.drawRoundedOutline(Theme.GLASS_EDGE, x + 1.0, y + 1.0, x + w - 1.0, y + h - 1.0, Math.max(2.0, radius - 1.0), 1.0);
      renderer.drawGradientRoundedRect(Theme.accent(230), Theme.accent(30), x + radius, y + 1.0, x + w - radius, y + 3.0, 1.0, 1.0, 1.0, 1.0);
   }

   private void renderSidebar(GuiRenderer renderer, int x, int y, int h, double radius, int mouseX, int mouseY) {
      Color sidebarBg = new Color(8, 9, 13, 125);
      renderer.fillRoundedRect(sidebarBg, x + 1.0, y + 1.0, x + this.sidebarWidth, y + h - 1.0, radius, 0.0, radius, 0.0);
      renderer.fillBox(x + this.sidebarWidth - 1.0, y + 12.0, x + this.sidebarWidth, y + h - 12.0, SIDEBAR_DIVIDER);
      int brandX = x + 14;
      int brandY = y + 14;
      renderer.drawGradientRoundedRect(Theme.accent(235), Theme.accent(125), brandX, brandY, brandX + 28.0, brandY + 28.0, 7.0, 7.0, 7.0, 7.0);
      renderer.drawIcon("client", brandX + 5.0, brandY + 5.0, 18.0, Color.WHITE);
      renderer.drawText("ApexClient", brandX + 35.0, brandY + 1.0, Theme.TEXT, 1.0);
      int badgeX = brandX + 35;
      int badgeY = brandY + 17;
      renderer.fillRoundedRect(VIP_GOLD_BG, badgeX, badgeY, badgeX + 58.0, badgeY + 13.0, 4.0);
      renderer.drawRoundedOutline(VIP_GOLD_BORDER, badgeX, badgeY, badgeX + 58.0, badgeY + 13.0, 4.0, 0.8);
      renderer.drawText("REL 0.01", badgeX + 6.0, renderer.centerTextY(badgeY, 13.0, 0.7), VIP_GOLD, 0.7);
      renderer.fillBox(x + 14.0, y + 54.0, x + this.sidebarWidth - 14.0, y + 55.0, SIDEBAR_DIVIDER);
      int catStartY = y + 60;
      int catHeight = 25;
      int catGap = 3;
      boolean searching = !this.searchField.getText().isEmpty();
      int hubY = catStartY;
      int itemX = x + 12;
      int itemW = this.sidebarWidth - 22;
      setBounds(this.hubTabBounds, itemX, hubY, itemW, catHeight);
      boolean hubSelected = this.hubActive && !searching;
      boolean hubHovered = isInside(mouseX, mouseY, itemX, hubY, itemW, catHeight);
      int activeSlot = hubSelected ? 0 : this.activeCategory.ordinal() + 1;
      float targetIndY = catStartY + activeSlot * (catHeight + catGap);
      if (this.sidebarIndicatorY < 0.0F) {
         this.sidebarIndicatorY = targetIndY;
      } else {
         this.sidebarIndicatorY = (float)Animations.approach(this.sidebarIndicatorY, targetIndY, 0.22);
      }

      renderer.fillRoundedRect(Theme.accent(255), x + 6.0, this.sidebarIndicatorY + 6.0, x + 9.0, this.sidebarIndicatorY + catHeight - 6.0, 1.5);
      if (hubSelected) {
         renderer.drawGradientRoundedRect(Theme.accent(55), Theme.accent(14), itemX, hubY, itemX + itemW, hubY + catHeight, 6.0, 6.0, 6.0, 6.0);
         renderer.drawRoundedOutline(Theme.accent(95), itemX, hubY, itemX + itemW, hubY + catHeight, 6.0, 0.8);
      } else if (hubHovered) {
         renderer.fillRoundedRect(new Color(255, 255, 255, 16), itemX, hubY, itemX + itemW, hubY + catHeight, 6.0);
      }

      renderer.drawIcon("client", itemX + 9.0, hubY + (catHeight - 14.0) / 2.0, 14.0, hubSelected ? VIP_GOLD : Theme.TEXT_SECONDARY);
      renderer.drawText("Apex Hub", itemX + 30.0, renderer.centerTextY(hubY, catHeight, 0.9), hubSelected ? Theme.TEXT : Theme.TEXT_SECONDARY, 0.9);
      ModuleCategory[] categories = ModuleCategory.values();

      for (int i = 0; i < categories.length; i++) {
         ModuleCategory cat = categories[i];
         int itemY = catStartY + (i + 1) * (catHeight + catGap);
         boolean active = !this.hubActive && cat == this.activeCategory && !searching;
         boolean hovered = isInside(mouseX, mouseY, itemX, itemY, itemW, catHeight);
         if (active) {
            renderer.drawGradientRoundedRect(Theme.accent(48), Theme.accent(12), itemX, itemY, itemX + itemW, itemY + catHeight, 6.0, 6.0, 6.0, 6.0);
            renderer.drawRoundedOutline(Theme.accent(75), itemX, itemY, itemX + itemW, itemY + catHeight, 6.0, 0.8);
         } else if (hovered) {
            renderer.fillRoundedRect(new Color(255, 255, 255, 16), itemX, itemY, itemX + itemW, itemY + catHeight, 6.0);
         }

         Color iconColor = active ? Theme.accent() : (hovered ? Theme.TEXT : Theme.TEXT_SECONDARY);
         Color textColor = active ? Theme.TEXT : (hovered ? Theme.TEXT : Theme.TEXT_SECONDARY);
         renderer.drawIcon(cat.iconName, itemX + 9.0, itemY + (catHeight - 14.0) / 2.0, 14.0, iconColor);
         renderer.drawText(cat.displayName, itemX + 30.0, renderer.centerTextY(itemY, catHeight, 0.9), textColor, 0.9);
         int enabledCount = this.countEnabled(cat);
         if (enabledCount > 0) {
            String countStr = String.valueOf(enabledCount);
            double cw = renderer.textWidth(countStr, 0.74) + 10.0;
            double cx = itemX + itemW - cw - 6.0;
            double cy = itemY + (catHeight - 15.0) / 2.0;
            renderer.fillRoundedRect(Theme.accent(active ? 190 : 75), cx, cy, cx + cw, cy + 15.0, 7.5);
            renderer.drawText(countStr, cx + 5.0, renderer.centerTextY(cy, 15.0, 0.74), Color.WHITE, 0.74);
         }
      }

      int btnH = 25;
      int btnGap = 5;
      int footerBottom = y + h - 12;
      int friendsY = footerBottom - btnH;
      int mailY = friendsY - btnH - btnGap;
      int configsY = mailY - btnH - btnGap;
      int btnX = x + 12;
      int btnW = this.sidebarWidth - 24;
      renderer.fillBox(x + 14.0, configsY - 8.0, x + this.sidebarWidth - 14.0, configsY - 7.0, SIDEBAR_DIVIDER);
      setBounds(this.configsBounds, btnX, configsY, btnW, btnH);
      setBounds(this.mailboxBounds, btnX, mailY, btnW, btnH);
      setBounds(this.friendsBounds, btnX, friendsY, btnW, btnH);
      MailService mailService = KryptonClient.kryptonClient.getMailBox();
      int unread = mailService != null ? mailService.getUnreadCount() : 0;
      this.renderSidebarAction(renderer, this.configsBounds, "Configs", "configs", mouseX, mouseY, false);
      this.renderSidebarAction(renderer, this.mailboxBounds, unread > 0 ? "Mailbox (" + unread + ")" : "Mailbox", "mail", mouseX, mouseY, unread > 0);
      this.renderSidebarAction(renderer, this.friendsBounds, "Friends", "friend", mouseX, mouseY, false);
   }

   private void renderSidebarAction(GuiRenderer renderer, int[] bounds, String label, String icon, int mouseX, int mouseY, boolean badge) {
      int bx = bounds[0];
      int by = bounds[1];
      int bw = bounds[2];
      int bh = bounds[3];
      boolean hovered = isInside(mouseX, mouseY, bx, by, bw, bh);
      Color bg = hovered ? Theme.surfaceRaised() : new Color(255, 255, 255, 10);
      renderer.fillRoundedRect(bg, bx, by, bx + bw, by + bh, 6.0);
      if (hovered) {
         renderer.drawRoundedOutline(Theme.accent(90), bx, by, bx + bw, by + bh, 6.0, 0.8);
      }

      Color fg = hovered ? Theme.accent() : Theme.TEXT_SECONDARY;
      renderer.drawIcon(icon, bx + 8.0, by + (bh - 14.0) / 2.0, 14.0, fg);
      renderer.drawText(label, bx + 28.0, renderer.centerTextY(by, bh, 0.85), hovered ? Theme.TEXT : Theme.TEXT_SECONDARY, 0.85);
      if (badge) {
         renderer.drawGlassCircle(Theme.accent(), bx + bw - 9.0, by + bh / 2.0, 3.0);
      }
   }

   private void renderTopHeader(GuiRenderer renderer, int x, int y, int w, int mouseX, int mouseY) {
      renderer.fillBox(x + 12.0, y + this.headerHeight - 1.0, x + w - 12.0, y + this.headerHeight, SIDEBAR_DIVIDER);
      String query = this.searchField.getText();
      boolean searching = !query.isEmpty();
      String title;
      String subtitle;
      if (searching) {
         List<Module> modules = this.getFilteredModules();
         title = "Search Results";
         subtitle = modules.size() + " matching modules";
      } else if (this.hubActive) {
         title = "ApexClient Hub";
         subtitle = "Release 0.01  •  VIP Command Center";
      } else {
         List<Module> modules = this.getFilteredModules();
         int activeInView = 0;

         for (Module m : modules) {
            if (m.isEnabled()) {
               activeInView++;
            }
         }

         title = this.activeCategory.displayName;
         subtitle = modules.size() + " modules  •  " + activeInView + " active";
      }

      renderer.drawText(title, x + 16.0, y + 11.0, Theme.TEXT, 1.06);
      renderer.drawText(subtitle, x + 16.0, y + 29.0, Theme.TEXT_MUTED, 0.78);
      int searchW = Math.min(200, Math.max(120, (int)(w * 0.34)));
      int searchH = 26;
      int searchX = x + w - searchW - 14;
      int searchY = y + (this.headerHeight - searchH) / 2;
      setBounds(this.searchBounds, searchX, searchY, searchW, searchH);
      String filterLabel = this.activeOnly ? "Active" : "All";
      int filterW = (int)Math.ceil(renderer.textWidth(filterLabel, 0.82)) + 18;
      int filterX = searchX - filterW - 8;
      int filterY = searchY;
      setBounds(this.filterBounds, filterX, filterY, filterW, searchH);
      String themeName = formatThemeName(ClickGUI.theme.getValue());
      int themeW = Math.min(115, (int)Math.ceil(renderer.textWidth(themeName, 0.8)) + 18);
      int themeX = filterX - themeW - 6;
      int themeY = searchY;
      setBounds(this.themeBounds, themeX, themeY, themeW, searchH);
      if (themeX > x + 145) {
         boolean themeHovered = isInside(mouseX, mouseY, themeX, themeY, themeW, searchH);
         renderer.fillRoundedRect(themeHovered ? Theme.surfaceRaised() : Theme.field(), themeX, themeY, themeX + themeW, themeY + searchH, 6.0);
         renderer.drawRoundedOutline(themeHovered ? Theme.accent(120) : CARD_BORDER_IDLE, themeX, themeY, themeX + themeW, themeY + searchH, 6.0, 0.8);
         String trimmedTheme = renderer.trimText(themeName, themeW - 12.0);
         double tw = renderer.textWidth(trimmedTheme, 0.8);
         renderer.drawText(trimmedTheme, themeX + (themeW - tw) / 2.0, renderer.centerTextY(themeY, searchH, 0.8), Theme.TEXT_SECONDARY, 0.8);
         if (themeHovered) {
            this.screen.showTooltip("Click to cycle VIP theme", mouseX + 16, mouseY + 16);
         }
      } else {
         setBounds(this.themeBounds, 0, 0, 0, 0);
      }

      if (!this.hubActive && filterX > x + 135) {
         boolean filterHovered = isInside(mouseX, mouseY, filterX, filterY, filterW, searchH);
         Color filterBg = this.activeOnly ? Theme.accent(55) : (filterHovered ? Theme.surfaceRaised() : Theme.field());
         renderer.fillRoundedRect(filterBg, filterX, filterY, filterX + filterW, filterY + searchH, 6.0);
         renderer.drawRoundedOutline(this.activeOnly ? Theme.accent(160) : CARD_BORDER_IDLE, filterX, filterY, filterX + filterW, filterY + searchH, 6.0, 0.8);
         double fw = renderer.textWidth(filterLabel, 0.82);
         renderer.drawText(
            filterLabel,
            filterX + (filterW - fw) / 2.0,
            renderer.centerTextY(filterY, searchH, 0.82),
            this.activeOnly ? Theme.TEXT : Theme.TEXT_SECONDARY,
            0.82
         );
      } else {
         setBounds(this.filterBounds, 0, 0, 0, 0);
      }

      boolean searchFocused = this.searchField.isFocused();
      Color searchBg = searchFocused ? Theme.fieldHovered() : Theme.field();
      renderer.fillRoundedRect(searchBg, searchX, searchY, searchX + searchW, searchY + searchH, 7.0);
      renderer.drawRoundedOutline(searchFocused ? Theme.accent(150) : CARD_BORDER_IDLE, searchX, searchY, searchX + searchW, searchY + searchH, 7.0, 1.0);
      renderer.drawIcon("magnifying-glass", searchX + 8.0, searchY + (searchH - 13.0) / 2.0, 13.0, searchFocused ? Theme.accent() : Theme.TEXT_MUTED);
      int clearReserve = query.isEmpty() ? 8 : 24;
      this.searchField.renderText(renderer, searchX + 26.0, renderer.centerTextY(searchY, searchH), searchW - 26.0 - clearReserve);
      if (!query.isEmpty()) {
         int cx = searchX + searchW - 20;
         int cy = searchY + 4;
         int cs = searchH - 8;
         setBounds(this.clearSearchBounds, cx, cy, cs, cs);
         boolean clearHover = isInside(mouseX, mouseY, cx, cy, cs, cs);
         Color cross = clearHover ? new Color(255, 110, 110) : Theme.TEXT_MUTED;
         double midX = cx + cs / 2.0;
         double midY = cy + cs / 2.0;
         renderer.drawLine(midX - 3.5, midY - 3.5, midX + 3.5, midY + 3.5, cross);
         renderer.drawLine(midX - 3.5, midY + 3.5, midX + 3.5, midY - 3.5, cross);
      } else {
         setBounds(this.clearSearchBounds, 0, 0, 0, 0);
      }
   }

   private void renderBody(GuiRenderer renderer, int x, int y, int w, int h, int mouseX, int mouseY, float delta) {
      boolean hasInspector = this.inspector.hasModule();
      int inspectorW = hasInspector ? Math.min(310, Math.max(220, (int)(w * 0.46))) : 0;
      int gridAreaW = hasInspector ? w - inspectorW - 1 : w;
      this.gridX = x + 12;
      this.gridY = y + 10;
      this.gridWidth = Math.max(180, gridAreaW - 24);
      this.gridHeight = Math.max(40, h - 20);
      if (this.hubActive && this.searchField.getText().isEmpty()) {
         this.renderHubView(renderer, this.gridX, this.gridY, this.gridWidth, this.gridHeight, mouseX, mouseY);
      } else {
         this.renderModuleGrid(renderer, hasInspector, mouseX, mouseY);
      }

      if (hasInspector) {
         int inspX = x + gridAreaW;
         renderer.fillBox(inspX, y + 10.0, inspX + 1.0, y + h - 10.0, SIDEBAR_DIVIDER);
         this.renderInspectorPane(renderer, inspX + 1, y, inspectorW, h, mouseX, mouseY, delta);
      }
   }

   private void renderHubView(GuiRenderer renderer, int x, int y, int w, int h, int mouseX, int mouseY) {
      int totalHubH = 382;
      double maxScroll = Math.max(0.0, totalHubH - h);
      this.targetHubScroll = Math.max(0.0, Math.min(maxScroll, this.targetHubScroll));
      this.hubScroll = Animations.approach(this.hubScroll, this.targetHubScroll, 0.18);
      boolean insideHub = isInside(mouseX, mouseY, x, y, w, h);
      int effMouseX = insideHub ? mouseX : -10000;
      int effMouseY = insideHub ? mouseY : -10000;
      renderer.pushScissorRectangle(x, y, w, h);

      try {
         int curY = (int)Math.round(y - this.hubScroll);
         int heroH = 88;
         float pulse = (float)(0.5 + 0.5 * Math.sin(System.currentTimeMillis() / 900.0));
         renderer.drawGradientRoundedRect(
            Theme.accent(55 + (int)(25.0F * pulse)), new Color(16, 18, 28, 220), x, curY, x + w, curY + heroH, 10.0, 10.0, 10.0, 10.0
         );
         renderer.drawRoundedOutline(Theme.accent(110 + (int)(50.0F * pulse)), x, curY, x + w, curY + heroH, 10.0, 1.15);
         renderer.drawText("ApexClient  •  Release 0.01", x + 16.0, curY + 14.0, Theme.TEXT, 1.16);
         String sessionInfo = getSessionLabel();
         renderer.drawGlassCircle(ONLINE_GREEN, x + 21.0, curY + 42.0, 3.5);
         renderer.drawText(renderer.trimText(sessionInfo, w - 210.0), x + 30.0, curY + 37.0, Theme.TEXT_SECONDARY, 0.84);
         String activeProfile = KryptonClient.kryptonClient.configService.getActiveConfigName();
         renderer.drawText("Active Profile: " + activeProfile + "  •  Minecraft 1.21.11", x + 16.0, curY + 58.0, Theme.TEXT_MUTED, 0.78);
         int btnW = 92;
         int btnH = 28;
         int saveX = x + w - btnW * 2 - 22;
         int saveY = curY + 16;
         setBounds(this.hubSaveBounds, saveX, saveY, btnW, btnH);
         boolean saveHover = isInside(effMouseX, effMouseY, this.hubSaveBounds);
         boolean justSaved = System.currentTimeMillis() < this.savedBannerUntil;
         Color saveBg = justSaved ? new Color(46, 160, 86, 200) : (saveHover ? Theme.accent(220) : Theme.accent(165));
         renderer.fillRoundedRect(saveBg, saveX, saveY, saveX + btnW, saveY + btnH, 7.0);
         String saveLbl = justSaved ? "Saved!" : "Save Config";
         double sw = renderer.textWidth(saveLbl, 0.82);
         renderer.drawText(saveLbl, saveX + (btnW - sw) / 2.0, renderer.centerTextY(saveY, btnH, 0.82), Color.WHITE, 0.82);
         int cfgX = saveX + btnW + 8;
         setBounds(this.hubConfigsBounds, cfgX, saveY, btnW, btnH);
         boolean cfgHover = isInside(effMouseX, effMouseY, this.hubConfigsBounds);
         renderer.fillRoundedRect(cfgHover ? Theme.surfaceRaised() : Theme.surface(), cfgX, saveY, cfgX + btnW, saveY + btnH, 7.0);
         renderer.drawRoundedOutline(CARD_BORDER_IDLE, cfgX, saveY, cfgX + btnW, saveY + btnH, 7.0, 0.8);
         String cfgLbl = "Profiles";
         double cw = renderer.textWidth(cfgLbl, 0.82);
         renderer.drawText(cfgLbl, cfgX + (btnW - cw) / 2.0, renderer.centerTextY(saveY, btnH, 0.82), Theme.TEXT, 0.82);
         curY += heroH + 12;
         int statCols = w >= 420 ? 4 : 2;
         int statGap = 8;
         int statW = (w - (statCols - 1) * statGap) / statCols;
         int statH = 58;
         ModuleManager mm = KryptonClient.kryptonClient.getModuleManager();
         int enabledCount = 0;
         int totalCount = mm.getModules().size();

         for (Module m : mm.getModules()) {
            if (m.isEnabled() && !(m instanceof ClickGUI)) {
               enabledCount++;
            }
         }

         int fps = KryptonClient.minecraftClient.getCurrentFps();
         int ping = getPingMs();
         BaseRadar radar = (BaseRadar)mm.getModule(BaseRadar.class);
         int bases = radar != null ? radar.getDetectedCount() : 0;
         String coords = getCoordsLabel();
         this.renderStatCard(
            renderer,
            x,
            curY,
            statW,
            statH,
            "ACTIVE MODULES",
            enabledCount + " / " + totalCount,
            "Click to Disable All",
            Theme.accent(),
            effMouseX,
            effMouseY,
            this.hubDisableAllBounds
         );
         this.renderStatCard(
            renderer,
            x + statW + statGap,
            curY,
            statW,
            statH,
            "PERFORMANCE",
            fps + " FPS",
            "Ping: " + (ping >= 0 ? ping + " ms" : "Local"),
            ONLINE_GREEN,
            effMouseX,
            effMouseY,
            null
         );
         int row2Y = statCols == 4 ? curY : curY + statH + statGap;
         int col2X = statCols == 4 ? x + 2 * (statW + statGap) : x;
         int col3X = statCols == 4 ? x + 3 * (statW + statGap) : x + statW + statGap;
         this.renderStatCard(renderer, col2X, row2Y, statW, statH, "BASE RADAR", bases + " Bases", coords, VIP_GOLD, effMouseX, effMouseY, null);
         this.renderStatCard(
            renderer,
            col3X,
            row2Y,
            statW,
            statH,
            "CONFIG PROFILE",
            activeProfile,
            "Auto-saves on close",
            new Color(110, 210, 255, 255),
            effMouseX,
            effMouseY,
            null
         );
         curY = row2Y + statH + 14;
         renderer.drawText("BASE & RAID COMMAND DECK", x + 2.0, curY, Theme.TEXT_SECONDARY, 0.8);
         curY += 16;
         Module[] quickModules = new Module[]{
            mm.getModule(SusChunkV3.class),
            mm.getModule(SusChunkLeakestan.class),
            mm.getModule(RegionMapModule.class),
            mm.getModule(BaseRadar.class),
            mm.getModule(RaidAssist.class),
            mm.getModule(AnubisPerformance.class)
         };
         int qCols = w >= 420 ? 3 : 2;
         int qGap = 8;
         int qW = (w - (qCols - 1) * qGap) / qCols;
         int qH = 54;

         for (int i = 0; i < quickModules.length; i++) {
            Module m = quickModules[i];
            int col = i % qCols;
            int row = i / qCols;
            int qx = x + col * (qW + qGap);
            int qy = curY + row * (qH + qGap);
            setBounds(this.hubQuickCardBounds[i], qx, qy, qW, qH);
            if (m != null) {
               this.renderQuickModuleCard(renderer, m, qx, qy, qW, qH, effMouseX, effMouseY);
            }
         }

         int qRows = (int)Math.ceil((double)quickModules.length / qCols);
         curY += qRows * qH + (qRows - 1) * qGap + 14;
         renderer.drawText("THEME STUDIO", x + 2.0, curY, Theme.TEXT_SECONDARY, 0.8);
         curY += 16;
         int chipGap = 6;
         int chipW = Math.max(68, (w - (HUB_THEMES.length - 1) * chipGap) / HUB_THEMES.length);
         int chipH = 28;

         for (int i = 0; i < HUB_THEMES.length; i++) {
            ThemePalette pal = HUB_THEMES[i];
            int cx = x + i * (chipW + chipGap);
            if (cx + chipW > x + w + 2) {
               setBounds(this.hubThemeChipBounds[i], 0, 0, 0, 0);
            } else {
               setBounds(this.hubThemeChipBounds[i], cx, curY, chipW, chipH);
               boolean active = ClickGUI.theme.getValue() == pal;
               boolean hovered = isInside(effMouseX, effMouseY, cx, curY, chipW, chipH);
               renderer.fillRoundedRect(
                  active ? Theme.accent(55) : (hovered ? Theme.surfaceRaised() : Theme.surface()), cx, curY, cx + chipW, curY + chipH, 6.0
               );
               renderer.drawRoundedOutline(active ? Theme.accent(190) : CARD_BORDER_IDLE, cx, curY, cx + chipW, curY + chipH, 6.0, active ? 1.2 : 0.8);
               String tName = renderer.trimText(formatThemeName(pal), chipW - 10.0);
               double tw = renderer.textWidth(tName, 0.76);
               renderer.drawText(tName, cx + (chipW - tw) / 2.0, renderer.centerTextY(curY, chipH, 0.76), active ? Theme.TEXT : Theme.TEXT_SECONDARY, 0.76);
            }
         }
      } finally {
         renderer.popScissorRectangle();
      }
   }

   private void renderStatCard(
      GuiRenderer renderer, int x, int y, int w, int h, String label, String value, String sub, Color accent, int mouseX, int mouseY, int[] clickBounds
   ) {
      if (clickBounds != null) {
         setBounds(clickBounds, x, y, w, h);
      }

      boolean hovered = clickBounds != null && isInside(mouseX, mouseY, x, y, w, h);
      renderer.fillRoundedRect(hovered ? Theme.surfaceRaised() : Theme.surface(), x, y, x + w, y + h, 8.0);
      renderer.drawRoundedOutline(hovered ? Theme.accent(130) : CARD_BORDER_IDLE, x, y, x + w, y + h, 8.0, 0.9);
      renderer.fillRoundedRect(accent, x + 10.0, y + 8.0, x + 28.0, y + 10.0, 1.0);
      renderer.drawText(renderer.trimText(label, w - 16.0), x + 10.0, y + 13.0, Theme.TEXT_MUTED, 0.68);
      renderer.drawText(renderer.trimText(value, w - 16.0), x + 10.0, y + 26.0, Theme.TEXT, 0.98);
      renderer.drawText(renderer.trimText(sub, w - 16.0), x + 10.0, y + 43.0, Theme.TEXT_MUTED, 0.7);
   }

   private void renderQuickModuleCard(GuiRenderer renderer, Module m, int x, int y, int w, int h, int mouseX, int mouseY) {
      boolean hovered = isInside(mouseX, mouseY, x, y, w, h);
      boolean enabled = m.isEnabled();
      renderer.fillRoundedRect(hovered ? Theme.surfaceRaised() : Theme.surface(), x, y, x + w, y + h, 8.0);
      if (enabled) {
         renderer.fillRoundedRect(Theme.accent(28), x, y, x + w, y + h, 8.0);
      }

      renderer.drawRoundedOutline(enabled ? Theme.accent(150) : CARD_BORDER_IDLE, x, y, x + w, y + h, 8.0, 1.0);
      renderer.drawText(renderer.trimText(m.getName(), w - 52.0), x + 10.0, y + 11.0, enabled ? Theme.TEXT : Theme.TEXT_SECONDARY, 0.9);
      renderer.drawText(enabled ? "ON • Right-click config" : "OFF • Click to enable", x + 10.0, y + 32.0, enabled ? Theme.accent() : Theme.TEXT_MUTED, 0.72);
      ToggleSwitch.drawSwitch(renderer, x + w - 40.0, y + 18.0, enabled ? 1.0 : 0.0, Theme.accent());
   }

   private void renderModuleGrid(GuiRenderer renderer, boolean hasInspector, int mouseX, int mouseY) {
      List<Module> modules = this.getFilteredModules();
      int cols = !hasInspector && this.gridWidth >= 430 ? 2 : 1;
      int gap = 10;
      int cardW = (this.gridWidth - (cols - 1) * gap) / cols;
      int cardH = 62;
      int rows = (int)Math.ceil((double)modules.size() / cols);
      int totalH = rows > 0 ? rows * cardH + (rows - 1) * gap : 0;
      double maxScroll = Math.max(0.0, totalH - this.gridHeight);
      this.targetGridScroll = Math.max(0.0, Math.min(maxScroll, this.targetGridScroll));
      this.gridScroll = Animations.approach(this.gridScroll, this.targetGridScroll, 0.18);
      renderer.pushScissorRectangle(this.gridX, this.gridY, this.gridWidth, this.gridHeight);

      try {
         if (modules.isEmpty()) {
            String emptyMsg = this.activeOnly ? "No active modules in this view" : "No modules match your search";
            double mw = renderer.textWidth(emptyMsg, 0.95);
            renderer.drawText(emptyMsg, this.gridX + (this.gridWidth - mw) / 2.0, this.gridY + this.gridHeight / 2.0 - 8.0, Theme.TEXT_MUTED, 0.95);
         } else {
            boolean insideGrid = isInside(mouseX, mouseY, this.gridX, this.gridY, this.gridWidth, this.gridHeight);

            for (int i = 0; i < modules.size(); i++) {
               Module module = modules.get(i);
               int col = i % cols;
               int row = i / cols;
               int cx = this.gridX + col * (cardW + gap);
               int cy = (int)Math.round(this.gridY + row * (cardH + gap) - this.gridScroll);
               if (cy + cardH >= this.gridY && cy <= this.gridY + this.gridHeight) {
                  this.renderModuleCard(renderer, module, cx, cy, cardW, cardH, insideGrid ? mouseX : -10000, insideGrid ? mouseY : -10000);
               }
            }
         }
      } finally {
         renderer.popScissorRectangle();
      }

      if (maxScroll > 1.0) {
         double trackX = this.gridX + this.gridWidth + 4.0;
         double trackH = this.gridHeight;
         double thumbH = Math.max(24.0, trackH * ((double)this.gridHeight / totalH));
         double ratio = this.gridScroll / maxScroll;
         double thumbY = this.gridY + ratio * (trackH - thumbH);
         renderer.fillRoundedRect(Theme.accent(140), trackX, thumbY, trackX + 2.5, thumbY + thumbH, 1.25);
      }
   }

   private void renderModuleCard(GuiRenderer renderer, Module module, int x, int y, int w, int h, int mouseX, int mouseY) {
      boolean hovered = isInside(mouseX, mouseY, x, y, w, h);
      boolean enabled = module.isEnabled();
      boolean selected = module == this.inspector.getInspectedModule();
      float hoverAnim = (float)Animations.approach(this.cardHoverMap.getOrDefault(module, 0.0F).floatValue(), hovered ? 1.0 : 0.0, 0.16);
      float enableAnim = (float)Animations.approach(this.cardEnableMap.getOrDefault(module, enabled ? 1.0F : 0.0F).floatValue(), enabled ? 1.0 : 0.0, 0.16);
      this.cardHoverMap.put(module, hoverAnim);
      this.cardEnableMap.put(module, enableAnim);
      Color baseBg = ColorUtil.lerp(Theme.surface(), Theme.surfaceRaised(), Math.max(hoverAnim * 0.7F, selected ? 0.85F : 0.0F));
      renderer.fillRoundedRect(baseBg, x, y, x + w, y + h, 8.0);
      if (enableAnim > 0.01F) {
         Color tint = Theme.accent((int)(26.0F * enableAnim));
         renderer.fillRoundedRect(tint, x, y, x + w, y + h, 8.0);
      }

      Color borderColor = selected ? Theme.accent(210) : (enabled ? Theme.accent(120) : (hovered ? new Color(255, 255, 255, 55) : CARD_BORDER_IDLE));
      renderer.drawRoundedOutline(borderColor, x, y, x + w, y + h, 8.0, selected ? 1.3 : 1.0);
      if (enableAnim > 0.02F) {
         renderer.fillRoundedRect(Theme.accent((int)(255.0F * enableAnim)), x + 2.0, y + 10.0, x + 5.0, y + h - 10.0, 1.5);
      }

      double switchX = ToggleSwitch.switchX(x, w);
      double switchY = y + 20.0;
      ToggleSwitch.drawSwitch(renderer, switchX, switchY, enableAnim, Theme.accent());
      int bind = module.getKeybind();
      String bindText = bind > 0 ? KeyUtils.getKeyName(bind) : "";
      double bindPillW = 0.0;
      if (!bindText.isEmpty() && !"None".equalsIgnoreCase(bindText)) {
         bindPillW = renderer.textWidth(bindText, 0.72) + 10.0;
      }

      double maxNameW = switchX - (x + 14.0) - (bindPillW > 0.0 ? bindPillW + 10.0 : 8.0);
      String name = renderer.trimText(module.getName(), Math.max(30.0, maxNameW));
      Color nameColor = enabled ? Theme.TEXT : Theme.TEXT_SECONDARY;
      renderer.drawText(name, x + 13.0, y + 12.0, nameColor, 0.96);
      if (bindPillW > 0.0) {
         double bx = x + 13.0 + renderer.textWidth(name, 0.96) + 6.0;
         double by = y + 11.0;
         renderer.fillRoundedRect(new Color(255, 255, 255, 16), bx, by, bx + bindPillW, by + 14.0, 4.0);
         renderer.drawText(bindText, bx + 5.0, renderer.centerTextY(by, 14.0, 0.72), Theme.TEXT_MUTED, 0.72);
      }

      boolean hasSettings = !module.getSettings().isEmpty() || module instanceof Proxy;
      double settingsW = hasSettings ? 58.0 : 0.0;
      String desc = module.getDescription();
      if (desc == null || desc.isEmpty()) {
         desc = "No description";
      }

      String trimmedDesc = renderer.trimText(desc, Math.max(30.0, w - 26.0 - settingsW));
      renderer.drawText(trimmedDesc, x + 13.0, y + 38.0, Theme.TEXT_MUTED, 0.78);
      if (hasSettings) {
         double sx = x + w - settingsW - 10.0;
         double sy = y + 35.0;
         double sh = 18.0;
         boolean gearHover = isInside(mouseX, mouseY, sx, sy, settingsW, sh);
         Color pillBg = selected ? Theme.accent(70) : (gearHover ? Theme.controlRaised() : Theme.control());
         renderer.fillRoundedRect(pillBg, sx, sy, sx + settingsW, sy + sh, 5.0);
         String label = module instanceof Proxy ? "Proxy" : "Config";
         double lw = renderer.textWidth(label, 0.74);
         renderer.drawText(
            label, sx + (settingsW - lw) / 2.0, renderer.centerTextY(sy, sh, 0.74), !gearHover && !selected ? Theme.TEXT_SECONDARY : Theme.TEXT, 0.74
         );
      }

      if (hovered && !this.draggingWindow) {
         String tooltip = module.getName() + "\n" + desc + (hasSettings ? "\nRight-click to configure" : "");
         this.screen.showTooltip(tooltip, mouseX + 16, mouseY + 16);
      }
   }

   private void renderInspectorPane(GuiRenderer renderer, int x, int y, int w, int h, int mouseX, int mouseY, float delta) {
      Module module = this.inspector.getInspectedModule();
      if (module != null) {
         int pad = 12;
         int headerH = 54;
         renderer.fillRoundedRect(new Color(12, 13, 18, 95), x + 6.0, y + 8.0, x + w - 10.0, y + headerH, 8.0);
         renderer.drawText(renderer.trimText(module.getName(), w - 102.0), x + pad + 4.0, y + 15.0, Theme.TEXT, 1.0);
         renderer.drawText(
            module.getModuleCategory().displayName + "  •  " + module.getSettings().size() + " options", x + pad + 4.0, y + 33.0, Theme.TEXT_MUTED, 0.76
         );
         int closeSize = 20;
         int closeX = x + w - closeSize - 16;
         int closeY = y + 16;
         setBounds(this.inspectorCloseBounds, closeX, closeY, closeSize, closeSize);
         boolean closeHover = isInside(mouseX, mouseY, closeX, closeY, closeSize, closeSize);
         renderer.fillRoundedRect(
            closeHover ? new Color(255, 85, 85, 65) : new Color(255, 255, 255, 14), closeX, closeY, closeX + closeSize, closeY + closeSize, 5.0
         );
         double midX = closeX + closeSize / 2.0;
         double midY = closeY + closeSize / 2.0;
         Color crossColor = closeHover ? new Color(255, 120, 120) : Theme.TEXT_SECONDARY;
         renderer.drawLine(midX - 3.5, midY - 3.5, midX + 3.5, midY + 3.5, crossColor);
         renderer.drawLine(midX - 3.5, midY + 3.5, midX + 3.5, midY - 3.5, crossColor);
         int togX = closeX - 40;
         int togY = closeY + 2;
         setBounds(this.inspectorToggleBounds, togX, togY, 32, 16);
         ToggleSwitch.drawSwitch(renderer, togX, togY + 8.0, module.isEnabled() ? 1.0 : 0.0, Theme.accent());
         this.inspector.renderInspector(renderer, x + 6, y + headerH + 8, w - 16, h - headerH - 18, mouseX, mouseY, delta);
      }
   }

   public boolean mouseClicked(Click click, boolean doubled) {
      double mx = click.x();
      double my = click.y();
      int button = click.button();
      if (button == 0) {
         if (isInside(mx, my, this.configsBounds)) {
            KryptonClient.minecraftClient.setScreen(new ConfigScreen(KryptonClient.kryptonClient.getConfigService()));
            return true;
         }

         if (isInside(mx, my, this.mailboxBounds)) {
            KryptonClient.minecraftClient.setScreen(new MailScreen(KryptonClient.kryptonClient.getMailBox()));
            return true;
         }

         if (isInside(mx, my, this.friendsBounds)) {
            KryptonClient.minecraftClient.setScreen(new FriendsScreen());
            return true;
         }

         if (isInside(mx, my, this.clearSearchBounds)) {
            this.searchField.clear();
            this.searchField.setFocused(true);
            return true;
         }

         if (isInside(mx, my, this.searchBounds)) {
            this.searchField.setFocused(true);
            this.searchField.mouseClicked(mx, my);
            this.searchField.setFocused(true);
            return true;
         }

         this.searchField.setFocused(false);
         if (isInside(mx, my, this.filterBounds)) {
            this.activeOnly = !this.activeOnly;
            this.targetGridScroll = 0.0;
            return true;
         }

         if (isInside(mx, my, this.themeBounds)) {
            ClickGUI.theme.next();
            return true;
         }

         if (isInside(mx, my, this.hubTabBounds)) {
            this.hubActive = true;
            if (!this.searchField.getText().isEmpty()) {
               this.searchField.clear();
            }

            return true;
         }

         int x = (int)Math.round(this.windowX);
         int y = (int)Math.round(this.windowY);
         int catStartY = y + 60;
         int catHeight = 25;
         int catGap = 3;
         ModuleCategory[] categories = ModuleCategory.values();

         for (int i = 0; i < categories.length; i++) {
            int itemX = x + 12;
            int itemY = catStartY + (i + 1) * (catHeight + catGap);
            int itemW = this.sidebarWidth - 22;
            if (isInside(mx, my, itemX, itemY, itemW, catHeight)) {
               this.hubActive = false;
               this.activeCategory = categories[i];
               if (!this.searchField.getText().isEmpty()) {
                  this.searchField.clear();
               }

               this.targetGridScroll = 0.0;
               return true;
            }
         }

         if (this.inspector.hasModule()) {
            if (isInside(mx, my, this.inspectorCloseBounds)) {
               this.inspector.setModule(null);
               return true;
            }

            if (isInside(mx, my, this.inspectorToggleBounds)) {
               this.inspector.getInspectedModule().toggle();
               return true;
            }
         }
      } else {
         this.searchField.setFocused(false);
      }

      if (this.hubActive && this.searchField.getText().isEmpty() && isInside(mx, my, this.gridX, this.gridY, this.gridWidth, this.gridHeight)) {
         if (button == 0) {
            if (isInside(mx, my, this.hubSaveBounds)) {
               KryptonClient.kryptonClient.getConfigService().saveActiveConfig();
               this.savedBannerUntil = System.currentTimeMillis() + 1800L;
               return true;
            }

            if (isInside(mx, my, this.hubConfigsBounds)) {
               KryptonClient.minecraftClient.setScreen(new ConfigScreen(KryptonClient.kryptonClient.getConfigService()));
               return true;
            }

            if (isInside(mx, my, this.hubDisableAllBounds)) {
               for (Module m : KryptonClient.kryptonClient.getModuleManager().getModules()) {
                  if (m.isEnabled() && !(m instanceof ClickGUI)) {
                     m.setEnabled(false);
                  }
               }

               return true;
            }

            for (int i = 0; i < HUB_THEMES.length; i++) {
               if (isInside(mx, my, this.hubThemeChipBounds[i])) {
                  ClickGUI.theme.setValue(HUB_THEMES[i]);
                  return true;
               }
            }
         }

         ModuleManager mm = KryptonClient.kryptonClient.getModuleManager();
         Module[] quickModules = new Module[]{
            mm.getModule(SusChunkV3.class),
            mm.getModule(SusChunkLeakestan.class),
            mm.getModule(RegionMapModule.class),
            mm.getModule(BaseRadar.class),
            mm.getModule(RaidAssist.class),
            mm.getModule(AnubisPerformance.class)
         };

         for (int i = 0; i < quickModules.length; i++) {
            Module m = quickModules[i];
            if (m != null && isInside(mx, my, this.hubQuickCardBounds[i])) {
               if (button == 1 && !m.getSettings().isEmpty()) {
                  this.inspector.setModule(this.inspector.getInspectedModule() == m ? null : m);
               } else if (button == 0) {
                  m.toggle();
               }

               return true;
            }
         }
      } else if (isInside(mx, my, this.gridX, this.gridY, this.gridWidth, this.gridHeight)) {
         List<Module> modules = this.getFilteredModules();
         boolean hasInspector = this.inspector.hasModule();
         int cols = !hasInspector && this.gridWidth >= 430 ? 2 : 1;
         int gap = 10;
         int cardW = (this.gridWidth - (cols - 1) * gap) / cols;
         int cardH = 62;

         for (int i = 0; i < modules.size(); i++) {
            int col = i % cols;
            int row = i / cols;
            int cx = this.gridX + col * (cardW + gap);
            int cy = (int)Math.round(this.gridY + row * (cardH + gap) - this.gridScroll);
            if (isInside(mx, my, cx, cy, cardW, cardH)) {
               Module module = modules.get(i);
               boolean hasSettings = !module.getSettings().isEmpty() || module instanceof Proxy;
               if (button == 1 || button == 0 && hasSettings && isInside(mx, my, cx + cardW - 68, cy + 35, 58.0, 18.0)) {
                  if (module instanceof Proxy proxy) {
                     KryptonClient.minecraftClient.setScreen(new ProxySettingsScreen(proxy, KryptonClient.minecraftClient.currentScreen));
                  } else if (!module.getSettings().isEmpty()) {
                     this.inspector.setModule(this.inspector.getInspectedModule() == module ? null : module);
                  }

                  return true;
               }

               if (button == 0) {
                  module.toggle();
                  return true;
               }
            }
         }
      }

      if (this.inspector.hasModule() && this.inspector.isInsideViewport(mx, my)) {
         this.inspector.mouseClicked(click, doubled);
         return true;
      } else {
         int x = (int)Math.round(this.windowX);
         int y = (int)Math.round(this.windowY);
         if (button == 0 && isInside(mx, my, x, y, this.windowWidth, this.headerHeight)) {
            this.draggingWindow = true;
            this.dragOffsetX = mx - this.windowX;
            this.dragOffsetY = my - this.windowY;
            return true;
         } else {
            return isInside(mx, my, x, y, this.windowWidth, this.windowHeight);
         }
      }
   }

   public void mouseDragged(Click click, double deltaX, double deltaY) {
      if (this.draggingWindow) {
         this.windowX = click.x() - this.dragOffsetX;
         this.windowY = click.y() - this.dragOffsetY;
      } else {
         if (this.inspector.hasModule()) {
            this.inspector.mouseDragged(click, deltaX, deltaY);
         }
      }
   }

   public void mouseReleased(Click click) {
      if (click.button() == 0) {
         this.draggingWindow = false;
      }

      if (this.inspector.hasModule()) {
         this.inspector.mouseReleased(click);
      }
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double verticalAmount) {
      if (this.inspector.handleScroll(mouseX, mouseY, verticalAmount)) {
         return true;
      }

      if (!isInside(mouseX, mouseY, this.gridX, this.gridY, this.gridWidth, this.gridHeight)) {
         return false;
      }

      if (this.hubActive && this.searchField.getText().isEmpty()) {
         this.targetHubScroll -= verticalAmount * 30.0;
      } else {
         this.targetGridScroll -= verticalAmount * 30.0;
      }

      return true;
   }

   public boolean keyPressed(KeyInput input) {
      if (this.inspector.forwardKey(input)) {
         return true;
      }

      int key = input.getKeycode();
      long window = KryptonClient.minecraftClient.getWindow().getHandle();
      boolean ctrl = GLFW.glfwGetKey(window, 341) == 1 || GLFW.glfwGetKey(window, 345) == 1;
      if (ctrl && key == 70) {
         this.searchField.setFocused(true);
         return true;
      }

      if (key == 256) {
         if (!this.searchField.getText().isEmpty()) {
            this.searchField.clear();
            this.searchField.setFocused(false);
            return true;
         } else if (this.inspector.hasModule()) {
            this.inspector.setModule(null);
            return true;
         } else {
            return false;
         }
      } else if (this.searchField.isFocused()) {
         this.searchField.keyPressed(input);
         return true;
      } else {
         this.inspector.keyPressed(input);
         return false;
      }
   }

   public boolean charTyped(CharInput input) {
      if (!this.searchField.isFocused()) {
         return false;
      }

      int codepoint = input.codepoint();
      if (!Character.isLetterOrDigit(codepoint) && codepoint != 32 && codepoint != 45 && codepoint != 95) {
         return false;
      }

      this.searchField.charTyped(input);
      return true;
   }

   public boolean forwardMouseButton(int button) {
      return this.inspector.forwardMouseButton(button);
   }

   private List<Module> getFilteredModules() {
      String query = this.searchField.getText().toLowerCase(Locale.ROOT).replace(" ", "");
      List<Module> source = query.isEmpty()
         ? KryptonClient.kryptonClient.getModuleManager().getModulesInCategory(this.activeCategory)
         : KryptonClient.kryptonClient.getModuleManager().getModules();
      List<Module> result = new ArrayList<>();

      for (Module m : source) {
         if (!this.activeOnly || m.isEnabled()) {
            if (!query.isEmpty()) {
               String normalized = m.getName().toLowerCase(Locale.ROOT).replace(" ", "");
               if (!normalized.contains(query)) {
                  continue;
               }
            }

            result.add(m);
         }
      }

      return result;
   }

   private int countEnabled(ModuleCategory category) {
      int count = 0;

      for (Module m : KryptonClient.kryptonClient.getModuleManager().getModulesInCategory(category)) {
         if (m.isEnabled()) {
            count++;
         }
      }

      return count;
   }

   private static String getSessionLabel() {
      MinecraftClient mc = KryptonClient.minecraftClient;
      if (mc.getCurrentServerEntry() != null) {
         return "Online  •  " + mc.getCurrentServerEntry().address;
      } else {
         return mc.isIntegratedServerRunning() ? "Singleplayer World" : "In Menus";
      }
   }

   private static int getPingMs() {
      MinecraftClient mc = KryptonClient.minecraftClient;
      if (mc.player != null && mc.getNetworkHandler() != null) {
         PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
         return entry != null ? entry.getLatency() : -1;
      } else {
         return -1;
      }
   }

   private static String getCoordsLabel() {
      MinecraftClient mc = KryptonClient.minecraftClient;
      return mc.player == null ? "XYZ: --" : (int)mc.player.getX() + ", " + (int)mc.player.getY() + ", " + (int)mc.player.getZ();
   }

   private static String formatThemeName(ThemePalette palette) {
      return switch (palette) {
         case OBSIDIAN -> "Obsidian";
         case ROYAL_GOLD -> "Royal Gold";
         case CYBER_NAVY -> "Cyber Navy";
         case TOKYONIGHT -> "Tokyo Night";
         case ONEDARK -> "One Dark";
         case ROSEPINE -> "Rose Pine";
         default -> {
            String lower = palette.name().toLowerCase(Locale.ROOT);
            yield Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
         }
      };
   }

   private static void setBounds(int[] bounds, int x, int y, int w, int h) {
      bounds[0] = x;
      bounds[1] = y;
      bounds[2] = w;
      bounds[3] = h;
   }

   private static boolean isInside(double mx, double my, int[] b) {
      return b[2] > 0 && b[3] > 0 && isInside(mx, my, b[0], b[1], b[2], b[3]);
   }

   private static boolean isInside(double mx, double my, double x, double y, double w, double h) {
      return mx >= x && mx < x + w && my >= y && my < y + h;
   }
}
