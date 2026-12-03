package lalahack.mod.gui.hud;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.world.World;
import net.minecraft.util.math.MathHelper;
import lalahack.api.events.render.Render2DEvent;
import lalahack.util.gui.FontRendererUtil;
import lalahack.util.types.settings.Setting;
public class CoordinatesHud extends DraggableHudElement {
   public final Setting<Boolean> netherSetting = this.addBoolean("Nether", true);
   public final Setting<Boolean> directionSetting = this.addBoolean("Direction", true);
   public final Setting<Boolean> decimalsSetting = this.addBoolean("Decimals", true);
   public final Setting<Color> colorSetting = this.addColor("Color", Color.WHITE);
   public final Setting<Boolean> shadowSetting = this.addBoolean("Shadow", true);

   public CoordinatesHud() {
      super("Coordinates", "Display coordinates", 150.0F, 20.0F);
   }

   @Override
   protected void render(Render2DEvent event) {
      super.render(event);
      List<String> list = this.getHudLines();
      float value = this.getResolvedY();
      int count = 0;
      int index = FontRendererUtil.getFontHeight();

      for (String text : list) {
         FontRendererUtil.drawText(
            event.getContext(),
            text,
            (double)this.getResolvedX(),
            (double)value,
            ((Color)this.colorSetting.getValue()).getRGB(),
            (Boolean)this.shadowSetting.getValue()
         );
         count = Math.max(count, FontRendererUtil.getWidth(text));
         value += (float)index;
      }

      this.setAmount3((float)count);
      this.setAmount4((float)Math.max(index, list.size() * index));
   }

   private List<String> getHudLines() {
      int count = 0;
      if (isNotInGame()) {
         return List.of("South [+Z]", "XYZ: 0, 0, 0 [0, 0]");
      } else {
         ArrayList<String> list = new ArrayList<>();
         if ((Boolean)this.directionSetting.getValue()) {
            list.add(this.getFacingLabel());
         }

         String text;
         if ((Boolean)this.decimalsSetting.getValue()) {
            text = String.format(
               Locale.ROOT,
               "XYZ: %.1f, %.1f, %.1f",
               mc.player.getX(),
               mc.player.getY(),
               mc.player.getZ()
            );
         } else {
            count = mc.player.getBlockX();
            int index = mc.player.getBlockZ();
            int index2 = mc.player.getBlockY();
            int index3 = count;
            text = "XYZ: " + index3 + ", " + index2 + ", " + index;
         }

         if ((Boolean)this.netherSetting.getValue()) {
            boolean flag = mc.world.getRegistryKey().equals(World.NETHER);
            double value = flag ? 8.0 : 0.125;
            text = text
               + String.format(Locale.ROOT, " [%d, %d]", (int)(mc.player.getX() * value), (int)(mc.player.getZ() * value));
         }

         list.add(text);
         return list;
      }
   }

   private String getFacingLabel() {
      float value = MathHelper.floorMod(mc.player.getYaw(), 360.0F);
      if (value >= 337.5F || value < 22.5F) {
         return "South [+Z]";
      } else if (value < 67.5F) {
         return "Southwest [-X +Z]";
      } else if (value < 112.5F) {
         return "West [-X]";
      } else if (value < 157.5F) {
         return "Northwest [-X -Z]";
      } else if (value < 202.5F) {
         return "North [-Z]";
      } else if (value < 247.5F) {
         return "Northeast [+X -Z]";
      } else {
         return value < 292.5F ? "East [+X]" : "Southeast [+X +Z]";
      }
   }
}
