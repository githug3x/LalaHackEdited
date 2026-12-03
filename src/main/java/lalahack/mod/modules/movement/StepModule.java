package lalahack.mod.modules.movement;

import net.minecraft.entity.attribute.EntityAttributes;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.types.enums.VanillaMode;
import lalahack.util.types.settings.Setting;
public class StepModule extends Module {
   public final Setting<VanillaMode> modeSetting = this.addEnum("Mode", VanillaMode.VANILLA);
   public final Setting<Float> heightSetting = this.addNumber("Height", 2.5F, 0.6F, 5.0F);
   private float amount;

   public StepModule() {
      super("Step", "step..", Category.MOVEMENT);
      this.heightSetting.setVisibility(this::heightVisibility);
   }

   @Override
   public void onEnable() {
      if (isNotInGame()) {
         this.amount = 0.6F;
      } else {
         HoleSnapModule holeSnapModule = lalahack.LaLaHack.moduleManager == null ? null : (HoleSnapModule)lalahack.LaLaHack.moduleManager.getModule(HoleSnapModule.class);
         if (holeSnapModule != null && holeSnapModule.isEnabled() && holeSnapModule.isFlagValue()) {
            this.amount = holeSnapModule.getAmount();
         } else {
            this.amount = mc.player.getStepHeight();
         }
      }
   }

   @Override
   public void onDisable() {
      if (!isNotInGame()) {
         HoleSnapModule holeSnapModule = lalahack.LaLaHack.moduleManager == null ? null : (HoleSnapModule)lalahack.LaLaHack.moduleManager.getModule(HoleSnapModule.class);
         if (holeSnapModule != null && holeSnapModule.isEnabled() && (Boolean)holeSnapModule.stepSetting.getValue()) {
            mc.player.getAttributeInstance(EntityAttributes.STEP_HEIGHT).setBaseValue((double)((Float)holeSnapModule.heightSetting.getValue()).floatValue());
         } else {
            mc.player.getAttributeInstance(EntityAttributes.STEP_HEIGHT).setBaseValue((double)this.amount);
         }
      }
   }

   @Override
   public void onTick() {
      if (!isNotInGame()) {
         mc.player.getAttributeInstance(EntityAttributes.STEP_HEIGHT).setBaseValue((double)((Float)this.heightSetting.getValue()).floatValue());
      }
   }

   public float getAmount() {
      return this.amount;
   }

   private boolean heightVisibility(Float value) {
      return this.modeSetting.getValue() != VanillaMode.NORMAL;
   }
}
