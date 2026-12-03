package lalahack.core.client;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import lalahack.api.events.render.Render2DEvent;
import lalahack.api.events.render.Render3DEvent;
import lalahack.api.runtime.Globals;
import lalahack.mod.commands.client.ModuleCommand;
import lalahack.mod.gui.hud.ArmorHud;
import lalahack.mod.gui.hud.ArrayListHud;
import lalahack.mod.gui.hud.AutoRegearHud;
import lalahack.mod.gui.hud.BindListHud;
import lalahack.mod.gui.hud.CoordinatesHud;
import lalahack.mod.gui.hud.FpsHud;
import lalahack.mod.gui.hud.InventoryHud;
import lalahack.mod.gui.hud.MusicPlayerHud;
import lalahack.mod.gui.hud.NearbyPlayersHud;
import lalahack.mod.gui.hud.PingDisplayHud;
import lalahack.mod.gui.hud.PingHud;
import lalahack.mod.gui.hud.PvpInfoHud;
import lalahack.mod.gui.hud.SpeedHud;
import lalahack.mod.gui.hud.TotemCountHud;
import lalahack.mod.gui.hud.TpsHud;
import lalahack.mod.modules.client.AntiCheatModule;
import lalahack.mod.modules.client.AntiCrashModule;
import lalahack.mod.modules.client.ClickGuiModule;
import lalahack.mod.modules.client.ClientSettingModule;
import lalahack.mod.modules.client.DescModule;
import lalahack.mod.modules.client.FontsModule;
import lalahack.mod.modules.client.HudEditorModule;
import lalahack.mod.modules.client.MapDrawerModule;
import lalahack.mod.modules.client.MusicPlayerModule;
import lalahack.mod.modules.client.NotificationsModule;
import lalahack.mod.modules.client.PingReporterModule;
import lalahack.mod.modules.client.SilentDisconnectModule;
import lalahack.mod.modules.client.SkinModule;
import lalahack.mod.modules.combat.AntiRegearModule;
import lalahack.mod.modules.combat.AutoAnchorModule;
import lalahack.mod.modules.combat.AutoCevModule;
import lalahack.mod.modules.combat.AutoCityModule;
import lalahack.mod.modules.combat.AutoCrystalBaseModule;
import lalahack.mod.modules.combat.AutoRegearModule;
import lalahack.mod.modules.combat.AutoSpearModule;
import lalahack.mod.modules.combat.AutoTrapModule;
import lalahack.mod.modules.combat.AutoWebModule;
import lalahack.mod.modules.combat.AutoXPModule;
import lalahack.mod.modules.combat.BlockLagModule;
import lalahack.mod.modules.combat.BlockOuterModule;
import lalahack.mod.modules.combat.CrystalAuraModule;
import lalahack.mod.modules.combat.KeyPearlModule;
import lalahack.mod.modules.combat.KillAuraModule;
import lalahack.mod.modules.combat.MaceGodModule;
import lalahack.mod.modules.combat.OffhandModule;
import lalahack.mod.modules.combat.PistonCrystalModule;
import lalahack.mod.modules.combat.SelfTrapModule;
import lalahack.mod.modules.combat.SurroundModule;
import lalahack.mod.modules.misc.AntiAimModule;
import lalahack.mod.modules.misc.AntiHungerModule;
import lalahack.mod.modules.misc.AutoAnswerModule;
import lalahack.mod.modules.misc.AutoEZModule;
import lalahack.mod.modules.misc.AutoWitherModule;
import lalahack.mod.modules.misc.BowKillerModule;
import lalahack.mod.modules.misc.ChatModule;
import lalahack.mod.modules.misc.DebugModule;
import lalahack.mod.modules.misc.FakePlayerModule;
import lalahack.mod.modules.misc.FollowerModule;
import lalahack.mod.modules.misc.FriendModule;
import lalahack.mod.modules.misc.GodModeModule;
import lalahack.mod.modules.misc.NoPacketModule;
import lalahack.mod.modules.misc.NoSoundModule;
import lalahack.mod.modules.misc.PunctuationModule;
import lalahack.mod.modules.misc.RespawnSpoofModule;
import lalahack.mod.modules.misc.TipsModule;
import lalahack.mod.modules.misc.ToolTipsModule;
import lalahack.mod.modules.movement.AccelerationModule;
import lalahack.mod.modules.movement.BurrowMoveModule;
import lalahack.mod.modules.movement.ElytraFlyModule;
import lalahack.mod.modules.movement.FlightModule;
import lalahack.mod.modules.movement.HighJumpModule;
import lalahack.mod.modules.movement.HoleSnapModule;
import lalahack.mod.modules.movement.InvMoveModule;
import lalahack.mod.modules.movement.NoJumpDelayModule;
import lalahack.mod.modules.movement.NoPushModule;
import lalahack.mod.modules.movement.NoSlowModule;
import lalahack.mod.modules.movement.NoWebModule;
import lalahack.mod.modules.movement.PearlClipModule;
import lalahack.mod.modules.movement.ScaffoldModule;
import lalahack.mod.modules.movement.SprintModule;
import lalahack.mod.modules.movement.StepModule;
import lalahack.mod.modules.movement.TeleportModule;
import lalahack.mod.modules.movement.VClipModule;
import lalahack.mod.modules.movement.VelocityModule;
import lalahack.mod.modules.player.AntiPushModule;
import lalahack.mod.modules.player.AutoArmorModule;
import lalahack.mod.modules.player.AutoPotModule;
import lalahack.mod.modules.player.AutoRespawnModule;
import lalahack.mod.modules.player.BlinkModule;
import lalahack.mod.modules.player.CriticalsModule;
import lalahack.mod.modules.player.FastPlaceModule;
import lalahack.mod.modules.player.GhostHandModule;
import lalahack.mod.modules.player.MineTweakModule;
import lalahack.mod.modules.player.MultiTaskModule;
import lalahack.mod.modules.player.NoEffectModule;
import lalahack.mod.modules.player.NoFallModule;
import lalahack.mod.modules.player.PacketEatModule;
import lalahack.mod.modules.player.ReachModule;
import lalahack.mod.modules.player.ReplenishModule;
import lalahack.mod.modules.player.SpeedMineModule;
import lalahack.mod.modules.player.SwitchEatModule;
import lalahack.mod.modules.player.TimerModule;
import lalahack.mod.modules.player.XCarryModule;
import lalahack.mod.modules.render.AmbienceModule;
import lalahack.mod.modules.render.BlockHighlightModule;
import lalahack.mod.modules.render.BreakESPModule;
import lalahack.mod.modules.render.CameraModule;
import lalahack.mod.modules.render.ChamsModule;
import lalahack.mod.modules.render.CrystalChamsModule;
import lalahack.mod.modules.render.DeadESPModule;
import lalahack.mod.modules.render.ESP2DModule;
import lalahack.mod.modules.render.FullbrightModule;
import lalahack.mod.modules.render.HaloModule;
import lalahack.mod.modules.render.HoleESPModule;
import lalahack.mod.modules.render.LogESPModule;
import lalahack.mod.modules.render.NametagsModule;
import lalahack.mod.modules.render.NoRenderModule;
import lalahack.mod.modules.render.PlaceRenderModule;
import lalahack.mod.modules.render.PopChamsModule;
import lalahack.mod.modules.render.PredictionsModule;
import lalahack.mod.modules.render.ShaderModule;
import lalahack.mod.modules.render.TracersModule;
import lalahack.mod.modules.render.ViewModelModule;
import lalahack.mod.modules.render.WeatherModule;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.player.Toggleable;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.domain.common.game_state.RotateMode;
import lalahack.util.types.enums.SwitchMode;
import lalahack.util.types.options.BindMode;
public class ModuleManager implements Toggleable, Globals {
   private static final Logger constantValue = LoggerFactory.getLogger("ModuleManager");
   private final Map<Class<? extends Module>, Module> mapValue = new HashMap<>();
   private final List<Module> listValue = new ArrayList<>();

   public void registerHuds() {
      
      this.register(new PingDisplayHud());
      this.register(new CoordinatesHud());
      this.register(new AutoRegearHud());
      this.register(new ArrayListHud());
      this.register(new ArmorHud());
      this.register(new InventoryHud());
      this.register(new FpsHud());
      this.register(new TpsHud());
      this.register(new PingHud());
      this.register(new SpeedHud());
      this.register(new MaceGodModule());
      this.register(new NoSoundModule());
      this.register(new AntiAimModule());
      this.register(new PingReporterModule());
      this.register(new GodModeModule());
      this.register(new BowKillerModule());
      this.register(new NearbyPlayersHud());
      this.register(new TotemCountHud());
      this.register(new AutoCevModule());
      this.register(new MusicPlayerHud());
      this.register(new HudEditorModule());
      this.register(new AntiCheatModule());
      this.register(new ClientSettingModule());
      this.register(new AntiCrashModule());
      this.register(new SilentDisconnectModule());
      this.register(new AntiPushModule());
      this.register(new MusicPlayerModule());
      this.register(new FontsModule());
      this.register(new ClickGuiModule());
      this.register(new XCarryModule());
      this.register(new DescModule());
      this.register(new AutoCrystalBaseModule());
      this.register(new NotificationsModule());
      this.register(new SkinModule());
      this.register(new CriticalsModule());
      this.register(new AutoRegearModule());
      this.register(new AutoXPModule());
      this.register(new PvpInfoHud());
      this.register(new BindListHud());
      this.register(new AntiRegearModule());
      this.register(new OffhandModule());
      this.register(new CrystalChamsModule());
      this.register(new DeadESPModule());
      this.register(new FriendModule());
      this.register(new FakePlayerModule());
      this.register(new ChatModule());
      this.register(new BlockOuterModule());
      this.register(new PunctuationModule());
      this.register(new AutoEZModule());
      this.register(new ToolTipsModule());
      this.register(new TipsModule());
      this.register(new NoPacketModule());
      this.register(new ESP2DModule());
      this.register(new AntiHungerModule());
      this.register(new RespawnSpoofModule());
      this.register(new AutoAnswerModule());
      this.register(new StepModule());
      this.register(new HighJumpModule());
      this.register(new TeleportModule());
      this.register(new TimerModule());
      this.register(new ReplenishModule());
      this.register(new AccelerationModule());
      this.register(new NoWebModule());
      this.register(new SelfTrapModule());
      this.register(new BlinkModule());
      this.register(new BurrowMoveModule());
      this.register(new ScaffoldModule());
      this.register(new SprintModule());
      this.register(new NoSlowModule());
      this.register(new NoPushModule());
      this.register(new NoJumpDelayModule());
      this.register(new InvMoveModule());
      this.register(new DebugModule());
      this.register(new HoleSnapModule());
      this.register(new ElytraFlyModule());
      this.register(new PearlClipModule());
      this.register(new VClipModule());
      this.register(new FlightModule());
      this.register(new FastPlaceModule());
      this.register(new VelocityModule());
      this.register(new BlockHighlightModule());
      this.register(new TracersModule());
      this.register(new AutoSpearModule());
      this.register(new CameraModule());
      this.register(new NoRenderModule());
      this.register(new ShaderModule());
      this.register(new ViewModelModule());
      this.register(new LogESPModule());
      this.register(new PopChamsModule());
      this.register(new HoleESPModule());
      this.register(new WeatherModule());
      this.register(new AmbienceModule());
      this.register(new HaloModule());
      this.register(new BreakESPModule());
      this.register(new FullbrightModule());
      this.register(new ChamsModule());
      this.register(new FollowerModule());
      this.register(new NametagsModule());
      this.register(new PlaceRenderModule());
      this.register(new MapDrawerModule());
      this.register(new PredictionsModule());
      this.register(new NoFallModule());
      this.register(new NoEffectModule());
      this.register(new GhostHandModule());
      this.register(new CrystalAuraModule());
      this.register(new AutoPotModule());
      this.register(new SwitchEatModule());
      this.register(new PacketEatModule());
      this.register(new AutoRespawnModule());
      this.register(new MineTweakModule());
      this.register(new MultiTaskModule());
      this.register(new PistonCrystalModule());
      this.register(new ReachModule());
      this.register(new AutoArmorModule());
      this.register(new AutoAnchorModule());
      this.register(new SpeedMineModule());
      this.register(new AutoWitherModule());
      this.register(new AutoCityModule());
      this.register(new KeyPearlModule());
      this.register(new KillAuraModule());
      this.register(new SurroundModule());
      this.register(new AutoTrapModule());
      this.register(new AutoWebModule());
      this.register(new BlockLagModule());
      constantValue.info("Registered {} modules", this.listValue.size());

      for (Module module : this.listValue) {
         if (!(module instanceof FakePlayerModule)) {
            lalahack.LaLaHack.commandManager.registerCommand(new ModuleCommand(module));
         }
      }

      lalahack.LaLaHack.configManager.register(this);
   }

   public void register(Module module) {
      this.getModules().add(module);
      this.mapValue.put(module.getClass(), module);
   }

   public List<Module> getModules() {
      return this.listValue;
   }

   public Stream<Module> streamModules() {
      return this.getModules().stream();
   }

   public <T extends Module> T getModule(Class<T> type) {
      return type.cast(this.mapValue.get(type));
   }

   public Module getModuleByName(String text) {

      for (Module module : this.getModules()) {
         if (module.getName().equalsIgnoreCase(text)) {
            return module;
         }
      }

      return null;
   }

   public Module findModuleByName(String text) {

      for (Module module : this.getModules()) {
         if (module.getResolvedName().equalsIgnoreCase(text)) {
            return module;
         }
      }

      return null;
   }

   public List<Module> getModulesByCategory(Category list) {
      ArrayList<Module> list2 = new ArrayList<>();

      for (Module module : this.getModules()) {
         if (module.getCategory() == list) {
            list2.add(module);
         }
      }

      return list2;
   }

   public List<Category> asList() {
      return Arrays.asList(Category.values());
   }

   public void loadModules() {

      for (Module module : this.getModules()) {
         module.onLoad();
      }
   }

   public void tickModules() {
      
      this.handleHoldBinds();

      for (Module module : this.getModules()) {
         if (module.isEnabled()) {
            module.onTick();
         }
      }
   }

   private void handleHoldBinds() {
      if (mc.currentScreen == null) {
         for (Module module : this.getModules()) {
            if (module.getBindMode() == BindMode.HOLD && !module.getKeybind().isUnbound()) {
               boolean flag = module.getKeybind().isPressed();
               if (flag && !module.isEnabled()) {
                  module.enableSilently();
               } else if (!flag && module.isEnabled()) {
                  module.syncState();
               }
            }
         }
      }
   }

   public void renderModules2D(Render2DEvent event) {

      for (Module module : this.getModules()) {
         if (module.isEnabled()) {
            module.onRender2D(event);
         }
      }
   }

   public void renderModules3D(Render3DEvent event) {

      for (Module module : this.getModules()) {
         if (module.isEnabled()) {
            module.onRender3D(event);
         }
      }
   }

   public void unloadModules() {

      for (Module module : this.getModules()) {
         Globals.eventBus.unregister(module);
      }

      for (Module module2 : this.getModules()) {
         module2.onUnload();
      }
   }

   public void toggleModulesByKey(int index) {
      if (index > 0 && mc.currentScreen == null) {
         for (Module module : this.getModules()) {
            if (module.getKeybind().getCountValue() == index && module.getBindMode() == BindMode.TOGGLE) {
               module.toggle();
            }
         }
      }
   }

   public void handleHoldKeyEvent(int index, int index2) {
      if (index > 0 && mc.currentScreen == null) {
         for (Module module : this.getModules()) {
            if (module.getKeybind().getCountValue() == index && module.getBindMode() == BindMode.HOLD) {
               if (index2 == 1) {
                  module.enableSilently();
               } else if (index2 == 0) {
                  module.syncState();
               }
            }
         }

         if (index2 == 1) {
            this.toggleModulesByKey(index);
         }
      }
   }

   public void pressHoldBindKey(int index) {
      this.handleMouseBindEvent(index, 1);
   }

   public void handleMouseBindEvent(int index, int index2) {
      if (mc.currentScreen == null) {
         int index3 = -index - 2;

         for (Module module : this.getModules()) {
            if (module.getKeybind().getCountValue() == index3) {
               if (module.getBindMode() == BindMode.HOLD) {
                  if (index2 == 1) {
                     module.enableSilently();
                  } else if (index2 == 0) {
                     module.syncState();
                  }
               } else if (index2 == 1) {
                  module.toggle();
               }
            }
         }
      }
   }

   @Override
   public JsonElement toJson() {
      JsonObject json = new JsonObject();

      for (Module module : this.getModules()) {
         json.add(module.getName(), module.toJson());
      }

      return json;
   }

   @Override
   public void fromJson(JsonElement element) {
      if (element != null && !element.isJsonNull()) {
         migrateDescriptionKey(element.getAsJsonObject());
         migrateRegearHudKey(element.getAsJsonObject());
         migrateAntiCheatSettings(element.getAsJsonObject());
         migrateCrystalBotSettings(element.getAsJsonObject());

         for (Module module : this.getModules()) {
            module.fromJson(element.getAsJsonObject().get(module.getName()));
         }
      }
   }

   private static void migrateDescriptionKey(JsonObject json) {
      if (!json.has("Desc") && json.has("Descaption")) {
         json.add("Desc", json.get("Descaption").deepCopy());
      }
   }

   private static void migrateRegearHudKey(JsonObject json) {
      if (!json.has("Regear") && json.has("AutoRegearHud")) {
         json.add("Regear", json.get("AutoRegearHud").deepCopy());
      }
   }

   private static void migrateAntiCheatSettings(JsonObject json) {
      JsonElement element = json.get("ClientSetting");
      if (element != null && element.isJsonObject()) {
         JsonObject json2 = json.has("AntiCheat") && json.get("AntiCheat").isJsonObject() ? json.getAsJsonObject("AntiCheat") : new JsonObject();
         String[] names = new String[]{"RotateMode", "RotateSpeed", "MoveFix", "SwitchMode", "PlaceRange"};
         JsonObject json3 = element.getAsJsonObject();

         for (String text : names) {
            if (json3.has(text) && !json2.has(text)) {
               json2.add(text, json3.get(text).deepCopy());
            }
         }

         json.add("AntiCheat", json2);
      }
   }

   private static void migrateCrystalBotSettings(JsonObject json) {
      JsonElement element = json.get("CrystalBot");
      if (element != null && element.isJsonObject()) {
         JsonObject json2 = element.getAsJsonObject();
         JsonObject json3 = json.has("AutoCrystal") && json.get("AutoCrystal").isJsonObject() ? json.getAsJsonObject("AutoCrystal") : json2.deepCopy();
         if (!json3.has("SetDead") && json2.has("Remove")) {
            json3.add("SetDead", json2.get("Remove").deepCopy());
         }

         JsonElement element2 = json3.get("DisplayName");
         if (element2 != null && element2.isJsonPrimitive() && "CrystalBot".equalsIgnoreCase(element2.getAsString())) {
            json3.addProperty("DisplayName", "AutoCrystal");
         }

         json.add("AutoCrystal", json3);
      }

      JsonElement element3 = json.get("AutoCrystal");
      if (element3 != null && element3.isJsonObject()) {
         JsonObject json4 = element3.getAsJsonObject();
         if (json4.has("SetDead") && !json4.has("SetDeadMode")) {
            json4.addProperty("SetDeadMode", "KILL");
         }
      }
   }

   @Override
   public String getFileName() {
      return "modules.json";
   }
}
