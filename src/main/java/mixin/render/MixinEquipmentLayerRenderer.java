package mixin.render;
import net.minecraft.client.render.entity.equipment.EquipmentRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import lalahack.mod.modules.render.NoRenderModule;

@Mixin({EquipmentRenderer.class})
public class MixinEquipmentLayerRenderer {
   @Redirect(
      method = {"render(Lnet/minecraft/client/render/entity/equipment/EquipmentModel$LayerType;Lnet/minecraft/registry/RegistryKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;ILnet/minecraft/util/Identifier;II)V"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/item/ItemStack;hasGlint()Z"
      )
   )
   private boolean lalahack$noArmorGlint(ItemStack stack) {
      NoRenderModule noRenderModule = NoRenderModule.getNoRenderModule();
      return noRenderModule != null && NoRenderModule.isSettingActive(noRenderModule.armorGlintSetting) ? false : stack.hasGlint();
   }

   @Redirect(
      method = {"render(Lnet/minecraft/client/render/entity/equipment/EquipmentModel$LayerType;Lnet/minecraft/registry/RegistryKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;ILnet/minecraft/util/Identifier;II)V"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/item/ItemStack;get(Lnet/minecraft/component/ComponentType;)Ljava/lang/Object;"
      )
   )
   private Object lalahack$noArmorTrim(ItemStack stack, ComponentType componentType) {
      NoRenderModule noRenderModule = NoRenderModule.getNoRenderModule();
      return componentType == DataComponentTypes.TRIM && noRenderModule != null && NoRenderModule.isSettingActive(noRenderModule.armorTrimSetting) ? null : stack.get(componentType);
   }
}
