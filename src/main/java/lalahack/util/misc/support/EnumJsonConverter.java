package lalahack.util.misc.support;

import com.google.common.base.Converter;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
public class EnumJsonConverter extends Converter {
   private final Class typeValue;

   public EnumJsonConverter(Class type) {
      this.typeValue = type;
   }

   public static int getEnumOrdinal(Enum value) {
      if (value == null) {
         return -1;
      } else {
         for (int i = 0; i < ((Enum[])value.getDeclaringClass().getEnumConstants()).length; i++) {
            Enum value2 = ((Enum[])value.getDeclaringClass().getEnumConstants())[i];
            if (value2.name().equalsIgnoreCase(value.name())) {
               return i;
            }
         }

         return -1;
      }
   }

   public static Enum getNextConstant(Enum value) {
      if (value == null) {
         return null;
      } else {
         int index = getEnumOrdinal(value);

         for (int i = 0; i < ((Enum[])value.getDeclaringClass().getEnumConstants()).length; i++) {
            Enum value2 = ((Enum[])value.getDeclaringClass().getEnumConstants())[i];
            if (i == index + 1) {
               return value2;
            }
         }

         return ((Enum[])value.getDeclaringClass().getEnumConstants())[0];
      }
   }

   public static String formatEnumName(Enum value) {
      return value == null ? "None" : Character.toUpperCase(value.name().charAt(0)) + value.name().toLowerCase().substring(1);
   }

   public JsonElement createJsonPrimitive(Enum value) {
      return new JsonPrimitive(value == null ? "None" : value.toString());
   }

   public Enum deserializeEnum(JsonElement element) {

      try {
         return Enum.valueOf(this.typeValue, element.getAsString());
      } catch (Exception cause) {
         Enum[] value = (Enum[])this.typeValue.getEnumConstants();
         return value != null && value.length > 0 ? value[0] : null;
      }
   }

   public Object doBackward(Object object) {
      return this.deserializeEnum((JsonElement)object);
   }

   public Object doForward(Object object) {
      return this.createJsonPrimitive((Enum)object);
   }
}
