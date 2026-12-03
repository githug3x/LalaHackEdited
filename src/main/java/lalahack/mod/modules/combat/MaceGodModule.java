package lalahack.mod.modules.combat;

import bichi.event.system.Subscribe;
import net.minecraft.util.Hand;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import lalahack.api.events.lifecycle.ClientTickEvent;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.types.enums.SwitchMode;
import lalahack.util.types.enums.SwitchResult;
import lalahack.util.types.settings.Setting;
public class MaceGodModule extends Module {
   public static MaceGodModule INSTANCE;
   public final Setting<Integer> aPTSetting = this.addNumber("APT", 3, 1, 20);
   public final Setting<Double> attackRangeSetting = this.addNumber("AttackRange", 7.5, 1.0, 20.0, 0.1);
   public final Setting<Double> attackDelaySetting = this.addNumber("AttackDelay", 1800.0, 0.0, 2000.0, 10.0);
   public final Setting<Boolean> switchBypassSetting = this.addBoolean("SwitchBypass", true);
   public final Setting<Double> absorptionHeightSetting = this.addNumber("AbsorptionHeight", 64.0, 1.0, 500.0, 1.0);
   public final Setting<Double> normalHeightSetting = this.addNumber("NormalHeight", 40.0, 1.0, 500.0, 1.0);
   public final Setting<Boolean> stepDropSetting = this.addBoolean("StepDrop", false);
   public final Setting<Double> stepHeightSetting = this.addNumber("StepHeight", 28.0, 1.0, 100.0, 1.0);
   private long timeValue = 0L;

   public MaceGodModule() {
      super("MaceGod", "Pure packet sequence Mace instant smash.", Category.COMBAT);
      INSTANCE = this;
      this.stepHeightSetting.setVisibility(this::stepHeightVisibility);
   }

   @Override
   public void onEnable() {
      this.timeValue = 0L;
   }

   @Override
   public void onDisable() {
      this.timeValue = 0L;
      if (lalahack.LaLaHack.itemSwitchManager != null) {
         lalahack.LaLaHack.itemSwitchManager.revertOwned(this);
      }
   }

   @Subscribe
   public void onClientTickEvent(ClientTickEvent now) {
      if (!isNotInGame() && mc.player.networkHandler != null) {
         if (System.currentTimeMillis() - this.timeValue >= ((Double)this.attackDelaySetting.getValue()).longValue()) {
            Entity entity = this.findTarget();
            if (entity != null) {
               if ((Boolean)this.switchBypassSetting.getValue() && lalahack.LaLaHack.itemSwitchManager != null) {
                  SwitchResult switchResult = lalahack.LaLaHack.itemSwitchManager.switchItem(MaceGodModule::isMaceItem, SwitchMode.INVENTORY, this);
                  if (switchResult.isSuccess()) {
                     try {
                        this.attackTarget(entity);
                        this.timeValue = System.currentTimeMillis();
                     } finally {
                        lalahack.LaLaHack.itemSwitchManager.revertSwitch(switchResult);
                     }
                  }
               } else if (mc.player.getMainHandStack().isOf(Items.MACE)) {
                  this.attackTarget(entity);
                  this.timeValue = System.currentTimeMillis();
               }
            }
         }
      }
   }

   private void attackTarget(Entity entity) {
      double value = mc.player.getX();
      double value2 = mc.player.getY();
      double value3 = mc.player.getZ();
      boolean flag = mc.player.horizontalCollision;
      double value4 = this.hasAbsorption(entity) ? (Double)this.absorptionHeightSetting.getValue() : (Double)this.normalHeightSetting.getValue();
      int index = (Integer)this.aPTSetting.getValue();

      for (int i = 0; i < index; i++) {
         if (!(Boolean)this.stepDropSetting.getValue()) {
            double value5 = value2 - value4;

            for (int j = 0; j < 4; j++) {
               mc.player.networkHandler.sendPacket(new net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround(value, value5, value3, false, flag));
            }
         } else {
            double value6 = Math.max(1.0, (Double)this.stepHeightSetting.getValue());

            for (double value7 = value6; value7 < value4; value7 += value6) {
               double value8 = value2 - value7;

               for (int k = 0; k < 4; k++) {
                  mc.player.networkHandler.sendPacket(new net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround(value, value8, value3, false, flag));
               }
            }

            double value9 = value2 - value4;

            for (int l = 0; l < 4; l++) {
               mc.player.networkHandler.sendPacket(new net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround(value, value9, value3, false, flag));
            }
         }

         mc.player.networkHandler.sendPacket(new net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround(value, value2, value3, false, flag));
         mc.player.networkHandler.sendPacket(PlayerInteractEntityC2SPacket.attack(entity, mc.player.isSneaking()));
         mc.player.networkHandler.sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
      }
   }

   private boolean hasAbsorption(Entity entity) {
      return !(entity instanceof LivingEntity entity2) ? false : entity2.getAbsorptionAmount() > 0.0F || entity2.hasStatusEffect(StatusEffects.ABSORPTION);
   }

   private Entity findTarget() {
      double value = (Double)this.attackRangeSetting.getValue() * (Double)this.attackRangeSetting.getValue();
      PlayerEntity player = null;
      double value2 = 1.7976931348623157E308;

      for (PlayerEntity player2 : mc.world.getPlayers()) {
         if (player2 != mc.player
            && player2.isAlive()
            && !player2.isSpectator()
            && !player2.isCreative()
            && (lalahack.LaLaHack.friendManager == null || !lalahack.LaLaHack.friendManager.isFriend(player2))) {
            double value3 = mc.player.squaredDistanceTo(player2);
            if (value3 <= value && value3 < value2) {
               value2 = value3;
               player = player2;
            }
         }
      }

      return player;
   }

   private static boolean isMaceItem(ItemStack stack) {
      return stack.isOf(Items.MACE);
   }

   private boolean stepHeightVisibility(Double value) {
      return (Boolean)this.stepDropSetting.getValue();
   }
}
