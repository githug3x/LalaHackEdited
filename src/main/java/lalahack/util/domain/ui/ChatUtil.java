package lalahack.util.domain.ui;

import net.minecraft.util.Formatting;
import net.minecraft.text.Text;
import net.minecraft.text.Style;
import net.minecraft.client.gui.hud.ChatHudLine;
import net.minecraft.text.MutableText;
import net.minecraft.network.message.MessageSignatureData;
import net.minecraft.client.gui.hud.MessageIndicator;
import lalahack.api.network.MessageKey;
import lalahack.api.runtime.Globals;
import lalahack.mod.commands.base.Command;
import lalahack.util.gui.TextFormatter;
public class ChatUtil {
   public static MutableText emptyChatText() {
      return prefixChatText((Text)null);
   }

   public static MutableText literalChatText(String text) {
      return formattedChatText(text, new Object[0]);
   }

   public static MutableText formattedChatText(String text, Object[] value) {
      return prefixChatText(TextFormatter.format(text, value));
   }

   public static MutableText prefixChatText(Text text) {
      MutableText message = Text.empty()
         .setStyle(Style.EMPTY.withColor(Formatting.GRAY))
         .append(Text.literal("<"))
         .append(getChatPrefix())
         .append(Text.literal(">"));
      if (text != null) {
         message.append(" ").append(text);
      }

      return message;
   }

   public static void removeMessageText(Text text, MessageKey messageKey) {
      removeMessage(prefixChatText(text), messageKey);
   }

   public static void removeMessage(Text text, MessageKey messageKey) {
      if (!Command.isNotInGame()) {
         ChatHudMessageAccess chatHudMessageAccess = (ChatHudMessageAccess)Globals.mc.inGameHud.getChatHud();
         MessageSignatureData messageSignatureData = new MessageSignatureData(messageKey.getByteArray());
         chatHudMessageAccess.lalahack$removeMessage(messageSignatureData);
         chatHudMessageAccess.lalahack$addMessage(new ChatHudLine(Globals.mc.inGameHud.getTicks(), text, messageSignatureData, createMessageIndicator()));
      }
   }

   public static Text getChatPrefix() {
      return Text.empty().withColor(lalahack.LaLaHack.themeColor.getRgb()).append("lalahack.LaLaHack");
   }

   private static MessageIndicator createMessageIndicator() {
      return new MessageIndicator(lalahack.LaLaHack.themeColor.getRgb(), null, null, null);
   }
}
