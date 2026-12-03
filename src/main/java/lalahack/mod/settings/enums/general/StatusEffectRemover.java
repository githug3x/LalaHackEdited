package lalahack.mod.settings.enums.general;

import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.network.packet.s2c.play.EntityAttributesS2CPacket;
import net.minecraft.client.MinecraftClient;
import lalahack.api.events.input.ChatSendEvent;
import lalahack.api.runtime.Globals;
import lalahack.mod.modules.misc.ChatModule;
import lalahack.mod.modules.player.NoEffectModule;
import lalahack.util.render.cache.IndicatorColor;
public class StatusEffectRemover {
   public static void onAttributesUpdatePacket(EntityAttributesS2CPacket entityAttributesS2CPacket) {
      MinecraftClient client = MinecraftClient.getInstance();
      if (NoEffectModule.isSlownessEnabled() && client.player != null && entityAttributesS2CPacket.getEntityId() == client.player.getId()) {
         StatusEffects.SLOWNESS.value().onRemoved(client.player.getAttributes());
      }
   }

   public static boolean onChatSend(String text) {
      return Globals.eventBus.post(new ChatSendEvent(text));
   }

   public static String formatChatMessage(String text) {
      ChatModule chatModule = (ChatModule)lalahack.LaLaHack.moduleManager.getModule(ChatModule.class);
      if (chatModule != null && chatModule.isEnabled() && !text.startsWith("/") && !text.startsWith(".")) {
         if ((Boolean)chatModule.prefixSetting.getValue()) {
            String text2 = ((IndicatorColor)chatModule.prefixModeSetting.getValue()).getLabel();
            if (!text.startsWith("!") && !text.startsWith(">")) {
               text = text2 + text;
            }
         }

         if ((Boolean)chatModule.suffixSetting.getValue()) {
            text = text + ChatModule.suffixLabel;
         }
      }

      return text;
   }
}
