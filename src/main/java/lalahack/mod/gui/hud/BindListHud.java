package lalahack.mod.gui.hud;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.joml.Vector2f;
import lalahack.api.events.render.Render2DEvent;
import lalahack.mod.gui.render.RoundedBlurRenderer;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.mod.settings.enums.ui.Keybind;
import lalahack.util.gui.FontRendererUtil;
import lalahack.util.types.enums.CategorySwitchMap;
import lalahack.util.types.settings.Setting;

public final class BindListHud extends DraggableHudElement {
   public static BindListHud bindListHud;
   public final Setting<Color> colorSetting = this.addColor("Color", new Color(255, 255, 255, 255));
   public final Setting<Boolean> backgroundSetting = this.addBoolean("Background", true);
   public final Setting<Integer> bgAlphaSetting = this.addNumber("BgAlpha", 131, 0, 255);
   public final Setting<Boolean> onlyEnabledSetting = this.addBoolean("OnlyEnabled", false);
   public final Setting<Boolean> blurSetting = this.addBoolean("Blur", true);
   public final Setting<Integer> blurRadiusSetting = this.addNumber("BlurRadius", 1, 1, 20);
   public final Setting<Integer> blurStrengthSetting = this.addNumber("BlurStrength", 100, 0, 100);
   public final Setting<Boolean> combatSetting = this.addBoolean("Combat", true);
   public final Setting<Boolean> movementSetting = this.addBoolean("Movement", false);
   public final Setting<Boolean> renderSetting = this.addBoolean("Render", false);
   public final Setting<Boolean> playerSetting = this.addBoolean("Player", true);
   public final Setting<Boolean> miscSetting = this.addBoolean("Misc", false);
   public final Setting<Boolean> clientSetting = this.addBoolean("Client", false);
   private final Set<String> setValue = ConcurrentHashMap.newKeySet();

   public BindListHud() {
      super("BindList", "Displays all modules assigned to a keybind.", 100.0F, 40.0F);
      super.positionSetting.setValueSilently(new Vector2f(0.0F, 0.2074074F));
      this.bgAlphaSetting.setVisibility(this::bgAlphaVisibility);
      this.blurRadiusSetting.setVisibility(this::blurRadiusVisibility);
      this.blurStrengthSetting.setVisibility(this::blurStrengthVisibility);
      bindListHud = this;
   }

   @Override
   protected void render(Render2DEvent event) {
      if (!isNotInGame()) {
         List<Module> list = this.collectBoundModules();
         int index = FontRendererUtil.getFontHeight();
         int index2 = index + 2;
         if (list.isEmpty() && mc.currentScreen instanceof HudEditorScreen) {
            String text = "Keybinds [Empty]";
            this.setAmount3((float)(FontRendererUtil.getWidth(text) + 8));
            this.setAmount4((float)(index2 + 15));
            super.render(event);
            int index3 = (int)this.getResolvedX();
            int index4 = (int)this.getResolvedY();
            event.getContext().fill(index3, index4, index3 + (int)this.getAmount3(), index4 + (int)this.getAmount4(), new Color(15, 15, 15, 120).getRGB());
            FontRendererUtil.drawText(event.getContext(), text, (double)(index3 + 4), (double)(index4 + 4), -1, true);
         } else if (!list.isEmpty()) {
            int count = 0;

            for (Module module : list) {
               count = Math.max(count, FontRendererUtil.getWidth(module.getName()));
            }

            int index5 = FontRendererUtil.getWidth("[toggled]");
            int index6 = count + index5 + 18;
            int size = 14 + list.size() * index2 + 2;
            this.setAmount3((float)index6);
            this.setAmount4((float)size);
            super.render(event);
            int index7 = (int)this.getResolvedX();
            int index8 = (int)this.getResolvedY();
            int index9 = ((Color)this.colorSetting.getValue()).getRGB();
            int index10 = this.backgroundSetting.getValue() ? new Color(15, 15, 15, (Integer)this.bgAlphaSetting.getValue()).getRGB() : 0;
            if ((Boolean)this.blurSetting.getValue()) {
               float value = (float)((Integer)this.blurStrengthSetting.getValue()).intValue() / 100.0F;
               RoundedBlurRenderer.drawBlurredRect(event.getContext(), (Integer)this.blurRadiusSetting.getValue(), index7, index8, index6, size, index10, value);
            } else if ((Boolean)this.backgroundSetting.getValue()) {
               event.getContext().fill(index7, index8, index7 + index6, index8 + size, index10);
            }

            event.getContext().fill(index7, index8, index7 + index6, index8 + 1, index9);
            String text2 = "keybinds";
            float value2 = (float)index7 + (float)(index6 - FontRendererUtil.getWidth(text2)) / 2.0F;
            FontRendererUtil.drawText(event.getContext(), text2, (double)value2, (double)(index8 + 3), -1, true);
            int index11 = index8 + 14;

            for (Module module2 : list) {
               boolean flag = module2.isEnabled();
               String text3 = module2.getName();
               String text4 = flag ? "\u00a7a[toggled]" : "\u00a77[idle]";
               FontRendererUtil.drawText(event.getContext(), text3, (double)(index7 + 4), (double)(index11 + 1), flag ? -1 : -5592406, true);
               float value3 = (float)(index7 + index6 - FontRendererUtil.getWidth(text4) - 4);
               FontRendererUtil.drawText(event.getContext(), text4, (double)value3, (double)(index11 + 1), -1, true);
               index11 += index2;
            }
         }
      }
   }

   private List<Module> collectBoundModules() {
      ArrayList<Module> list = new ArrayList<>();
      if (lalahack.LaLaHack.moduleManager == null) {
         return list;
      } else {
         for (Module module : lalahack.LaLaHack.moduleManager.getModules()) {
            if (module != this && !this.setValue.contains(module.getName().toLowerCase())) {
               Keybind keybind = module.getKeybind();
               if (keybind != null && !keybind.isUnbound() && (!(Boolean)this.onlyEnabledSetting.getValue() || module.isEnabled()) && this.isCategoryEnabled(module.getCategory())) {
                  list.add(module);
               }
            }
         }

         return list;
      }
   }

   private boolean isCategoryEnabled(Category category) {
      if (category == null) {
         return true;
      } else {
         return switch (CategorySwitchMap.intArray[category.ordinal()]) {
            case 1 -> this.combatSetting.getValue();
            case 2 -> this.movementSetting.getValue();
            case 3 -> this.renderSetting.getValue();
            case 4 -> this.playerSetting.getValue();
            case 5 -> this.miscSetting.getValue();
            case 6, 7 -> this.clientSetting.getValue();
            default -> throw new MatchException(null, null);
         };
      }
   }

   public boolean toggleSearchToken(String text) {
      String text2 = text.toLowerCase();
      if (this.setValue.contains(text2)) {
         this.setValue.remove(text2);
         return false;
      } else {
         this.setValue.add(text2);
         return true;
      }
   }

   @Override
   public JsonElement toJson() {
      JsonObject json = super.toJson().getAsJsonObject();
      JsonArray array = new JsonArray();

      for (String text : this.setValue) {
         array.add(text);
      }

      json.add("HiddenModules", array);
      return json;
   }

   @Override
   public void fromJson(JsonElement element) {
      super.fromJson(element);
      if (element != null && element.isJsonObject()) {
         JsonObject json = element.getAsJsonObject();
         if (json.has("HiddenModules")) {
            this.setValue.clear();

            for (JsonElement element2 : json.getAsJsonArray("HiddenModules")) {
               this.setValue.add(element2.getAsString().toLowerCase());
            }
         }
      }
   }

   private boolean blurStrengthVisibility(Integer integer) {
      return (Boolean)this.blurSetting.getValue();
   }

   private boolean blurRadiusVisibility(Integer integer) {
      return (Boolean)this.blurSetting.getValue();
   }

   private boolean bgAlphaVisibility(Integer integer) {
      return (Boolean)this.backgroundSetting.getValue();
   }
}
