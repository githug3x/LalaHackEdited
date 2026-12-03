package lalahack.util.domain.ui;

import net.minecraft.client.gui.hud.ChatHudLine;
import net.minecraft.network.message.MessageSignatureData;
public interface ChatHudMessageAccess {
   void lalahack$addMessage(ChatHudLine line);

   void lalahack$removeMessage(MessageSignatureData signature);
}
