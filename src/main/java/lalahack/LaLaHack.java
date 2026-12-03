package lalahack;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import lalahack.core.client.ConfigManager;
import lalahack.core.client.LhCommandManager;
import lalahack.core.client.LhFontManager;
import lalahack.core.client.ModuleManager;
import lalahack.core.game.FriendManager;
import lalahack.core.game.HoleManager;
import lalahack.core.game.ItemSwitchManager;
import lalahack.core.game.PlayerStateManager;
import lalahack.core.game.RotationManager;
import lalahack.core.game.TimerMultiplierManager;
import lalahack.core.game.YegouListManager;
import lalahack.core.render.RenderShaderManager;
import lalahack.core.render.ShaderManager;
import lalahack.mod.commands.game.HoPrcCommand;
import lalahack.mod.gui.clickgui.ClickGuiScreen;
import lalahack.mod.gui.hud.FpsTracker;
import lalahack.mod.gui.hud.SpeedTracker;
import lalahack.mod.gui.hud.TpsTracker;
import lalahack.util.entity.combat.CombatStats;
import lalahack.util.gui.TextFormatter;
import lalahack.util.render.cache.ThemeColor;
public class LaLaHack implements ModInitializer, ClientModInitializer {
   public static float timerMultiplier = 1.0F;
   public static final Logger LOGGER = LogManager.getLogger("OyVey");
   public static FpsTracker fpsTracker;
   public static ThemeColor themeColor;
   public static RotationManager rotationManager;
   public static TimerMultiplierManager timerManager;
   public static ItemSwitchManager itemSwitchManager;
   public static PlayerStateManager playerStateManager;
   public static HoleManager holeManager;
   public static TpsTracker tpsTracker;
   public static CombatStats combatStats;
   public static SpeedTracker speedTracker;
   public static LhCommandManager commandManager;
   public static FriendManager friendManager;
   public static YegouListManager yegouListManager;
   public static ModuleManager moduleManager;
   public static ConfigManager configManager;
   public static LhFontManager fontManager;
   public static ShaderManager shaderManager;
   public static RenderShaderManager renderShaderManager;

   public void onInitialize() {
      
      LOGGER.info("Pre-initializing {} v{}", "lalahack.LaLaHack", "1.0.4");
      
      configManager = new ConfigManager();
      fontManager = new LhFontManager();
      shaderManager = new ShaderManager();
      renderShaderManager = new RenderShaderManager();
      tpsTracker = new TpsTracker();
      combatStats = new CombatStats();
      fpsTracker = new FpsTracker();
      rotationManager = new RotationManager();
      timerManager = new TimerMultiplierManager();
      itemSwitchManager = new ItemSwitchManager();
      playerStateManager = new PlayerStateManager();
      friendManager = new FriendManager();
      yegouListManager = new YegouListManager();
      themeColor = new ThemeColor();
      commandManager = new LhCommandManager();
      moduleManager = new ModuleManager();
      speedTracker = new SpeedTracker();
      holeManager = new HoleManager();
      HoPrcCommand.ensureStatusEffectRegistered();
      TextFormatter.initialize();
   }

   public void onInitializeClient() {
      
      LOGGER.info("Initializing {}", "lalahack.LaLaHack");
      
      long now = System.nanoTime();
      tpsTracker.registerListeners();
      ClientPlayConnectionEvents.DISCONNECT.register(lalahack.LaLaHack::resetTimerOverrides);
      combatStats.registerListeners();
      commandManager.registerCommands();
      moduleManager.registerHuds();
      configManager.register(ClickGuiScreen.getInstance());
      fontManager.loadDefaultFonts();
      friendManager.registerConfigHandler();
      yegouListManager.initializeList();
      configManager.loadAllConfigs();
      themeColor.syncWithClickGui();
      Runtime.getRuntime().addShutdownHook(new Thread(lalahack.LaLaHack::flushConfigsOnExit));
      long now2 = System.nanoTime();
      LOGGER.info("Initialized {} in {}ms", "lalahack.LaLaHack", (double)(now2 - now) / 1000000.0);
   }

   private static void flushConfigsOnExit() {
      configManager.saveAllConfigs();
   }

   private static void resetTimerOverrides(ClientPlayNetworkHandler clientPlayNetworkHandler, MinecraftClient client) {
      timerManager.clearOverrides();
   }
}
