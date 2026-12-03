package lalahack.util.entity.world;

import java.awt.Color;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import lalahack.api.events.render.Render3DEvent;
import lalahack.api.runtime.Globals;
import lalahack.mod.modules.render.PlaceRenderModule;
import lalahack.mod.settings.enums.general.EasingFunction2;
import lalahack.util.entity.combat.PopChamsMode;
import lalahack.util.render.effects.Render2DUtil;
public class PlaceRenderEntry {
   private final BlockPos blockPos;
   private final long timeValue;
   private long fadeStartTime;
   private boolean flagValue;
   final PlaceRenderModule placeRenderModule;

   public PlaceRenderEntry(PlaceRenderModule placeRenderModule2, BlockPos pos) {
      this.placeRenderModule = placeRenderModule2;
      this.timeValue = System.currentTimeMillis();
      this.blockPos = pos;
   }

   public boolean renderEntry(Render3DEvent event, long time) {
      boolean flag = Globals.mc.world.getBlockState(this.blockPos).isAir();
      if (!this.flagValue) {
         if (flag) {
            if (!(Boolean)this.placeRenderModule.noFailSetting.getValue() && time - this.timeValue <= (long)((Integer)this.placeRenderModule.timeoutSetting.getValue()).intValue()) {
               Box box = new Box(this.blockPos);
               if ((Boolean)this.placeRenderModule.tryFillDrawSetting.getValue()) {
                  Render2DUtil.drawBoxOutline(event.getMatrices(), box, (Color)this.placeRenderModule.tryPlaceFillSetting.getValue());
               }

               if ((Boolean)this.placeRenderModule.tryBoxDrawSetting.getValue()) {
                  Render2DUtil.drawBoxOutlineWithWidth(event.getMatrices(), box, (Color)this.placeRenderModule.tryPlaceBoxSetting.getValue(), 1.0F);
               }

               return false;
            }

            return true;
         }

         this.flagValue = true;
         this.fadeStartTime = time;
      }

      float value = this.placeRenderModule.fadeTimeSetting.getValue() == 0
         ? 1.0F
         : EasingFunction2.max(this.fadeStartTime, ((Integer)this.placeRenderModule.fadeTimeSetting.getValue()).floatValue());
      float value2 = ((EasingFunction2)this.placeRenderModule.setting.getValue()).easeClamped(value);
      if (value2 >= 1.0F) {
         return true;
      } else {
         float value3 = this.placeRenderModule.modeSetting.getValue() == PopChamsMode.SHRINK ? 1.0F : 1.0F - value2;
         float value4 = this.placeRenderModule.modeSetting.getValue() == PopChamsMode.FADE ? 0.0F : value2;
         Box box2 = new Box(this.blockPos).expand((double)(-value4) * 0.5);
         if ((Boolean)this.placeRenderModule.fillDrawSetting.getValue()) {
            Render2DUtil.drawBoxOutline(event.getMatrices(), box2, PlaceRenderModule.createColor((Color)this.placeRenderModule.fillSetting.getValue(), value3));
         }

         if ((Boolean)this.placeRenderModule.boxDrawSetting.getValue()) {
            Render2DUtil.drawBoxOutlineWithWidth(event.getMatrices(), box2, PlaceRenderModule.createColor((Color)this.placeRenderModule.boxSetting.getValue(), value3), 1.0F);
         }

         return false;
      }
   }
}
