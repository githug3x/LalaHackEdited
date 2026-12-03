package lalahack.mod.modules.render;

import bichi.event.system.Subscribe;
import java.awt.Color;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.util.math.BlockPos;
import lalahack.api.events.render.Render3DEvent;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.general.EasingFunction2;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.entity.combat.PopChamsMode;
import lalahack.util.entity.world.PlaceRenderEntry;
import lalahack.util.types.settings.Setting;
public class PlaceRenderModule extends Module {
   public static PlaceRenderModule INSTANCE;
   private final Map<BlockPos, PlaceRenderEntry> mapValue = new LinkedHashMap();
   public final Setting<Integer> fadeTimeSetting = this.addNumber("FadeTime", 777, 0, 3000);
   public final Setting<Integer> timeoutSetting = this.addNumber("Timeout", 500, 0, 3000);
   public final Setting<Color> boxSetting = this.addColor("Box", 105, 216, 216, 255);
   public final Setting<Boolean> boxDrawSetting = this.addBoolean("BoxDraw", true);
   public final Setting<Color> fillSetting = this.addColor("Fill", 98, 207, 216, 21);
   public final Setting<Boolean> fillDrawSetting = this.addBoolean("FillDraw", true);
   public final Setting<Color> tryPlaceBoxSetting = this.addColor("TryPlaceBox", 178, 178, 178, 255);
   public final Setting<Boolean> tryBoxDrawSetting = this.addBoolean("TryBoxDraw", false);
   public final Setting<Color> tryPlaceFillSetting = this.addColor("TryPlaceFill", 255, 119, 119, 157);
   public final Setting<Boolean> tryFillDrawSetting = this.addBoolean("TryFillDraw", false);
   public final Setting<Boolean> noFailSetting = this.addBoolean("NoFail", false);
   public final Setting<Boolean> throughSetting = this.addBoolean("Through", true);
   public final Setting setting = this.addEnum("Ease", EasingFunction2.OUT_CUBIC);
   public final Setting<PopChamsMode> modeSetting = this.addEnum("Mode", PopChamsMode.SHRINK);

   public PlaceRenderModule() {
      super("PlaceRender", "Renders recently placed blocks.", Category.RENDER);
      INSTANCE = this;
      this.enabled.setValue(true);
   }

   public static void markBlockForRender(BlockPos pos) {
      if (INSTANCE != null && INSTANCE.isEnabled()) {
         INSTANCE.addRenderEntry(pos);
      }
   }

   public void addRenderEntry(BlockPos pos) {
      if (pos != null) {
         this.mapValue.put(pos.toImmutable(), new PlaceRenderEntry(this, pos.toImmutable()));
      }
   }

   @Override
   public void onDisable() {
      this.mapValue.clear();
   }

   @Subscribe
   @Override
   public void onRender3D(Render3DEvent now) {
      if (!isNotInGame() && !this.mapValue.isEmpty()) {
         long now2 = System.currentTimeMillis();
         Iterator<Entry<BlockPos, PlaceRenderEntry>> iterator = this.mapValue.entrySet().iterator();

         while (iterator.hasNext()) {
            PlaceRenderEntry placeRenderEntry = (PlaceRenderEntry)((Entry)iterator.next()).getValue();
            if (placeRenderEntry.renderEntry(now, now2)) {
               iterator.remove();
            }
         }
      }
   }

   public static Color createColor(Color color, float value) {
      return new Color(color.getRed(), color.getGreen(), color.getBlue(), Math.max(0, Math.min(255, Math.round((float)color.getAlpha() * value))));
   }
}
