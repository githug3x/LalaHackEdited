package lalahack.mod.modules.movement;

import net.minecraft.client.gui.screen.ChatScreen;
import org.lwjgl.glfw.GLFW;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.types.settings.Setting;
public class InvMoveModule extends Module {
   public final Setting<Boolean> inventorySetting = this.addBoolean("Inventory", true);

   public InvMoveModule() {
      super("InvMove", "Allows movement while in inventory", Category.MOVEMENT);
   }

   @Override
   public void onTick() {
      if (mc.currentScreen != null && !(mc.currentScreen instanceof ChatScreen) && (Boolean)this.inventorySetting.getValue()) {
         long time = mc.getWindow().getHandle();
         mc.options.forwardKey.setPressed(GLFW.glfwGetKey(time, 87) == 1);
         mc.options.backKey.setPressed(GLFW.glfwGetKey(time, 83) == 1);
         mc.options.leftKey.setPressed(GLFW.glfwGetKey(time, 65) == 1);
         mc.options.rightKey.setPressed(GLFW.glfwGetKey(time, 68) == 1);
         mc.options.jumpKey.setPressed(GLFW.glfwGetKey(time, 32) == 1);
         mc.options.sprintKey.setPressed(GLFW.glfwGetKey(time, 341) == 1);
      }
   }
}
