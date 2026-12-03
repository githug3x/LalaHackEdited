package mixin.entity;
import net.minecraft.client.network.OtherClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import lalahack.util.network.RemotePredictionState;
import lalahack.util.network.RemotePredictionStateAccessor;

@Mixin({OtherClientPlayerEntity.class})
public abstract class MixinRemotePlayerPrediction implements RemotePredictionStateAccessor {
   @Unique
   private final RemotePredictionState lalahack$remotePredictionState = new RemotePredictionState();

   @Override
   public RemotePredictionState lalahack$getRemotePredictionState() {
      return this.lalahack$remotePredictionState;
   }
}
