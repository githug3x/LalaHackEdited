package lalahack.mod.modules.movement;

import bichi.event.system.Subscribe;
import mixin.render.AccessorClientLevel;
import net.minecraft.util.Hand;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.client.network.PendingUpdateManager;
import lalahack.api.events.lifecycle.ClientTickEvent;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.combat.placement.ReplenishSource;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.domain.combat.ReplenishTarget;
import lalahack.util.domain.movement.AimRotation;
import lalahack.util.entity.inventory.InventoryUtil;
import lalahack.util.misc.security.FeatureAccessGate;
import lalahack.util.types.settings.Setting;
public class HighJumpModule extends Module {
   public static HighJumpModule INSTANCE;
   public final Setting<Double> throwDelaySetting = this.addNumber("ThrowDelay", 100.0, 0.0, 2000.0, 10.0);
   public final Setting<Double> upSpeedSetting = this.addNumber("UpSpeed", 4.0, 0.1, 5.0, 0.1);
   public final Setting<Double> forwardSpeedSetting = this.addNumber("ForwardSpeed", 0.0, 0.0, 10.0, 0.1);
   public final Setting<Double> maintainTimeSetting = this.addNumber("MaintainTime", 1000.0, 100.0, 5000.0, 10.0);
   private long timeValue;
   private boolean flagValue;
   private boolean jumpApplied;

   public HighJumpModule() {
      super("HighJump", "Throws a wind charge down and rides the explosion upward", Category.MOVEMENT);
      INSTANCE = this;
   }

   @Override
   public String getDisplayInfo() {
      return "WindJump";
   }

   @Override
   public void onEnable() {
      if (!FeatureAccessGate.isFeatureAllowed("highjump")) {
         this.syncState();
      } else if (!isNotInGame()) {
         this.flagValue = false;
         this.jumpApplied = false;
         this.timeValue = 0L;
         if (!this.tryHighJump()) {
            this.syncState();
         } else {
            this.flagValue = true;
            this.timeValue = System.currentTimeMillis();
         }
      }
   }

   @Override
   public void onDisable() {
      this.flagValue = false;
      this.timeValue = 0L;
      if (mc.player != null) {
         Vec3d vec = mc.player.getVelocity();
         mc.player.setVelocity(0.0, vec.y, 0.0);
      }
   }

   @Subscribe
   private void onClientTickEvent(ClientTickEvent event) {
      if (!isNotInGame()) {
         this.tickWindCharge();
      }
   }

   private void tickWindCharge() {
      if (mc.player != null && this.flagValue && this.timeValue != 0L) {
         long now = System.currentTimeMillis();
         long time = now - this.timeValue;
         long time2 = ((Double)this.throwDelaySetting.getValue()).longValue();
         long time3 = time2 + ((Double)this.maintainTimeSetting.getValue()).longValue();
         if (time >= time2 && time < time3) {
            if (!this.jumpApplied) {
               if (mc.player.isOnGround()) {
                  mc.player.jump();
               }

               Vec3d vec = mc.player.getVelocity();
               mc.player.setVelocity(vec.x, (Double)this.upSpeedSetting.getValue(), vec.z);
               this.jumpApplied = true;
            }

            double value = Math.toRadians((double)mc.player.getYaw());
            double value2 = (Double)this.forwardSpeedSetting.getValue();
            Vec3d vec2 = mc.player.getVelocity();
            mc.player.setVelocity(-Math.sin(value) * value2, vec2.y, Math.cos(value) * value2);
         } else if (time >= time3) {
            this.syncState();
         }
      }
   }

   private boolean tryHighJump() {
      if (mc.player != null && mc.world != null && mc.interactionManager != null && mc.getNetworkHandler() != null) {
         int index = this.findItemSlot(Items.WIND_CHARGE, true);
         if (index == -1) {
            return false;
         } else {
            ReplenishTarget replenishTarget = this.createReplenishTarget(index);
            if (replenishTarget != null && replenishTarget.isAvailable()) {
               int index2 = mc.player.getInventory().getSelectedSlot();
               if (!InventoryUtil.canReplenishTarget(replenishTarget)) {
                  return false;
               } else {
                  float value = mc.player.getYaw();
                  float amount = 90.0F;

                  boolean flag;
                  try {
                     lalahack.LaLaHack.rotationManager.rotateOnTick(new AimRotation(value, amount), 90, () -> HighJumpModule.throwWindChargeDown(value, amount));
                     flag = true;
                  } finally {
                     InventoryUtil.swapInSlot(replenishTarget, index2);
                     mc.interactionManager.syncSelectedSlot();
                  }

                  return flag;
               }
            } else {
               return false;
            }
         }
      } else {
         return false;
      }
   }

   private ReplenishTarget createReplenishTarget(int size) {
      return size >= 0 && size < mc.player.getInventory().size()
         ? new ReplenishTarget(size, mc.player.getInventory().getStack(size), size < 9 ? ReplenishSource.HOTBAR : ReplenishSource.INVENTORY)
         : null;
   }

   private int findItemSlot(Item item, boolean flag) {
      int size = flag ? mc.player.getInventory().size() : 9;

      for (int i = 0; i < size; i++) {
         if (mc.player.getInventory().getStack(i).isOf(item)) {
            return i;
         }
      }

      return -1;
   }

   private static void throwWindChargeDown(float value, float value2) {
      PendingUpdateManager pendingUpdateManager = ((AccessorClientLevel)mc.world).lalahack$getBlockStatePredictionHandler().incrementSequence();

      try {
         mc.getNetworkHandler().sendPacket(new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, pendingUpdateManager.getSequence(), value, value2));
      } finally {
         pendingUpdateManager.close();
      }

      mc.player.swingHand(Hand.MAIN_HAND);
   }
}
