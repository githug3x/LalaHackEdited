package lalahack.mod.modules.misc;

import bichi.event.system.Subscribe;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.EntityHitResult;
import lalahack.api.events.input.MouseButtonEvent;
import lalahack.mod.commands.base.Command;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.misc.render.LhColors;
import lalahack.util.types.settings.Setting;
public class FriendModule extends Module {
   public static FriendModule INSTANCE;
   public final Setting<Boolean> sendMessageSetting = this.addBoolean("SendMessage", false);
   public final Setting<Boolean> mCFSetting = this.addBoolean("MCF", true);

   public FriendModule() {
      super("Friend", "Manage friends with mouse targeting.", Category.MISC);
      INSTANCE = this;
   }

   @Override
   public int getEventPriority(Class type) {
      return type == MouseButtonEvent.class ? 100 : 0;
   }

   public static boolean isFriendByName(String text) {
      return lalahack.LaLaHack.friendManager != null && lalahack.LaLaHack.friendManager.isFriendByName(text);
   }

   public static boolean isMiddleClickFriendEnabled() {
      return INSTANCE != null && (Boolean)INSTANCE.enabled.getValue();
   }

   @Subscribe
   private void onMouseButtonEvent(MouseButtonEvent mouseButtonEvent) {
      if ((Boolean)this.mCFSetting.getValue() && !isNotInGame() && mc.currentScreen == null && mouseButtonEvent.getCountValue2() == 1) {
         if (mouseButtonEvent.getCountValue() == 2) {
            PlayerEntity player = this.getTargetedPlayer();
            if (player != null) {
               String text = player.getGameProfile().name();
               boolean flag = lalahack.LaLaHack.friendManager.isFriendName(text);
               if (!flag && lalahack.LaLaHack.friendManager.addFriend(text)) {
                  Command.notify("{aqua} %s has been friended.", LhColors.constantValue, new Object[]{text});
                  sendAddedMessage(text);
                  mouseButtonEvent.cancel();
               } else if (mouseButtonEvent.getCountValue() == 2 && flag) {
                  lalahack.LaLaHack.friendManager.removeFriend(text);
                  Command.notify("{red} %s has been unfriended.", LhColors.constantValue, new Object[]{text});
                  mouseButtonEvent.cancel();
               }
            }
         }
      }
   }

   private PlayerEntity getTargetedPlayer() {
      Entity entity = mc.targetedEntity;
      if (!(entity instanceof PlayerEntity) && mc.crosshairTarget instanceof EntityHitResult entityHitResult) {
         entity = entityHitResult.getEntity();
      }

      if (entity instanceof PlayerEntity player2 && player2 != mc.player) {
         return player2;
      }

      return null;
   }

   public static void sendAddedMessage(String text) {
      if (INSTANCE != null
         && INSTANCE.isEnabled()
         && (Boolean)INSTANCE.sendMessageSetting.getValue()
         && text != null
         && !text.isBlank()
         && mc.getNetworkHandler() != null) {
         mc.getNetworkHandler().sendChatCommand("msg " + text + " I Just Added You As Friend On lalahack.LaLaHack\uff01");
      }
   }
}
