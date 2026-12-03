package lalahack.mod.modules.player;

import bichi.event.system.Subscribe;
import java.lang.reflect.Field;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.network.packet.s2c.play.EntityTrackerUpdateS2CPacket;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.data.DataTracker.SerializedEntry;
import net.minecraft.registry.tag.ItemTags;
import lalahack.api.events.world.PacketInboundEvent;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.types.settings.Setting;
public class SwitchEatModule extends Module {
   public static SwitchEatModule INSTANCE;
   public final Setting<Boolean> swordSetting = this.addBoolean("Sword", true);
   public final Setting<Boolean> maceSetting = this.addBoolean("Mace", true);
   public final Setting<Boolean> pickAxeSetting = this.addBoolean("PickAxe", true);
   public final Setting<Boolean> crystalSetting = this.addBoolean("Crystal", true);
   public final Setting<Boolean> totemSetting = this.addBoolean("Totem", true);
   public final Setting<Boolean> antiFakeEatSetting = this.addBoolean("AntiFakeEat", false);
   private int countValue = -1;
   private boolean flagValue;
   private int previousSlot = -1;
   private int previousItemCount = -1;
   private long timeValue = 0L;
   private static int trackedEntityId = -1;
   private static final long e = 1000L;

   public SwitchEatModule() {
      super("SwitchEat", "Temporarily switches selected combat tools to a golden apple with precise Anti-Fake-Eat.", Category.PLAYER);
      INSTANCE = this;
   }

   @Override
   public void onTick() {
      if (isNotInGame()) {
         this.stopEating();
      } else {
         if (this.flagValue) {
            if (mc.player.isUsingItem() && mc.player.getItemUseTime() >= 31) {
               this.timeValue = System.currentTimeMillis();
            }

            this.updateEatingState();
         }
      }
   }

   @Override
   public void onDisable() {
      this.stopEating();
   }

   @Subscribe
   public void onPacketInboundEvent(PacketInboundEvent event) {
      if (this.isEnabled() && (Boolean)this.antiFakeEatSetting.getValue() && this.flagValue && mc.player != null) {
         if (mc.player.isUsingItem()) {
            if (event.getPacket() instanceof EntityTrackerUpdateS2CPacket entityTrackerUpdateS2CPacket && entityTrackerUpdateS2CPacket.id() == mc.player.getId()) {
               for (net.minecraft.entity.data.DataTracker.SerializedEntry serializedEntry : entityTrackerUpdateS2CPacket.trackedValues()) {
                  if (serializedEntry.id() == trackedEntityId) {
                     Object object = serializedEntry.value();
                     if (object instanceof Byte) {
                        Byte value = (Byte)object;
                        boolean flag = (value & 1) != 0;
                        if (!flag && mc.player.isUsingItem()) {
                           if (System.currentTimeMillis() - this.timeValue < e) {
                              return;
                           }

                           int count = 0;
                           if (this.previousSlot >= 0 && this.previousSlot < 9) {
                              ItemStack stack = mc.player.getInventory().getStack(this.previousSlot);
                              if (isGoldenApple(stack)) {
                                 count = stack.getCount();
                              }
                           }

                           if (this.previousItemCount > 0 && count < this.previousItemCount) {
                              this.previousItemCount = count;
                              return;
                           }

                           int index = mc.player.getItemUseTime();
                           if (index < 28) {
                              this.restartFakeEat();
                              return;
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void restartFakeEat() {
      if (this.flagValue && mc.player != null) {
         mc.execute(this::resetFakeEatState);
      }
   }

   public static boolean isFakeEating() {
      return INSTANCE != null && INSTANCE.isEnabled() && INSTANCE.flagValue;
   }

   public static boolean isSwapEatingActive() {
      SwitchEatModule switchEatModule = INSTANCE;
      return switchEatModule != null && switchEatModule.isEnabled() && switchEatModule.canStartFakeEat();
   }

   private boolean canStartFakeEat() {
      if (isNotInGame() || mc.interactionManager == null || mc.interactionManager.isBreakingBlock() || mc.player.isRiding()) {
         return false;
      } else if (!this.flagValue && !isGoldenApple(mc.player.getOffHandStack()) && this.isAllowedWeapon(mc.player.getMainHandStack())) {
         int index = findGoldenAppleSlot();
         if (index == -1) {
            return false;
         } else {
            this.countValue = mc.player.getInventory().getSelectedSlot();
            this.flagValue = true;
            this.previousSlot = index;
            this.previousItemCount = mc.player.getInventory().getStack(index).getCount();
            this.switchHotbarSlot(index);
            mc.itemUseCooldown = 4;
            mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
            return true;
         }
      } else {
         return false;
      }
   }

   private void updateEatingState() {
      if (!mc.options.useKey.isPressed()) {
         this.stopEating();
      } else if (!isGoldenApple(mc.player.getMainHandStack())) {
         int index = findGoldenAppleSlot();
         if (index == -1) {
            this.stopEating();
         } else {
            this.switchHotbarSlot(index);
            this.previousSlot = index;
            this.previousItemCount = mc.player.getInventory().getStack(index).getCount();
         }
      }
   }

   private boolean isAllowedWeapon(ItemStack stack) {
      return (Boolean)this.swordSetting.getValue() && stack.isIn(ItemTags.SWORDS)
         || (Boolean)this.maceSetting.getValue() && stack.isOf(Items.MACE)
         || (Boolean)this.pickAxeSetting.getValue() && stack.isIn(ItemTags.PICKAXES)
         || (Boolean)this.crystalSetting.getValue() && stack.isOf(Items.END_CRYSTAL)
         || (Boolean)this.totemSetting.getValue() && stack.isOf(Items.TOTEM_OF_UNDYING);
   }

   public static int findGoldenAppleSlot() {
      if (mc.player == null) {
         return -1;
      } else {
         for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.isOf(Items.ENCHANTED_GOLDEN_APPLE)) {
               return i;
            }
         }

         for (int j = 0; j < 9; j++) {
            if (mc.player.getInventory().getStack(j).isOf(Items.GOLDEN_APPLE)) {
               return j;
            }
         }

         return -1;
      }
   }

   public static boolean isGoldenApple(ItemStack stack) {
      return stack != null && !stack.isEmpty() ? stack.isOf(Items.ENCHANTED_GOLDEN_APPLE) || stack.isOf(Items.GOLDEN_APPLE) : false;
   }

   public void switchHotbarSlot(int index) {
      if (mc.player.getInventory().getSelectedSlot() != index) {
         mc.player.getInventory().setSelectedSlot(index);
         if (mc.interactionManager != null) {
            mc.interactionManager.syncSelectedSlot();
         }
      }
   }

   public void stopEating() {
      if (this.flagValue) {
         if (mc.player != null && this.countValue >= 0) {
            this.switchHotbarSlot(this.countValue);
         }

         this.countValue = -1;
         this.flagValue = false;
         this.previousSlot = -1;
         this.previousItemCount = -1;
      }
   }

   private void resetFakeEatState() {
      if (mc.player != null) {
         if (mc.inGameHud != null && mc.inGameHud.getChatHud() != null) {
            mc.inGameHud
               .getChatHud()
               .addMessage(Text.literal("Detected FakeEat!\uff01\uff01  Restart\uff01").formatted(Formatting.RED));
         }

         mc.player.clearActiveItem();
         mc.itemUseCooldown = 0;
         if (!mc.options.useKey.isPressed()) {
            this.stopEating();
         }
      }
   }

   static {
      long time = 1103458709789634677L;
      long time2 = 1103458709789635485L;
      byte value = -1;

      try {
         for (Field field : LivingEntity.class.getDeclaredFields()) {
            if (field.getType() == TrackedData.class) {
               field.setAccessible(true);
               TrackedData trackedData = (TrackedData)field.get(null);
               if (trackedData != null && trackedData.dataType() == TrackedDataHandlerRegistry.BYTE) {
                  trackedEntityId = trackedData.id();
                  break;
               }
            }
         }
      } catch (Throwable cause) {
         trackedEntityId = 8;
      }
   }
}
