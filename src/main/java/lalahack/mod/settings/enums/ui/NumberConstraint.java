package lalahack.mod.settings.enums.ui;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
public interface NumberConstraint {
   void checkNumber(StringReader reader, Number number) throws CommandSyntaxException;
}
