package lalahack.mod.commands.base;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import lalahack.api.network.MessageKey;
import lalahack.mod.settings.enums.ui.Configurable;
import lalahack.util.domain.ui.ChatUtil;
import lalahack.util.gui.TextFormatter;
import lalahack.util.misc.render.LhColors;

public abstract class Command extends Configurable {
   private final String[] stringArray;
   private String label = "No description was provided for this command.";

   public Command(String[] names) {
      super(names[0]);
      this.stringArray = names;
   }

   public abstract void createArgumentBuilder(LiteralArgumentBuilder builder);

   protected int showError(String text, Object[] value) {
      notify(text, LhColors.formattedMessageKey, value);
      return -1;
   }

   protected int getSuccessCode() {
      return 1;
   }

   protected int sendError(String text, Object[] value) {
      notify("{red} " + text, LhColors.errorMessageKey, value);
      return -1;
   }

   protected int getDefaultReturn() {
      return 0;
   }

   public String[] getStringArray() {
      return this.stringArray;
   }

   protected void setLabel(String text) {
      this.label = text;
   }

   public String getLabel() {
      return this.label;
   }

   public boolean isAlwaysAvailable() {
      return true;
   }

   public static void notifyFormatted(String text, MessageKey messageKey) {
      if (text != null) {
         ChatUtil.removeMessageText(TextFormatter.format(text, new Object[0]), messageKey);
      }
   }

   public static void notify(String text, MessageKey messageKey, Object[] value) {
      if (text != null) {
         ChatUtil.removeMessageText(TextFormatter.format(text, value), messageKey);
      }
   }

   public static LiteralArgumentBuilder literal(String text) {
      return LiteralArgumentBuilder.literal(text);
   }

   public static RequiredArgumentBuilder argument(String text, ArgumentType argumentType) {
      return RequiredArgumentBuilder.argument(text, argumentType);
   }
}
