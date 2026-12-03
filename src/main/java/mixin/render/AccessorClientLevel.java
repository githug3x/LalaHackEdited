package mixin.render;

import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.PendingUpdateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({ClientWorld.class})
public interface AccessorClientLevel {
   @Accessor("pendingUpdateManager")
   PendingUpdateManager lalahack$getBlockStatePredictionHandler();
}
