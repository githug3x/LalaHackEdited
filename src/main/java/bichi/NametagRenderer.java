package bichi;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.util.math.Vec3d;
import net.minecraft.text.Text;
import net.minecraft.text.Style;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer.TextLayerType;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.text.MutableText;
import net.minecraft.text.OrderedText;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.entity.EntityAttachmentType;
import java.awt.Color;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import lalahack.LaLaHack;
import lalahack.mod.gui.text.CustomFontRenderer;
import lalahack.mod.modules.render.NametagsModule;
import lalahack.mod.modules.render.NoRenderModule;
import lalahack.util.domain.common.integration.NametagRenderBridge;
public final class NametagRenderer {
   private NametagRenderer() {
   }

   public static Object remapWitheredVariant(Object object) {
      NoRenderModule noRenderModule = NoRenderModule.getNoRenderModule();
      if (noRenderModule != null && NoRenderModule.isSettingActive(noRenderModule.witherHeartsSetting) && object instanceof Enum value) {
         if (!"WITHERED".equals(value.name())) {
            return object;
         } else {
            Object[] value2 = value.getDeclaringClass().getEnumConstants();
            if (value2 == null) {
               return object;
            } else {
               for (Object object2 : value2) {
                  if (object2 instanceof Enum enumValue && "NORMAL".equals(enumValue.name())) {
                     return object2;
                  }
               }

               return object;
            }
         }
      } else {
         return object;
      }
   }

   public static boolean tryRenderNametag(PlayerEntityRenderState playerEntityRenderState, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, CameraRenderState cameraRenderState) {
      lalahack.mod.modules.render.NametagsModule nametagsModule = NametagsModule.nametagsModule;
      MinecraftClient client = MinecraftClient.getInstance();
      if (nametagsModule != null && nametagsModule.isEnabled() && client.world != null) {
         if (client.world.getEntityById(playerEntityRenderState.id) instanceof PlayerEntity player) {
            if (isNametagVisible(nametagsModule, client, player, playerEntityRenderState) && !NametagRenderBridge.shouldUseDeferredQueue()) {
               Vec3d vec = playerEntityRenderState.nameLabelPos;
               if (vec == null) {
                  vec = player.getAttachments().getPointNullable(EntityAttachmentType.NAME_TAG, 0, player.getLerpedYaw(1.0F));
               }

               if (vec == null) {
                  vec = new Vec3d(0.0, (double)player.getHeight(), 0.0);
               }

               matrices.push();
               matrices.translate(vec.x, vec.y + 0.5, vec.z);
               if ((Boolean)nametagsModule.verticalSetting.getValue()) {
                  matrices.multiply(cameraRenderState.orientation);
               } else {
                  matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-client.gameRenderer.getCamera().getYaw()));
               }

               float value = (float)Math.sqrt(Math.max(0.0, playerEntityRenderState.squaredDistanceToCamera));
               float value2 = value <= 8.0F ? 0.0245F : 0.0018F + 0.003F * value;
               float value3 = value2 * (Float)nametagsModule.scaleSetting.getValue();
               matrices.scale(value3, -value3, value3);
               Text text = buildNametagText(nametagsModule, client, player);
               renderCenteredText(nametagsModule, client, matrices, orderedRenderCommandQueue, text, 0.0F, playerEntityRenderState.light, true);
               if ((Boolean)nametagsModule.itemsSetting.getValue()) {
                  renderEquipmentRow(nametagsModule, client, matrices, orderedRenderCommandQueue, player, playerEntityRenderState.light);
               }

               matrices.pop();
               return true;
            } else {
               return true;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static boolean isNametagVisible(lalahack.mod.modules.render.NametagsModule nametagsModule, MinecraftClient client, PlayerEntity player, PlayerEntityRenderState playerEntityRenderState) {
      if (!(Boolean)nametagsModule.deadSetting.getValue() && !player.isAlive()) {
         return false;
      } else {
         if (player == client.player) {
            if (!(Boolean)nametagsModule.selfSetting.getValue()) {
               return false;
            }

            if (client.options.getPerspective().isFirstPerson()) {
               return false;
            }
         }

         return playerEntityRenderState.squaredDistanceToCamera <= 1.6777216E7;
      }
   }

   private static Text buildNametagText(lalahack.mod.modules.render.NametagsModule nametagsModule, MinecraftClient client, PlayerEntity player) {
      Integer integer = null;
      if ((Boolean)nametagsModule.otherSetting.getValue() && (Boolean)nametagsModule.latencySetting.getValue()) {
         PlayerListEntry playerListEntry = client.getNetworkHandler() == null ? null : client.getNetworkHandler().getPlayerListEntry(player.getUuid());
         if (playerListEntry != null) {
            integer = playerListEntry.getLatency();
         }
      }

      int count = 0;
      if ((Boolean)nametagsModule.otherSetting.getValue() && (Boolean)nametagsModule.totemsSetting.getValue() && LaLaHack.combatStats != null) {
         count = LaLaHack.combatStats.getKillCount(player);
      }

      MutableText message = Text.empty();
      if ((Boolean)nametagsModule.otherSetting.getValue() && (Boolean)nametagsModule.gamemodeSetting.getValue()) {
         appendColored(message, getGameModePrefix(player) + " ", -5592406);
      }

      String text = player.getGameProfile().name();

      if (LaLaHack.yegouListManager != null && LaLaHack.yegouListManager.isYegou(text)) {
         appendColored(message, "[\u91ce\u72d7] ", -43691);
      } else if (isCatGirlName(text)) {
         appendColored(message, "[\u732b\u5a18] ", -43521);
      }

      appendColored(message, text, getNametagColor(nametagsModule, player));
      if (!(Boolean)nametagsModule.otherSetting.getValue()) {
         return message;
      } else {
         if ((Boolean)nametagsModule.healthSetting.getValue()) {
            float value = player.getHealth() + player.getAbsorptionAmount();
            appendColored(message, " " + format(value), getHealthColor(value));
         }

         if ((Boolean)nametagsModule.latencySetting.getValue() && integer != null) {
            appendColored(message, " " + integer + "ms", getLatencyColor(integer));
         }

         if ((Boolean)nametagsModule.totemsSetting.getValue() && count > 0) {
            appendColored(message, " -" + count, getKillCountColor(count));
         }

         return message;
      }
   }

   private static void renderEquipmentRow(lalahack.mod.modules.render.NametagsModule nametagsModule, MinecraftClient client, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, PlayerEntity player, int index) {
      List list = collectEquipmentItems(nametagsModule, player);
      if (!list.isEmpty()) {
         float value = measureItemSlotSize(nametagsModule, client);
         float size = (float)(-list.size()) * value * 0.5F;
         float amount = -19.0F;

         for (int i = 0; i < list.size(); i++) {
            ItemStack stack = (ItemStack)list.get(i);
            float value2 = size + (float)i * value + (value - 16.0F) * 0.5F;
            renderItemModel(client, matrices, orderedRenderCommandQueue, player, stack, value2, amount);
            renderItemDecorations(nametagsModule, client, matrices, orderedRenderCommandQueue, stack, value2, amount, index);
         }

         if ((Boolean)nametagsModule.nameSetting.getValue() && !player.getMainHandStack().isEmpty()) {
            renderCenteredText(nametagsModule, client, matrices, orderedRenderCommandQueue, player.getMainHandStack().getName(), -31.0F, index, false);
         }
      }
   }

   private static List collectEquipmentItems(lalahack.mod.modules.render.NametagsModule list, PlayerEntity list2) {
      ArrayList list3 = new ArrayList(6);
      if ((Boolean)list.handsSetting.getValue() && !list2.getMainHandStack().isEmpty()) {
         list3.add(list2.getMainHandStack());
      }

      addIfNotEmpty(list3, list2.getEquippedStack(EquipmentSlot.HEAD));
      addIfNotEmpty(list3, list2.getEquippedStack(EquipmentSlot.CHEST));
      addIfNotEmpty(list3, list2.getEquippedStack(EquipmentSlot.LEGS));
      addIfNotEmpty(list3, list2.getEquippedStack(EquipmentSlot.FEET));
      if ((Boolean)list.handsSetting.getValue() && !list2.getOffHandStack().isEmpty()) {
         list3.add(list2.getOffHandStack());
      }

      return list3;
   }

   private static float measureItemSlotSize(lalahack.mod.modules.render.NametagsModule nametagsModule, MinecraftClient client) {
      int index = nametagsModule.durabilitySetting.getValue() ? Math.round(measureTextWidth(client, "100%")) : 0;
      if ((Boolean)nametagsModule.durabilitySetting.getValue() && (Boolean)nametagsModule.barSetting.getValue()) {
         index = Math.max(index, Math.round(measureTextWidth(client, "[#############]")));
      }

      return Math.max(16.0F, (float)index + 4.0F);
   }

   private static void renderItemModel(MinecraftClient client, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, PlayerEntity player, ItemStack stack, float value, float value2) {
      ItemRenderState itemRenderState = new ItemRenderState();
      client.getItemModelManager().updateForLivingEntity(itemRenderState, stack, ItemDisplayContext.GUI, player);
      matrices.push();
      matrices.translate(value + 8.0F, value2 + 8.0F, 0.0F);
      matrices.scale(16.0F, -16.0F, 16.0F);
      itemRenderState.render(matrices, orderedRenderCommandQueue, 15728880, OverlayTexture.DEFAULT_UV, 0);
      matrices.pop();
   }

   private static void renderItemDecorations(lalahack.mod.modules.render.NametagsModule nametagsModule, MinecraftClient client, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, ItemStack stack, float value, float value2, int index) {
      if (stack.getCount() > 1) {
         submitText(nametagsModule, client, matrices, orderedRenderCommandQueue, Text.literal(Integer.toString(stack.getCount())), value + 8.0F, value2 + 8.0F, index, false);
      }

      if ((Boolean)nametagsModule.durabilitySetting.getValue() && stack.isDamageable()) {
         int index2 = Math.max(0, stack.getMaxDamage() - stack.getDamage());
         int index3 = Math.round((float)index2 * 100.0F / (float)Math.max(1, stack.getMaxDamage()));
         int index4 = getDurabilityColor(index3);
         String text = index3 + "%";
         renderScaledString(nametagsModule, client, matrices, orderedRenderCommandQueue, text, value + 8.0F - measureTextWidth(client, text) * 0.5F, value2 - 8.0F, index, index4);
         if ((Boolean)nametagsModule.barSetting.getValue()) {
            int index5 = Math.max(0, Math.min(13, Math.round((float)index3 * 13.0F / 100.0F)));
            String text2 = "[" + "#".repeat(index5) + "-".repeat(13 - index5) + "]";
            renderScaledString(nametagsModule, client, matrices, orderedRenderCommandQueue, text2, value + 8.0F - measureTextWidth(client, text2) * 0.5F, value2 + 15.0F, index, index4);
         }
      }

      if ((Boolean)nametagsModule.enchantsSetting.getValue()) {
         List list = getEnchantmentLines(stack);

         for (int i = 0; i < list.size(); i++) {
            submitText(nametagsModule, client, matrices, orderedRenderCommandQueue, (Text)list.get(i), value + 2.0F, value2 - 10.0F - (float)i * 5.0F, index, false);
         }
      }
   }

   private static void renderScaledString(
      lalahack.mod.modules.render.NametagsModule nametagsModule, MinecraftClient client, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, String text, float value, float value2, int index, int index2
   ) {
      if (LaLaHack.fontManager == null) {
         submitText(nametagsModule, client, matrices, orderedRenderCommandQueue, styledText(text, index2), value, value2, index, false);
      } else {
         CustomFontRenderer customFontRenderer = LaLaHack.fontManager.getFontRenderer();
         matrices.push();
         matrices.translate(value, value2, 0.0F);
         matrices.scale(0.25F, 0.25F, 1.0F);
         customFontRenderer.drawStringQueued(NametagRenderBridge.getCombinedMatrix(matrices), NametagRenderBridge.getRenderQueue(orderedRenderCommandQueue), text, 0.0F, 0.0F, index2, false);
         matrices.pop();
      }
   }

   private static void renderCenteredText(lalahack.mod.modules.render.NametagsModule nametagsModule, MinecraftClient client, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, Text text, float value, int index, boolean flag) {
      int index2 = client.textRenderer.getWidth(text);
      submitText(nametagsModule, client, matrices, orderedRenderCommandQueue, text, (float)(-index2) / 2.0F, value, index, flag);
   }

   private static void submitText(
      lalahack.mod.modules.render.NametagsModule nametagsModule, MinecraftClient client, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, Text text, float value, float value2, int index, boolean flag
   ) {
      OrderedText orderedText = text.asOrderedText();
      matrices = NametagRenderBridge.getCombinedMatrix(matrices);
      orderedRenderCommandQueue = NametagRenderBridge.getRenderQueue(orderedRenderCommandQueue);
      orderedRenderCommandQueue.submitText(
         matrices,
         value,
         value2,
         orderedText,
         flag && (Boolean)nametagsModule.shadowSetting.getValue(),
         net.minecraft.client.font.TextRenderer.TextLayerType.SEE_THROUGH,
         index,
         -1,
         flag ? ((Color)nametagsModule.backgroundSetting.getValue()).getRGB() : 0,
         0
      );
      if (flag) {
         Color color = (Color)nametagsModule.outlineSetting.getValue();
         int index2 = Math.round((float)color.getAlpha() * Math.min(1.0F, (Float)nametagsModule.widthSetting.getValue()));
         int index3 = index2 == 0 ? 0 : index2 << 24 | color.getRGB() & 16777215;
         if (index3 != 0) {
            int index4 = Math.max(0, Math.round((Float)nametagsModule.widthSetting.getValue() - 1.0F));

            for (int i = -index4; i <= index4; i++) {
               for (int j = -index4; j <= index4; j++) {
                  orderedRenderCommandQueue.submitText(matrices, value + (float)i, value2 + (float)j, orderedText, false, net.minecraft.client.font.TextRenderer.TextLayerType.SEE_THROUGH, index, -1, 0, index3);
               }
            }
         }
      }
   }

   private static List getEnchantmentLines(ItemStack list) {
      ArrayList list2 = new ArrayList();
      if (list.getEnchantments().isEmpty()) {
         return list2;
      } else {
         int count = 0;

         for (Object2IntMap.Entry entry : list.getEnchantments().getEnchantmentEntries()) {
            if (count >= 4) {
               list2.add(Text.literal("..."));
               break;
            }

            list2.add(Text.literal(getEnchantmentAbbreviation((RegistryEntry)entry.getKey(), entry.getIntValue())));
            count++;
         }

         return list2;
      }
   }

   private static void appendColored(MutableText message, String text, int index) {
      message.append(styledText(text, index));
   }

   private static Text styledText(String text, int index) {
      return Text.literal(text).styled(style -> applyStyleColor(index, style));
   }

   private static String getGameModePrefix(PlayerEntity player) {
      if (player.isCreative()) {
         return "[C]";
      } else {
         return player.isSpectator() ? "[SP]" : "[S]";
      }
   }

   private static String format(float value) {
      return String.format(Locale.ROOT, "%.1f", value);
   }

   public static boolean isCatGirlName(String text) {
      return "DPisGOD".equalsIgnoreCase(text);
   }

   private static int getNametagColor(lalahack.mod.modules.render.NametagsModule nametagsModule, PlayerEntity player) {
      if (isCatGirlName(player.getGameProfile().name())) {
         return -43521;
      } else {
         return LaLaHack.friendManager != null && LaLaHack.friendManager.isFriend(player)
            ? ((Color)nametagsModule.friendColorSetting.getValue()).getRGB()
            : ((Color)nametagsModule.playerColorSetting.getValue()).getRGB();
      }
   }

   private static int getHealthColor(float value) {
      float value2 = Math.max(0.0F, Math.min(1.0F, value / 20.0F));
      return Color.HSBtoRGB(value2 / 3.0F, 0.9F, 1.0F) | 0xFF000000;
   }

   private static int getLatencyColor(int index) {
      return index < 100 ? -11141291 : (index < 300 ? -171 : -43691);
   }

   private static int getKillCountColor(int index) {
      return index <= 5 ? -11141291 : (index <= 10 ? -22016 : -43691);
   }

   private static int getDurabilityColor(int index) {
      float value = Math.max(0.0F, Math.min(1.0F, (float)index / 100.0F)) / 3.0F;
      return Color.HSBtoRGB(value, 1.0F, 1.0F) | 0xFF000000;
   }

   private static String getEnchantmentAbbreviation(RegistryEntry registryEntry, int index) {
      String text = ((Enchantment)registryEntry.value()).description().getString();
      StringBuilder stringBuilder = new StringBuilder(3);

      for (String text2 : text.split("\\s+")) {
         if (!text2.isEmpty()) {
            stringBuilder.append(text2.charAt(0));
         }

         if (stringBuilder.length() >= 3) {
            break;
         }
      }

      if (stringBuilder.length() == 0) {
         stringBuilder.append(text, 0, Math.min(3, text.length()));
      }

      return stringBuilder + Integer.toString(index);
   }

   private static float measureTextWidth(MinecraftClient client, String text) {
      return LaLaHack.fontManager == null ? (float)client.textRenderer.getWidth(text) : (float)LaLaHack.fontManager.getFontRenderer().getStringWidth(text) / 4.0F;
   }

   private static void addIfNotEmpty(List list, ItemStack stack) {
      if (!stack.isEmpty()) {
         list.add(stack);
      }
   }

   private static Style applyStyleColor(int index, Style style) {
      return style.withColor(index & 16777215);
   }
}
