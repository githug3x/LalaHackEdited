package lalahack.mod.modules.support;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.awt.Color;
import net.minecraft.util.Formatting;
import org.joml.Vector2f;
import lalahack.api.events.lifecycle.ClientEvent;
import lalahack.api.events.render.Render2DEvent;
import lalahack.api.events.render.Render3DEvent;
import lalahack.api.runtime.Globals;
import lalahack.core.auth.session.AuthManager;
import lalahack.core.auth.session.AuthUser;
import lalahack.core.client.ConfigManager;
import lalahack.mod.commands.base.Command;
import lalahack.mod.modules.client.ClientSettingModule;
import lalahack.mod.modules.client.DescModule;
import lalahack.mod.settings.enums.player.Toggleable;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.mod.settings.enums.ui.Configurable;
import lalahack.mod.settings.enums.ui.JsonSerializable;
import lalahack.mod.settings.enums.ui.Keybind;
import lalahack.util.gui.TextUtil;
import lalahack.util.misc.render.LhColors;
import lalahack.util.network.ClientEventType;
import lalahack.util.types.options.BindMode;
import lalahack.util.types.settings.Setting;
public class Module extends Configurable implements Toggleable, JsonSerializable {
   private final String label;
   private final Category category;
   public final Setting<Boolean> enabled;
   public final Setting<Boolean> drawn;
   public final Setting<Keybind> keybind;
   public final Setting<BindMode> bindMode;
   public final Setting<String> displayName;
   public boolean flagValue;
   private volatile AuthUser authUser;
   

   public Module(String text, String text2, Category category2) {
      super(text);
      this.enabled = this.addBoolean("Enabled", false);
      this.drawn = this.addBoolean("Drawn", true);
      this.keybind = this.addKeybind("Keybind", new Keybind(-1));
      this.bindMode = this.addEnum("BindMode", BindMode.TOGGLE);
      this.displayName = this.addString("DisplayName", text);
      this.label = text2;
      this.category = category2;
   }

   public void onEnable() {
   }

   public void onDisable() {
   }

   public void onToggle() {
   }

   public void onLoad() {
   }

   public void onTick() {
   }

   public void onRender2D(Render2DEvent event) {
   }

   public void onRender3D(Render3DEvent event) {
   }

   public void onUnload() {
   }

   public int getEventPriority(Class type) {
      return 0;
   }

   public String getDisplayInfo() {
      return null;
   }

   @Override
   public void enableSilently() {
      
      
      
      if (!this.isEnabledFlag()) {
         this.enabled.setValue(true);
         Globals.eventBus.register(this);
         Globals.eventBus.post(new ClientEvent(ClientEventType.TOGGLE_MODULE, this));
         this.onToggle();
         this.onEnable();
      }
   }

   @Override
   public void syncState() {
      if (this.isEnabledFlag()) {
         this.enabled.setValue(false);
         Globals.eventBus.unregister(this);
         Globals.eventBus.post(new ClientEvent(ClientEventType.TOGGLE_MODULE, this));
         this.onToggle();
         this.onDisable();
      }
   }

   public String getResolvedName() {
      String text = (String)this.displayName.getValue();
      return text != null && !text.isEmpty() && !text.equals(this.getName())
         ? text
         : TextUtil.translateOrFallback(ClientSettingModule.getLanguage(), TextUtil.moduleNameKey(this.getName()), this.getName());
   }

   public String getDisplayName() {
      return (String)this.displayName.getValue();
   }

   public void renameDisplayName(String text) {
      Module module = lalahack.LaLaHack.moduleManager.findModuleByName(text);
      Module module2 = lalahack.LaLaHack.moduleManager.getModuleByName(text);
      if (module == null && module2 == null) {
         Command.notify("%, name: %s, has been renamed to: %s", LhColors.constantValue, new Object[]{this.getResolvedName(), this.getName(), text});
         this.displayName.setValue(text);
      } else {
         Command.notifyFormatted("{red} A module of this name already exists.", LhColors.constantValue);
      }
   }

   @Override
   public boolean isEnabled() {
      return this.isEnabledFlag();
   }

   public final boolean hasSessionOwner() {
      AuthUser authUser2 = AuthManager.getUser();
      if (authUser2 != null && authUser2.isLocalSessionValid()) {
         AuthUser authUser3 = this.authUser;
         if (authUser3 == null) {
            authUser3 = authUser2;
            this.authUser = authUser2;
         }
         return authUser3 == authUser2;
      } else {
         return false;
      }
   }

   private boolean isEnabledFlag() {
      return (Boolean)this.enabled.getValue();
   }

   @Override
   public boolean isActive() {
      return this.isEnabled();
   }

   public String getLabel() {
      return this.label;
   }

   public String buildFormattedLabel() {
      return TextUtil.translateOrFallback(DescModule.getLanguage(), TextUtil.moduleDescKey(this.getName()), this.label);
   }

   public boolean isDrawn() {
      return (Boolean)this.drawn.getValue();
   }

   public void setDrawn(boolean flag) {
      this.drawn.setValue(flag);
   }

   public Category getCategory() {
      return this.category;
   }

   public String getPingText() {
      return null;
   }

   public Keybind getKeybind() {
      return (Keybind)this.keybind.getValue();
   }

   public BindMode getBindMode() {
      return (BindMode)this.bindMode.getValue();
   }

   public void setKeybind(int index) {
      this.keybind.setValue(new Keybind(index));
   }

   public String getHudText() {
      String text = this.getResolvedName();
      String text2 = String.valueOf(Formatting.GRAY);
      String text3;
      if (this.getDisplayInfo() != null) {
         text3 = String.valueOf(Formatting.WHITE);
         String text4 = this.getDisplayInfo();
         String text5 = String.valueOf(Formatting.GRAY);
         String text6 = text4;
         String text7 = text3;
         text3 = " [" + text7 + text6 + text5 + "]";
      } else {
         text3 = "";
      }

      return text + text2 + text3;
   }

   @Override
   public JsonElement toJson() {
      JsonObject json = new JsonObject();

      for (Setting setting : this.getSettings()) {
         try {
            if (setting.getValue() instanceof Keybind keybind2) {
               json.addProperty(setting.getName(), keybind2.getCountValue());
            } else if (setting.getValue() instanceof Color color) {
               json.addProperty(setting.getName(), color.getRed() + "," + color.getGreen() + "," + color.getBlue() + "," + color.getAlpha());
            } else if (setting.getValue() instanceof Vector2f vec2) {
               json.addProperty(setting.getName(), vec2.x() + "," + vec2.y());
            } else {
               json.addProperty(setting.getName(), setting.formatValue());
            }
         } catch (Throwable cause) {
            lalahack.LaLaHack.LOGGER.error("Failed to create JSON field", cause);
         }
      }

      return json;
   }

   @Override
   public void fromJson(JsonElement element) {
      if (element != null && !element.isJsonNull()) {
         JsonObject json = element.getAsJsonObject();
         if (json.has("Enabled")) {
            String text = json.get("Enabled").getAsString();
            boolean flag = Boolean.parseBoolean(text);
            if (flag && !this.isEnabled()) {
               this.enableSilently();
            } else if (!flag && this.isEnabled()) {
               this.syncState();
            }
         }

         for (Setting setting : this.getSettings()) {
            try {
               JsonElement element2 = json.get(setting.getName());
               if (element2 != null && !element2.isJsonNull()) {
                  ConfigManager.applyJsonToSetting(this, setting, element2);
               }
            } catch (Throwable cause) {
               lalahack.LaLaHack.LOGGER.error("Failed to load from JSON", cause);
            }
         }
      }
   }
}
