package lalahack.mod.modules.combat;

import bichi.event.system.Subscribe;
import net.minecraft.world.Difficulty;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.world.BlockView;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.block.BlockState;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.registry.entry.RegistryEntry;
import lalahack.api.events.lifecycle.ClientTickEvent;
import lalahack.api.events.lifecycle.TotemPopEvent;
import lalahack.mod.gui.clickgui.ClickGuiScreen;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.combat.placement.OffhandItem_1105;
import lalahack.mod.settings.enums.lifecycle.EventTiming;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.entity.inventory.InventoryUtil;
import lalahack.util.types.enums.SwapMode;
import lalahack.util.types.helpers.StopwatchTimer;
import lalahack.util.types.settings.Setting;
public class OffhandModule extends Module {
   public final Setting<OffhandItem_1105> itemSetting = this.addEnum("Item", OffhandItem_1105.TOTEM);
   public final Setting<Boolean> safeSetting = this.addBoolean("Safe", true);
   public final Setting<Double> healthSetting = this.addNumber("Health", 36.0, 0.0, 36.0, 0.1);
   public final Setting<Boolean> lethalCrystalSetting = this.addBoolean("LethalCrystal", true);
   public final Setting<Boolean> gapSwitchSetting = this.addBoolean("GapSwitch", false);
   public final Setting<Boolean> alwaysSetting = this.addBoolean("Always", false);
   public final Setting<Boolean> gapTotem = this.addBoolean("Gap-Totem", false);
   public final Setting<Boolean> gapSword = this.addBoolean("Gap-Sword", true);
   public final Setting<Boolean> gapPickaxe = this.addBoolean("Gap-Pickaxe", false);
   public final Setting<Boolean> mainHandTotemSetting = this.addBoolean("MainHandTotem", false);
   public final Setting<Integer> slotSetting = this.addNumber("Slot", 1, 1, 9);
   public final Setting<Boolean> forceUpdateSetting = this.addBoolean("ForceUpdate", false);
   public final Setting<Boolean> withOffhandSetting = this.addBoolean("WithOffhand", false);
   public final Setting<SwapMode> swapModeSetting = this.addEnum("SwapMode", SwapMode.CLICK_SLOT);
   public final Setting<Long> delaySetting = this.addNumber("Delay", 50L, 0L, 500L, 1L);
   public final Setting<EventTiming> timingSetting = this.addEnum("Timing", EventTiming.PRE);
   private final StopwatchTimer stopwatch = new StopwatchTimer();

   public OffhandModule() {
      super("Offhand", "Manages offhand items using ForeverHack's safety rules.", Category.COMBAT);
      this.healthSetting.setParent(this.safeSetting);
      this.lethalCrystalSetting.setParent(this.safeSetting);
      this.alwaysSetting.setParent(this.gapSwitchSetting);
      this.gapTotem.setParent(this.gapSwitchSetting);
      this.gapSword.setParent(this.gapSwitchSetting);
      this.gapPickaxe.setParent(this.gapSwitchSetting);
      this.slotSetting.setParent(this.mainHandTotemSetting);
      this.forceUpdateSetting.setParent(this.mainHandTotemSetting);
      this.withOffhandSetting.setParent(this.mainHandTotemSetting);
      this.stopwatch.reset();
   }

   @Subscribe
   public void onClientTickEvent(ClientTickEvent event) {
      if (this.timingSetting.getValue() != EventTiming.POST) {
         this.updateOffhandSwap();
      }
   }

   @Override
   public void onTick() {
      if (this.timingSetting.getValue() != EventTiming.PRE) {
         this.updateOffhandSwap();
      }
   }

   @Subscribe
   public void onTotemPopEvent(TotemPopEvent totemPopEvent) {
      if (!isNotInGame() && totemPopEvent.getPlayer2() == mc.player) {
         if (mc.player.getMainHandStack().isOf(Items.TOTEM_OF_UNDYING)) {
            mc.player.getInventory().removeStack(0, 1);
         } else if (mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) {
            mc.player.getInventory().setStack(40, ItemStack.EMPTY);
         }
      }
   }

   private void updateOffhandSwap() {
      if (isNotInGame() || mc.interactionManager == null || !this.stopwatch.hasElapsed(this.delaySetting.getValue()) || !this.isInventoryAccessible()) return;
      if (this.mainHandTotemSetting.getValue()) {
         int target = this.slotSetting.getValue() - 1;
         if (!mc.player.getInventory().getStack(target).isOf(Items.TOTEM_OF_UNDYING)) {
            int source = this.findTotemSlotExcluding(target);
            if (source != -1) {
               this.performSlotSwap(source, target);
               this.stopwatch.reset();
               return;
            }
         }
      }
      Item item = this.shouldSwitchForGap() ? Items.GOLDEN_APPLE : switch (this.itemSetting.getValue()) {
         case NONE -> null;
         case TOTEM -> Items.TOTEM_OF_UNDYING;
         case CRYSTAL -> Items.END_CRYSTAL;
         case GAPPLE -> Items.GOLDEN_APPLE;
         case SHIELD -> Items.SHIELD;
         case CHORUS -> Items.CHORUS_FRUIT;
      };
      if (item != null && !this.isOffhandHolding(item) && this.trySwapItemToOffhand(item)) this.stopwatch.reset();
      if (this.mainHandTotemSetting.getValue() && this.safeSetting.getValue() && (this.getTotalHealth() < this.healthSetting.getValue() || this.hasLethalCrystalNearby())) {
         int target = this.slotSetting.getValue() - 1;
         int selected = mc.player.getInventory().getSelectedSlot();
         int slot = mc.player.getInventory().getStack(target).isOf(Items.TOTEM_OF_UNDYING) ? target : this.findHotbarSlotOf(Items.TOTEM_OF_UNDYING);
         if (slot != -1 && (slot != selected || this.forceUpdateSetting.getValue())) InventoryUtil.setSelectedSlot(slot);
      }
   }
   private boolean isOffhandHolding(Item item) {
      ItemStack stack = mc.player.getOffHandStack();
      return stack.isOf(item) ? true : item == Items.GOLDEN_APPLE && stack.isOf(Items.ENCHANTED_GOLDEN_APPLE);
   }

   private boolean shouldSwitchForGap() {
      if ((Boolean)this.gapSwitchSetting.getValue() && mc.options.useKey.isPressed()) {
         Item item = mc.player.getMainHandStack().getItem();
         return (Boolean)this.gapSword.getValue() && mc.player.getMainHandStack().isIn(ItemTags.SWORDS)
            || (Boolean)this.alwaysSetting.getValue() && item != Items.GOLDEN_APPLE && item != Items.ENCHANTED_GOLDEN_APPLE
            || (Boolean)this.gapPickaxe.getValue() && mc.player.getMainHandStack().isIn(ItemTags.PICKAXES)
            || (Boolean)this.gapTotem.getValue() && item == Items.TOTEM_OF_UNDYING;
      } else {
         return false;
      }
   }

   private boolean trySwapItemToOffhand(Item item) {
      int slot = item == Items.GOLDEN_APPLE ? this.findGoldenAppleSlot() : this.findSwitchCandidateSlot(item);
      if (slot == -1) return false;
      switch (this.swapModeSetting.getValue()) {
         case CLICK_SLOT -> {
            this.clickSlot(slot, 0, SlotActionType.PICKUP);
            this.clickSlot(45, 0, SlotActionType.PICKUP);
            this.clickSlot(slot, 0, SlotActionType.PICKUP);
         }
         case OFFHAND_SWAP -> this.clickSlot(slot, 40, SlotActionType.SWAP);
         case PICK -> this.swapWithOffhand(slot);
      }
      return true;
   }

   private void performSlotSwap(int source, int target) {
      switch (this.swapModeSetting.getValue()) {
         case CLICK_SLOT -> {
            this.clickSlot(source, 0, SlotActionType.PICKUP);
            this.clickSlot(target + 36, 0, SlotActionType.PICKUP);
            this.clickSlot(source, 0, SlotActionType.PICKUP);
         }
         case OFFHAND_SWAP, PICK -> this.clickSlot(source, target, SlotActionType.SWAP);
      }
   }
   private void swapWithOffhand(int index) {
      int index2 = mc.player.getInventory().getSelectedSlot();
      this.clickSlot(index, index2, SlotActionType.SWAP);
      mc.player.networkHandler.sendPacket(new PlayerActionC2SPacket(net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action.SWAP_ITEM_WITH_OFFHAND, BlockPos.ORIGIN, Direction.DOWN));
      this.clickSlot(index, index2, SlotActionType.SWAP);
   }

   private void clickSlot(int index, int index2, SlotActionType slotActionType) {
      mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, index, index2, slotActionType, mc.player);
   }

   private int findGoldenAppleSlot() {
      int index = this.findInventorySlotOf(Items.ENCHANTED_GOLDEN_APPLE);
      return index != -1 ? index : this.findInventorySlotOf(Items.GOLDEN_APPLE);
   }

   private int findSwitchCandidateSlot(Item item) {
      return this.isOffhandHolding(item) ? -1 : this.findInventorySlotOf(item);
   }

   private int findTotemSlotExcluding(int count) {

      for (int i = 9; i < 36; i++) {
         if (mc.player.getInventory().getStack(i).isOf(Items.TOTEM_OF_UNDYING)) {
            return i;
         }
      }

      for (int j = 0; j < 9; j++) {
         if (j != count && mc.player.getInventory().getStack(j).isOf(Items.TOTEM_OF_UNDYING)) {
            return j + 36;
         }
      }

      return -1;
   }

   private int findInventorySlotOf(Item item) {

      for (int i = 35; i >= 0; i--) {
         if (mc.player.getInventory().getStack(i).isOf(item)) {
            return i < 9 ? i + 36 : i;
         }
      }

      return -1;
   }

   private int findHotbarSlotOf(Item item) {
      for (int i = 0; i < 9; i++) {
         if (mc.player.getInventory().getStack(i).isOf(item)) {
            return i;
         }
      }

      return -1;
   }

   private float getTotalHealth() {
      return mc.player.getHealth() + mc.player.getAbsorptionAmount();
   }

   private boolean hasLethalCrystalNearby() {
      if ((Boolean)this.lethalCrystalSetting.getValue() && mc.world != null) {
         for (EndCrystalEntity crystal : mc.world
            .getEntitiesByClass(EndCrystalEntity.class, mc.player.getBoundingBox().expand(12.0), Entity::isAlive)) {
            if (this.calculateCrystalDamage(crystal.getEntityPos(), mc.player, mc.player.getBoundingBox()) >= this.getTotalHealth()) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private float calculateCrystalDamage(Vec3d vec, LivingEntity entity, Box box) {
      if (entity instanceof PlayerEntity player && player.isCreative()) {
         return 0.0F;
      }

      Vec3d vec2 = new Vec3d(
         MathHelper.lerp(0.5, box.minX, box.maxX), box.minY, MathHelper.lerp(0.5, box.minZ, box.maxZ)
      );
      double value = vec2.distanceTo(vec);
      if (value > 12.0) {
         return 0.0F;
      } else {
         float value2 = this.calculateExplosionExposure(vec, box);
         double value3 = (1.0 - value / 12.0) * (double)value2;
         float value4 = (float)((int)((value3 * value3 + value3) / 2.0 * 7.0 * 12.0 + 1.0));
         return this.applyArmorReduction(value4, entity);
      }
   }

   private float calculateExplosionExposure(Vec3d vec, Box box) {
      double value = 1.0 / ((box.maxX - box.minX) * 2.0 + 1.0);
      double value2 = 1.0 / ((box.maxY - box.minY) * 2.0 + 1.0);
      double value3 = 1.0 / ((box.maxZ - box.minZ) * 2.0 + 1.0);
      if (!(value <= 0.0) && !(value2 <= 0.0) && !(value3 <= 0.0)) {
         double value4 = (1.0 - Math.floor(1.0 / value) * value) * 0.5;
         double value5 = (1.0 - Math.floor(1.0 / value3) * value3) * 0.5;
         int count = 0;
         int count2 = 0;

         for (double value6 = 0.0; value6 <= 1.0; value6 += value) {
            for (double value7 = 0.0; value7 <= 1.0; value7 += value2) {
               for (double value8 = 0.0; value8 <= 1.0; value8 += value3) {
                  Vec3d vec2 = new Vec3d(
                     MathHelper.lerp(value6, box.minX, box.maxX) + value4,
                     MathHelper.lerp(value7, box.minY, box.maxY),
                     MathHelper.lerp(value8, box.minZ, box.maxZ) + value5
                  );
                  if (this.raycastBlockCollision(vec2, vec) == net.minecraft.util.hit.HitResult.Type.MISS) {
                     count++;
                  }

                  count2++;
               }
            }
         }

         return count2 == 0 ? 0.0F : (float)count / (float)count2;
      } else {
         return 0.0F;
      }
   }

   private net.minecraft.util.hit.HitResult.Type raycastBlockCollision(Vec3d vec, Vec3d vec2) {
      BlockHitResult hit = (BlockHitResult)BlockView.raycast(vec, vec2, mc.world, (world, pos) -> OffhandModule.raycastBlastResistantBlock(vec, vec2, world, pos), OffhandModule::ignoreFluidHit);
      return hit == null ? net.minecraft.util.hit.HitResult.Type.MISS : hit.getType();
   }

   private float applyArmorReduction(float value, LivingEntity entity) {
      Difficulty difficulty = mc.world.getDifficulty();
      if (difficulty == Difficulty.EASY) {
         value = Math.min(value / 2.0F + 1.0F, value);
      } else if (difficulty == Difficulty.HARD) {
         value *= 1.5F;
      }

      float value2 = (float)Math.floor(entity.getAttributeValue(EntityAttributes.ARMOR));
      float value3 = (float)entity.getAttributeValue(EntityAttributes.ARMOR_TOUGHNESS);
      float value4 = MathHelper.clamp(value2 - value / (2.0F + value3 / 4.0F), value2 * 0.2F, 20.0F);
      value *= 1.0F - value4 / 25.0F;
      StatusEffectInstance statusEffectInstance = entity.getStatusEffect(StatusEffects.RESISTANCE);
      if (statusEffectInstance != null) {
         value *= 1.0F - (float)(statusEffectInstance.getAmplifier() + 1) * 0.2F;
      }

      int count = 0;

      for (EquipmentSlot slotType : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
         ItemStack stack = entity.getEquippedStack(slotType);
         if (!stack.isEmpty()) {
            for (it.unimi.dsi.fastutil.objects.Object2IntMap.Entry entry : stack.getEnchantments().getEnchantmentEntries()) {
               if (((RegistryEntry)entry.getKey()).matchesKey(Enchantments.BLAST_PROTECTION)) {
                  count += entry.getIntValue() * 2;
               } else if (((RegistryEntry)entry.getKey()).matchesKey(Enchantments.PROTECTION)) {
                  count += entry.getIntValue();
               }
            }
         }
      }

      value *= 1.0F - MathHelper.clamp((float)count * 0.04F, 0.0F, 0.8F);
      return Math.max(value, 0.0F);
   }

   private boolean isInventoryAccessible() {
      return mc.currentScreen == null
         || mc.currentScreen instanceof ChatScreen
         || mc.currentScreen instanceof InventoryScreen
         || mc.currentScreen instanceof OptionsScreen
         || mc.currentScreen instanceof GameMenuScreen
         || mc.currentScreen instanceof ClickGuiScreen;
   }

   @Override
   public String getPingText() {
      return ((OffhandItem_1105)this.itemSetting.getValue()).name();
   }

   private static BlockHitResult ignoreFluidHit(ClientWorld world) {
      return null;
   }

   private static BlockHitResult raycastBlastResistantBlock(Vec3d vec, Vec3d vec2, ClientWorld world, BlockPos pos) {
      BlockState state = world.getBlockState(pos);
      if (state.getBlock().getBlastResistance() < 600.0F) {
         return null;
      } else {
         VoxelShape voxelShape = state.getCollisionShape(world, pos);
         return voxelShape.raycast(vec, vec2, pos);
      }
   }
}
