package lalahack.util.types.settings;

import java.awt.Color;
import java.util.Objects;
import java.util.function.Predicate;
import org.joml.Vector2f;
import lalahack.api.events.lifecycle.ClientEvent;
import lalahack.api.runtime.Globals;
import lalahack.mod.modules.client.ClientSettingModule;
import lalahack.mod.modules.client.DescModule;
import lalahack.mod.settings.enums.ui.Configurable;
import lalahack.mod.settings.enums.ui.Keybind;
import lalahack.util.gui.TextUtil;
import lalahack.util.misc.support.EnumJsonConverter;
public class Setting<T> {
   private final String label;
   private final T t;
   private T currentValue;
   private T rawValue;
   private T minValue;
   private T maxValue;
   private T stepValue;
   private T minOverride;
   private T maxOverride;
   private boolean flagValue;
   private Predicate<T> predicate;
   private String description;
   private Configurable configurable;
   private boolean available;
   private Setting<?> setting;
   private boolean parentLinked;

   public Setting(String text, T t9) {
      this.label = text;
      this.t = t9;
      this.currentValue = t9;
      this.rawValue = t9;
      this.description = "";
   }

   public Setting(String text, T t9, String text2) {
      this.label = text;
      this.t = t9;
      this.currentValue = t9;
      this.rawValue = t9;
      this.description = text2;
   }

   public Setting(String text, T t9, T t10, T t11, String text2) {
      this.label = text;
      this.t = t9;
      this.currentValue = t9;
      this.minValue = t10;
      this.maxValue = t11;
      this.rawValue = t9;
      this.description = text2;
      this.flagValue = true;
   }

   public Setting(String text, T t9, T t10, T t11) {
      this.label = text;
      this.t = t9;
      this.currentValue = t9;
      this.minValue = t10;
      this.maxValue = t11;
      this.rawValue = t9;
      this.description = "";
      this.flagValue = true;
   }

   public Setting(String text, T t9, T t10, T t11, T t12) {
      this(text, t9, t10, t11);
      this.stepValue = t12;
   }

   public Setting(String text, T t9, T t10, T t11, Predicate<T> predicate2, String text2) {
      this.label = text;
      this.t = t9;
      this.currentValue = t9;
      this.minValue = t10;
      this.maxValue = t11;
      this.rawValue = t9;
      this.predicate = predicate2;
      this.description = text2;
      this.flagValue = true;
   }

   public Setting(String text, T t9, T t10, T t11, Predicate<T> predicate2) {
      this.label = text;
      this.t = t9;
      this.currentValue = t9;
      this.minValue = t10;
      this.maxValue = t11;
      this.rawValue = t9;
      this.predicate = predicate2;
      this.description = "";
      this.flagValue = true;
   }

   public Setting(String text, T t9, Predicate<T> predicate2) {
      this.label = text;
      this.t = t9;
      this.currentValue = t9;
      this.predicate = predicate2;
      this.rawValue = t9;
   }

   public String getName() {
      return this.label;
   }

   public T getValue() {
      if (this.currentValue == null) {
         this.currentValue = this.t;
      }

      return this.currentValue;
   }

   public void setValue(T t9) {
      this.setRawValue(t9);
      if (this.flagValue) {
         if (((Number)this.minValue).floatValue() > ((Number)t9).floatValue()) {
            this.setRawValue(this.minValue);
         }

         if (((Number)this.maxValue).floatValue() < ((Number)t9).floatValue()) {
            this.setRawValue(this.maxValue);
         }
      }

      ClientEvent clientEvent = new ClientEvent(this);
      Globals.eventBus.post(clientEvent);
      if (!clientEvent.isCancelled()) {
         this.currentValue = this.rawValue;
      } else {
         this.rawValue = this.currentValue;
      }
   }

   public void reset() {
      this.setValue(this.getDefaultValue());
   }

   public T getPreviousValue() {
      return this.rawValue;
   }

   public void setRawValue(T t9) {
      this.rawValue = t9;
   }

   public T getMin() {
      return this.minValue;
   }

   public void setMin(T t9) {
      this.minValue = t9;
   }

   public T getMax() {
      return this.maxValue;
   }

   public void setMax(T t9) {
      this.maxValue = t9;
   }

   public T getStep() {
      return this.stepValue;
   }

   public Setting<T> setRangeOverride(T t9, T t10) {
      this.minOverride = t9;
      this.maxOverride = t10;
      return this;
   }

   public T getEffectiveMin() {
      return this.minOverride != null ? this.minOverride : this.minValue;
   }

   public T getEffectiveMax() {
      return this.maxOverride != null ? this.maxOverride : this.maxValue;
   }

   public void setValueSilently(T t9) {
      this.setRawValue(t9);
      if (this.flagValue) {
         if (((Number)this.minValue).floatValue() > ((Number)t9).floatValue()) {
            this.setRawValue(this.minValue);
         }

         if (((Number)this.maxValue).floatValue() < ((Number)t9).floatValue()) {
            this.setRawValue(this.maxValue);
         }
      }

      this.currentValue = this.rawValue;
   }

   public Configurable getOwner() {
      return this.configurable;
   }

   public void setOwner(Configurable configurable2) {
      this.configurable = configurable2;
   }

   public int getEnumIndex(String text) {
      Object[] values = this.currentValue.getClass().getEnumConstants();
      for (int index = 0; index < values.length; index++) {
         if (((Enum<?>)values[index]).name().equalsIgnoreCase(text)) {
            return index;
         }
      }
      return -1;
   }

   @SuppressWarnings("unchecked")
   public void setEnumByName(String text) {
      Enum<?>[] values = (Enum<?>[])((Enum<?>)this.currentValue).getClass().getEnumConstants();
      for (Enum<?> value : values) {
         if (value.name().equalsIgnoreCase(text)) {
            this.currentValue = (T)value;
         }
      }
   }
   public String getEnumName() {
      return EnumJsonConverter.formatEnumName((Enum)this.currentValue);
   }

   public int getEnumOrdinal() {
      return EnumJsonConverter.getEnumOrdinal((Enum)this.currentValue);
   }

   public void cycleEnum() {
      this.rawValue = (T)EnumJsonConverter.getNextConstant((Enum)this.currentValue);
      ClientEvent clientEvent = new ClientEvent(this);
      Globals.eventBus.post(clientEvent);
      if (!clientEvent.isCancelled()) {
         this.currentValue = this.rawValue;
      } else {
         this.rawValue = this.currentValue;
      }
   }

   public void cycleEnumSilently() {
      this.currentValue = (T)EnumJsonConverter.getNextConstant((Enum)this.currentValue);
   }

   public String getTypeName() {
      if (this.isEnumValue()) {
         return "Enum";
      } else if (this.isColorValue()) {
         return "Color";
      } else if (this.isVector2Value()) {
         return "Pos";
      } else {
         return this.t instanceof Keybind ? "Bind" : this.getClassName(this.t);
      }
   }

   public String getClassName(Object object) {
      return object.getClass().getSimpleName();
   }

   public String getDescriptionText() {
      String text = Objects.requireNonNullElse(this.description, "");
      String text2 = this.getModuleName();
      return text2 == null ? text : TextUtil.translateOrFallback(DescModule.getLanguage(), TextUtil.settingDescKey(text2, this.getName()), text);
   }

   public String getDisplayName() {
      String text = this.getModuleName();
      return text == null
         ? this.getName()
         : TextUtil.translateOrFallback(ClientSettingModule.getLanguage(), TextUtil.settingNameKey(text, this.getName()), this.getName());
   }

   private String getModuleName() {
      return this.configurable == null ? null : this.configurable.getName();
   }

   public Setting<T> setDescription(String text) {
      this.description = Objects.requireNonNullElse(text, "");
      return this;
   }

   public void setDescriptionRaw(String text) {
      this.description = Objects.requireNonNullElse(text, "");
   }

   public boolean hasDescription() {
      return !this.getDescriptionText().isBlank();
   }

   public boolean isNumberValue() {
      return this.currentValue instanceof Number;
   }

   public boolean isEnumValue() {
      return this.currentValue instanceof Enum;
   }

   public boolean isStringValue() {
      return this.currentValue instanceof String;
   }

   public boolean isColorValue() {
      return this.currentValue instanceof Color;
   }

   public boolean isVector2Value() {
      return this.currentValue instanceof Vector2f;
   }

   public T getDefaultValue() {
      return this.t;
   }

   public String formatValue() {
      return this.currentValue instanceof Color color ? "%d, %d, %d".formatted(color.getRed(), color.getGreen(), color.getBlue()) : this.currentValue.toString();
   }

   public boolean isFlagValue() {
      return this.flagValue;
   }

   public void setVisibility(Predicate<T> predicate2) {
      this.predicate = predicate2;
   }

   public boolean isVisible() {

      for (Setting<?> setting2 = this.setting; setting2 != null; setting2 = setting2.setting) {
         Object object = setting2.getValue();
         if (object instanceof Boolean && !(Boolean)object) {
            return false;
         }

         if (!setting2.isAvailable()) {
            return false;
         }
      }

      return this.predicate == null || this.predicate.test(this.getValue());
   }

   public boolean isAvailable() {
      return this.available;
   }

   public void setAvailable(boolean flag) {
      this.available = flag;
   }

   public void toggleAvailable() {
      this.available = !this.available;
   }

   public Setting<?> getSetting() {
      return this.setting;
   }

   public boolean isFlagValue3() {
      return this.parentLinked;
   }

   public Setting<T> setParent(Setting<?> setting2) {
      this.setting = setting2;
      if (setting2 != null) {
         setting2.parentLinked = true;
      }

      return this;
   }
}
