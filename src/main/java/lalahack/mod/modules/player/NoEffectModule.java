package lalahack.mod.modules.player;

import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.types.settings.Setting;
public class NoEffectModule extends Module {
   public static NoEffectModule INSTANCE;
   public final Setting<Boolean> levitationSetting = this.addBoolean("Levitation", true);
   public final Setting<Boolean> slowFallingSetting = this.addBoolean("SlowFalling", true);
   public final Setting<Boolean> slownessSetting = this.addBoolean("Slowness", true);
   private boolean flagValue;

   public NoEffectModule() {
      super("NoEffect", "Disables selected movement effects locally.", Category.PLAYER);
      INSTANCE = this;
   }

   public static boolean isLevitationEnabled() {
      return INSTANCE != null && INSTANCE.isEnabled() && (Boolean)INSTANCE.levitationSetting.getValue();
   }

   public static boolean isSlowFallingEnabled() {
      return INSTANCE != null && INSTANCE.isEnabled() && (Boolean)INSTANCE.slowFallingSetting.getValue();
   }

   public static boolean isSlownessEnabled() {
      return INSTANCE != null && INSTANCE.isEnabled() && (Boolean)INSTANCE.slownessSetting.getValue();
   }

   @Override
   public void onTick() {
      if (isNotInGame()) {
         this.flagValue = false;
      } else {
         if ((Boolean)this.slownessSetting.getValue()) {
            this.removeSlownessEffect();
            this.flagValue = true;
         } else if (this.flagValue) {
            this.applySlownessEffect();
            this.flagValue = false;
         }
      }
   }

   @Override
   public void onDisable() {
      this.applySlownessEffect();
      this.flagValue = false;
   }

   private void removeSlownessEffect() {
      ((StatusEffect)StatusEffects.SLOWNESS.value()).onRemoved(mc.player.getAttributes());
   }

   private void applySlownessEffect() {
      if (!isNotInGame()) {
         StatusEffectInstance statusEffectInstance = mc.player.getStatusEffect(StatusEffects.SLOWNESS);
         if (statusEffectInstance != null) {
            ((StatusEffect)StatusEffects.SLOWNESS.value()).onApplied(mc.player.getAttributes(), statusEffectInstance.getAmplifier());
         }
      }
   }
}
