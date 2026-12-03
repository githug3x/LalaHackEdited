package lalahack.mod.modules.movement;

import net.minecraft.util.PlayerInput;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.domain.movement.AimStyle;
import lalahack.util.types.settings.Setting;
public class SprintModule extends Module {
   public final Setting<AimStyle> modeSetting = this.addEnum("Mode", AimStyle.Legit);
   public final Setting<Boolean> omniSetting = this.addBoolean("Omni", false);

   public SprintModule() {
      super("Sprint", "Modifies sprint", Category.MOVEMENT);
   }

   @Override
   public void onTick() {
      if (!isNotInGame()
         && mc.currentScreen == null
         && !mc.player.isGliding()
         && !mc.player.isTouchingWater()
         && !mc.player.isInLava()) {
         PlayerInput playerInput = mc.player.input.playerInput;
         boolean flag = playerInput.forward();
         boolean flag2 = flag || playerInput.backward() || playerInput.left() || playerInput.right();
         boolean flag3 = this.modeSetting.getValue() == AimStyle.Rage ? flag2 : (this.modeSetting.getValue() == AimStyle.Directional ? flag2 : flag);
         if ((Boolean)this.omniSetting.getValue()) {
            flag3 = flag2;
         }

         mc.player.setSprinting(flag3 && !mc.player.isSneaking() && mc.player.getHungerManager().canSprint());
      }
   }
}
