package mixin.inventory;

import net.minecraft.screen.ScreenHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({ScreenHandler.class})
public interface AccessorAbstractContainerMenu {
   @Mutable
   @Accessor("revision")
   void lalahack$setStateId(int value);
}
