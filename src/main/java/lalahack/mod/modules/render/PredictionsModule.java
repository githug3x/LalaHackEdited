package lalahack.mod.modules.render;

import java.awt.Color;
import lalahack.api.events.render.Render3DEvent;
import lalahack.mod.gui.render.PredictionLineRenderer;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.entity.combat.HitboxPredictionUtil;
import lalahack.util.misc.game.MotionPrediction;
import lalahack.util.types.settings.Setting;

public final class PredictionsModule extends Module {
   public final Setting<Color> colorSetting = this.addColor("Color", Color.WHITE);
   public final Setting<Float> widthSetting = this.addNumber("Width", 1.2F, 0.0F, 3.0F, 0.1F);
   public final Setting<Boolean> selfSetting = this.addBoolean("Self", false);
   public final Setting<Boolean> targetVelocitySetting = this.addBoolean("TargetVelocity", false);
   public final Setting<Integer> extrapolationSetting = this.addNumber("Extrapolation", 4, 0, 7);
   public final Setting<Double> rangeSetting = this.addNumber("Range", 20.0, 1.0, 64.0, 0.5);

   public PredictionsModule() {
      super("Predictions", "Renders EarthHack remote interpolation predictions.", Category.RENDER);
      this.targetVelocitySetting.setDescription("Suppresses target horizontal velocity in the custom preview mode.");
      this.extrapolationSetting.setDescription("Prediction step. Seven draws all EarthHack snapshots.");
   }

   @Override
   public void onRender3D(Render3DEvent event) {
      if (!isNotInGame()) {
         PredictionLineRenderer.renderTrails(
            event.getMatrices(),
            HitboxPredictionUtil.collectPredictedBoxesWithSelf(
               mc.world,
               mc.player,
               (Boolean)this.selfSetting.getValue(),
               (Integer)this.extrapolationSetting.getValue(),
               new MotionPrediction(false, 1.0, 1.0, 1.0),
               (Double)this.rangeSetting.getValue(),
               (Boolean)this.targetVelocitySetting.getValue()
            ),
            (Color)this.colorSetting.getValue(),
            (Float)this.widthSetting.getValue()
         );
      }
   }
}
