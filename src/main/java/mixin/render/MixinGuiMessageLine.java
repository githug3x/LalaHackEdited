package mixin.render;
import net.minecraft.client.gui.hud.ChatHudLine.Visible;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import lalahack.util.domain.ui.ChatLineAnimAccessor;

@Mixin({net.minecraft.client.gui.hud.ChatHudLine.Visible.class})
public class MixinGuiMessageLine implements ChatLineAnimAccessor {
   @Unique
   private final long lalahack$animStart = System.currentTimeMillis();

   @Override
   public long lalahack$getAnimStart() {
      return this.lalahack$animStart;
   }
}
