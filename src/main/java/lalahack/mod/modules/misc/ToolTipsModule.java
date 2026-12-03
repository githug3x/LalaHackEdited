package lalahack.mod.modules.misc;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.util.Hand;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.map.MapState;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.util.Identifier;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.component.type.MapIdComponent;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.component.DataComponentTypes;
import lalahack.api.events.render.Render2DEvent;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.types.settings.Setting;
public class ToolTipsModule extends Module {
   public static ToolTipsModule INSTANCE;
   public final Setting<Boolean> booleanSetting = this.addSetting(new Setting<>("Shulkers", true, "Show the 3x9 inventory preview when hovering a shulker box."));
   public final Setting<Boolean> mapsEnabled = this.addSetting(new Setting<>("Maps", true, "Show a 128x128 map preview when hovering a filled map."));
   public final Setting<Boolean> shulkerSpy = this.addSetting(new Setting<>("ShulkerSpy", true, "Show the contents of shulker boxes held by nearby players."));
   public final Setting<Boolean> includeOwnShulker = this.addSetting(new Setting<>("Own", true, "Include your own held shulker box in ShulkerSpy."));
   public final Setting<Double> doubleSetting = this.addSetting(new Setting<>("Range", 8.0, 2.0, 32.0, "Maximum distance used by ShulkerSpy."));

   public ToolTipsModule() {
      super("ToolTips", "Earthhack item tooltip controls", Category.MISC);
      INSTANCE = this;
   }

   @Override
   public void onRender2D(Render2DEvent event) {
      if (!isNotInGame() && (Boolean)this.shulkerSpy.getValue()) {
         byte value = 5;
         int index = mc.getWindow().getScaledHeight() / 2;

         for (PlayerEntity player : mc.world.getPlayers()) {
            if ((player != mc.player || (Boolean)this.includeOwnShulker.getValue())
               && !((double)player.distanceTo(mc.player) > (Double)this.doubleSetting.getValue())) {
               ItemStack stack = this.getHeldShulker(player);
               if (!stack.isEmpty()) {
                  ContainerComponent containerComponent = (ContainerComponent)stack.get(DataComponentTypes.CONTAINER);
                  if (containerComponent != null) {
                     event.getContext().drawText(mc.textRenderer, player.getName().getString() + "'s Shulker:", value, index, -1, true);
                     index += 10;

                     for (ItemStack stack2 : containerComponent.iterateNonEmpty()) {
                        event.getContext()
                           .drawText(mc.textRenderer, "  " + stack2.getCount() + "x " + stack2.getName().getString(), value, index, -5592406, true);
                        index += 10;
                     }

                     index += 4;
                  }
               }
            }
         }
      }
   }

   public static boolean renderShulkerTooltip(DrawContext context, ItemStack stack, int index, int index2) {
      ToolTipsModule toolTipsModule = INSTANCE;
      if (toolTipsModule != null && toolTipsModule.isEnabled() && (Boolean)toolTipsModule.booleanSetting.getValue() && isShulkerBox(stack)) {
         ContainerComponent containerComponent = (ContainerComponent)stack.get(DataComponentTypes.CONTAINER);
         int index3 = index + 12;
         int index4 = index2 + 12;
         context.fill(index3 - 3, index4 - 13, index3 + 170, index4 + 61, -535818224);
         context.drawStrokedRectangle(index3 - 3, index4 - 13, 173, 74, -8367873);
         context.drawText(mc.textRenderer, stack.getName(), index3, index4 - 10, -1, true);
         int count = 0;
         if (containerComponent != null) {
            for (ItemStack stack2 : containerComponent.iterateNonEmpty()) {
               int index5 = index3 + count % 9 * 18;
               int index6 = index4 + count / 9 * 18;
               context.drawItem(stack2, index5, index6);
               context.drawStackOverlay(mc.textRenderer, stack2, index5, index6);
               if (++count >= 27) {
                  break;
               }
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public static void renderMapTooltip(DrawContext context, ItemStack stack, int index, int index2) {
      ToolTipsModule toolTipsModule = INSTANCE;
      if (toolTipsModule != null && toolTipsModule.isEnabled() && (Boolean)toolTipsModule.mapsEnabled.getValue() && stack.isOf(Items.FILLED_MAP) && mc.world != null
         )
       {
         MapIdComponent mapIdComponent = (MapIdComponent)stack.get(DataComponentTypes.MAP_ID);
         if (mapIdComponent != null) {
            MapState mapState = mc.world.getMapState(mapIdComponent);
            if (mapState != null) {
               Identifier id = mc.getMapTextureManager().getTextureId(mapIdComponent, mapState);
               int index3 = Math.min(index + 12, mc.getWindow().getScaledWidth() - 132);
               int index4 = Math.min(index2 + 12, mc.getWindow().getScaledHeight() - 132);
               context.fill(index3 - 3, index4 - 3, index3 + 131, index4 + 131, -535818224);
               context.drawStrokedRectangle(index3 - 3, index4 - 3, 134, 134, -8367873);
               context.drawTexture(RenderPipelines.GUI_TEXTURED, id, index3, index4, 0.0F, 0.0F, 128, 128, 128, 128, 128, 128);
            }
         }
      }
   }

   private ItemStack getHeldShulker(PlayerEntity player) {
      ItemStack stack = player.getStackInHand(Hand.MAIN_HAND);
      if (isShulkerBox(stack)) {
         return stack;
      } else {
         ItemStack stack2 = player.getStackInHand(Hand.OFF_HAND);
         return isShulkerBox(stack2) ? stack2 : ItemStack.EMPTY;
      }
   }

   private static boolean isShulkerBox(ItemStack stack) {
      return !stack.isEmpty() && stack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof ShulkerBoxBlock;
   }
}
