package lalahack.util.misc.support;

import net.minecraft.util.math.Direction;
import lalahack.mod.settings.enums.combat.rotation.swing.SwingMode7;

// $VF: synthetic class
public class SwingDirectionSwitchMap {
   public static final int[] intArray;
   public static final int[] swingModeOrdinalMap = new int[SwingMode7.values().length];

   static {
      try {
         swingModeOrdinalMap[SwingMode7.NONE.ordinal()] = 1;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         swingModeOrdinalMap[SwingMode7.MAIN.ordinal()] = 2;
      } catch (NoSuchFieldError caught) {
      }

      try {
         swingModeOrdinalMap[SwingMode7.OFF.ordinal()] = 3;
      } catch (NoSuchFieldError caught) {
      }

      try {
         swingModeOrdinalMap[SwingMode7.PACKET.ordinal()] = 4;
      } catch (NoSuchFieldError caught) {
      }

      try {
         swingModeOrdinalMap[SwingMode7.AUTO.ordinal()] = 5;
      } catch (NoSuchFieldError caught) {
      }

      intArray = new int[Direction.values().length];

      try {
         intArray[Direction.EAST.ordinal()] = 1;
      } catch (NoSuchFieldError caught) {
      }

      try {
         intArray[Direction.SOUTH.ordinal()] = 2;
      } catch (NoSuchFieldError caught) {
      }

      try {
         intArray[Direction.WEST.ordinal()] = 3;
      } catch (NoSuchFieldError caught) {
      }

      try {
         intArray[Direction.NORTH.ordinal()] = 4;
      } catch (NoSuchFieldError caught) {
      }
   }
}
