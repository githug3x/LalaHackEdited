package mixin.entity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.player.SkinTextures;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import lalahack.mod.modules.client.SkinModule;

@Mixin({AbstractClientPlayerEntity.class})
public abstract class MixinAbstractClientPlayerSkin {
   @Inject(
      method = {"getSkin"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void lalahack$skin(CallbackInfoReturnable callbackInfoReturnable) {
      SkinModule skinModule = SkinModule.getSkinModule();
      if (skinModule != null && skinModule.isEnabled() && MinecraftClient.getInstance().player == (Object)this) {
         SkinTextures skinTextures = (SkinTextures)callbackInfoReturnable.getReturnValue();
         boolean flag = skinModule.isSkinActive() && skinModule.isTextureReady();
         boolean flag2 = skinModule.isCapeEnabled();
         callbackInfoReturnable.setReturnValue(
            new SkinTextures(
               flag ? skinModule.getSkinTextureAsset() : skinTextures.body(),
               flag2 ? skinModule.getCapeTextureAsset() : skinTextures.cape(),
               flag2 ? skinModule.getCapeTextureAsset() : skinTextures.elytra(),
               flag ? skinModule.getPlayerSkinType() : skinTextures.model(),
               skinTextures.secure()
            )
         );
      }
   }
}
