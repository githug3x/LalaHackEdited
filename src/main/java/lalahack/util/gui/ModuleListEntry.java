package lalahack.util.gui;

import lalahack.mod.modules.support.Module;
import lalahack.util.types.enums.AnimationMode;

public class ModuleListEntry {
   public String label;
   public String moduleName;
   public String infoSuffix;
   public boolean flagValue;
   public float amount;
   private long timeValue;
   public ModuleListEntry(Module now) {
      this.updateFromModule(now);
      this.timeValue = System.currentTimeMillis();
   }

   public void updateFromModule(Module module) {
      this.moduleName = module.getResolvedName();
      String text = module.getDisplayInfo();
      this.infoSuffix = text != null && !text.isBlank() ? " [" + text + "]" : null;
      this.label = this.infoSuffix == null ? this.moduleName : this.moduleName + this.infoSuffix;
   }

   public void updateAnimation(boolean flag, AnimationMode animationMode, long time) {
      long time2 = Math.max(0L, time - this.timeValue);
      this.timeValue = time;
      this.flagValue = flag;
      float value = flag ? 1.0F : 0.0F;
      if (animationMode == AnimationMode.NONE) {
         this.amount = value;
      } else {
         float value2 = Math.min(1.0F, (float)time2 / 180.0F);
         if (this.amount < value) {
            this.amount = Math.min(value, this.amount + value2);
         } else if (this.amount > value) {
            this.amount = Math.max(value, this.amount - value2);
         }
      }
   }
}
