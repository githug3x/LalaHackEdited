package lalahack.mod.commands.client;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.awt.Color;
import net.minecraft.util.Formatting;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.ClickEvent.SuggestCommand;
import net.minecraft.text.Text;
import net.minecraft.text.Style;
import net.minecraft.text.MutableText;
import lalahack.mod.commands.base.Command;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Keybind;
import lalahack.util.domain.ui.ChatUtil;
import lalahack.util.misc.render.LhColors;
import lalahack.util.render.cache.LhColorArgumentType;
import lalahack.util.types.commands.KeybindArgumentType;
import lalahack.util.types.commands.LhEnumArgumentType;
import lalahack.util.types.commands.NumberArgumentType;
import lalahack.util.types.settings.Setting;
public class ModuleCommand extends Command {
   private final Module module;

   public ModuleCommand(Module module2) {
      super(new String[]{module2.getName().toLowerCase()});
      this.setLabel("Command line configuration implementation for \"" + module2.getName() + "\"");
      this.module = module2;
   }

   @Override
   public void createArgumentBuilder(LiteralArgumentBuilder literalArgumentBuilder) {
      this.registerDefaultExecutes(literalArgumentBuilder);

      for (Setting setting : this.module.getSettings()) {
         Class type = setting.getDefaultValue().getClass();
         if (Boolean.class.isAssignableFrom(type)) {
            this.registerBooleanArgument(literalArgumentBuilder, setting);
         } else if (Keybind.class.isAssignableFrom(type)) {
            this.registerKeybindArgument(literalArgumentBuilder, setting);
         } else if (Number.class.isAssignableFrom(type)) {
            this.registerNumberArgument(literalArgumentBuilder, setting);
         } else if (Enum.class.isAssignableFrom(type)) {
            this.registerEnumArgument(literalArgumentBuilder, setting);
         } else if (String.class.isAssignableFrom(type)) {
            this.registerStringArgument(literalArgumentBuilder, setting);
         } else if (Color.class.isAssignableFrom(type)) {
            this.registerColorArgument(literalArgumentBuilder, setting);
         }
      }
   }

   private void registerDefaultExecutes(LiteralArgumentBuilder literalArgumentBuilder) {
      literalArgumentBuilder.executes(this::executeListSettings);
   }

   private void registerColorArgument(LiteralArgumentBuilder literalArgumentBuilder, Setting setting) {
      literalArgumentBuilder.then(
         Command.literal(setting.getName().toLowerCase())
            .then(Command.argument("value", LhColorArgumentType.createLhColorArgumentType()).executes(context -> this.executeSetColor(setting, context)))
      );
   }

   private void registerStringArgument(LiteralArgumentBuilder literalArgumentBuilder, Setting setting) {
      literalArgumentBuilder.then(
         Command.literal(setting.getName().toLowerCase())
            .then(Command.argument("value", StringArgumentType.greedyString()).executes(context -> this.executeSetString(setting, context)))
      );
   }

   private void registerEnumArgument(LiteralArgumentBuilder literalArgumentBuilder, Setting setting) {
      Class type = ((Enum)setting.getDefaultValue()).getClass();
      literalArgumentBuilder.then(
         Command.literal(setting.getName().toLowerCase())
            .then(Command.argument("value", LhEnumArgumentType.createLhEnumArgumentType(type)).executes(context -> this.executeSetEnum(setting, context)))
      );
   }

   private void registerNumberArgument(LiteralArgumentBuilder literalArgumentBuilder, Setting setting) {
      Class type = ((Number)setting.getDefaultValue()).getClass();
      literalArgumentBuilder.then(
         Command.literal(setting.getName().toLowerCase())
            .then(
               Command.argument(
                     "value", NumberArgumentType.createNumberArgumentType(type, NumberArgumentType.createNumberConstraint((Number)setting.getMin(), (Number)setting.getMax()))
                  )
                  .executes(context -> this.executeSetNumber(setting, type, context))
            )
      );
   }

   private void registerBooleanArgument(LiteralArgumentBuilder literalArgumentBuilder, Setting setting) {
      literalArgumentBuilder.then(
         Command.literal(setting.getName().toLowerCase())
            .then(Command.argument("value", BoolArgumentType.bool()).executes(context -> this.executeSetBoolean(setting, context)))
      );
   }

   private void registerKeybindArgument(LiteralArgumentBuilder literalArgumentBuilder, Setting setting) {
      literalArgumentBuilder.then(
         Command.literal(setting.getName().toLowerCase())
            .then(Command.argument("value", KeybindArgumentType.createKeybindArgumentType()).executes(context -> this.executeSetKeybind(setting, context)))
      );
   }

   private int showError(Setting setting) {
      return this.showError("Set %s.%s to %s", new Object[]{this.module.getName(), setting.getName(), setting.getValue()});
   }

   private static ClickEvent createSuggestClickEvent(String text) {
      return new net.minecraft.text.ClickEvent.SuggestCommand(lalahack.LaLaHack.commandManager.getLabel() + text);
   }

   private static Style applySettingStyle(Setting setting, Style style) {
      Object value = java.util.Objects.requireNonNull(setting.getValue());
      if (value instanceof Boolean enabled) {
         return style.withColor(enabled ? Formatting.GREEN : Formatting.RED);
      }
      if (value instanceof Color color) {
         return style.withColor(color.getRGB());
      }
      return style.withColor(value instanceof Enum<?> ? Formatting.YELLOW : Formatting.WHITE);
   }

   @Override
   public boolean isAlwaysAvailable() {
      return false;
   }

   private int executeSetKeybind(Setting setting, CommandContext context) throws CommandSyntaxException {
      setting.setValue((Keybind)context.getArgument("value", Keybind.class));
      return this.showError(setting);
   }

   private int executeSetBoolean(Setting setting, CommandContext context) throws CommandSyntaxException {
      setting.setValue(BoolArgumentType.getBool(context, "value"));
      return this.showError(setting);
   }

   private int executeSetNumber(Setting setting, Class type, CommandContext context) throws CommandSyntaxException {
      setting.setValue(NumberArgumentType.getNumberArgument(type, context, "value"));
      return this.showError(setting);
   }

   private int executeSetEnum(Setting setting, CommandContext context) throws CommandSyntaxException {
      setting.setValue(LhEnumArgumentType.getEnum(context, "value"));
      return this.showError(setting);
   }

   private int executeSetString(Setting setting, CommandContext context) throws CommandSyntaxException {
      setting.setValue(StringArgumentType.getString(context, "value"));
      return this.showError(setting);
   }

   private int executeSetColor(Setting setting, CommandContext context) throws CommandSyntaxException {
      setting.setValue(LhColorArgumentType.getColor(context, "value"));
      Color color = (Color)setting.getValue();
      return this.showError(
         "Set %s.%s to RGB(%s, %s, %s)", new Object[]{this.module.getName(), setting.getName(), color.getRed(), color.getGreen(), color.getBlue()}
      );
   }

   private int executeListSettings(CommandContext context) throws CommandSyntaxException {
      MutableText message = Text.empty();
      message.append("[ ");
      message.append(
         Text.literal(this.module.getName()).styled(this::applyActiveStyle).styled(this::applySuggestStyle)
      );
      message.append(" ]");

      for (Setting setting : this.module.getSettings()) {
         message.append("\n");
         message.append(Text.literal(setting.getName() + ": ").formatted(Formatting.GRAY));
         message.append(Text.literal(setting.formatValue()).styled(style -> applySettingNameStyle(setting, style)));
      }

      ChatUtil.removeMessageText(message, LhColors.formattedMessageKey);
      return this.getSuccessCode();
   }

   private static Style applySettingNameStyle(Setting setting, Style style) {
      return applySettingStyle(setting, style);
   }

   private Style applySuggestStyle(Style style) {
      return style.withClickEvent(createSuggestClickEvent("toggle " + this.module.getName()));
   }

   private Style applyActiveStyle(Style style) {
      return style.withColor(this.module.isActive() ? Formatting.GREEN : Formatting.RED);
   }
}
