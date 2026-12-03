package lalahack.mod.modules.movement;

import bichi.event.system.Subscribe;
import net.minecraft.entity.Entity;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import lalahack.api.events.lifecycle.ClientTickEvent;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.combat.rotation.direction_policy.RotationPolicy;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.types.settings.Setting;

public final class NoWebModule extends Module {
   public static NoWebModule noWebModule;
   public final Setting<RotationPolicy> modeSetting = this.addEnum("Mode", RotationPolicy.IGNORE);
   public final Setting<Boolean> onlySneakSetting = this.addBoolean("OnlySneak", false);
   public final Setting<Double> xZSpeedSetting = this.addNumber("XZSpeed", 26.700000000000003, 0.0, 100.0, 0.1);
   public final Setting<Double> ySpeedSetting = this.addNumber("YSpeed", 27.900000000000002, 0.0, 100.0, 0.1);
   public final Setting<Double> speedSetting = this.addNumber("Speed", 3.0, 0.0, 8.0, 0.1);
   private boolean flagValue;

   public NoWebModule() {
      super("NoWeb", "Removes or changes cobweb slowdown.", Category.MOVEMENT);
      noWebModule = this;
      this.xZSpeedSetting.setVisibility(this::horizontalSpeedVisibility);
      this.ySpeedSetting.setVisibility(this::ySpeedVisibility);
      this.speedSetting.setVisibility(this::speedVisibility);
   }

   @Override
   public void onEnable() {
      this.flagValue = false;
      this.resetTimer();
   }

   @Override
   public void onDisable() {
      this.flagValue = false;
      this.resetTimer();
   }

   @Override
   public String getDisplayInfo() {
      String text = ((RotationPolicy)this.modeSetting.getValue()).name();
      return text.charAt(0) + text.substring(1).toLowerCase();
   }

   @Subscribe
   private void onClientTickEvent(ClientTickEvent event) {
      if (isNotInGame()) {
         this.flagValue = false;
         this.resetTimer();
         return;
      }
      this.flagValue = this.isInWeb();
      if (!this.flagValue) {
         this.resetTimer();
         return;
      }
      switch (this.modeSetting.getValue()) {
         case VANILLA -> mc.player.setVelocity(mc.player.getVelocity().x, -this.speedSetting.getValue(), mc.player.getVelocity().z);
         case STRICT -> this.applySpeedTimer();
         case CUSTOM, IGNORE -> this.resetTimer();
      }
   }
   public boolean isSpeedAllowed(Entity entity) {
      return this.isEnabled() && entity == mc.player && this.isPlayerActive();
   }

   public boolean isPlayerActive() {
      return !isNotInGame() && (!(Boolean)this.onlySneakSetting.getValue() || mc.options.sneakKey.isPressed());
   }

   public double getHorizontalSpeed() {
      return (Double)this.xZSpeedSetting.getValue() / 100.0;
   }

   public double getVerticalSpeed() {
      return (Double)this.ySpeedSetting.getValue() / 100.0;
   }

   private boolean isInWeb() {
      return !mc.player.isOnGround() && this.isPlayerActive() && this.isInsideWebBlock();
   }

   private boolean isInsideWebBlock() {
      Box box = mc.player.getBoundingBox();
      BlockPos pos = BlockPos.ofFloored(box.minX, box.minY, box.minZ);
      BlockPos pos2 = BlockPos.ofFloored(box.maxX, box.maxY, box.maxZ);

      for (BlockPos pos3 : BlockPos.iterate(pos, pos2)) {
         if (mc.world.getBlockState(pos3).isOf(Blocks.COBWEB)) {
            return true;
         }
      }

      return false;
   }

   private void applySpeedTimer() {
      if (lalahack.LaLaHack.timerManager != null) {
         lalahack.LaLaHack.timerManager.setOverride(this, ((Double)this.speedSetting.getValue()).floatValue(), 50);
      }
   }

   private void resetTimer() {
      if (lalahack.LaLaHack.timerManager != null) {
         lalahack.LaLaHack.timerManager.removeOverride(this);
      }
   }

   private boolean speedVisibility(Double value) {
      return this.modeSetting.getValue() == RotationPolicy.VANILLA || this.modeSetting.getValue() == RotationPolicy.STRICT;
   }

   private boolean ySpeedVisibility(Double value) {
      return this.modeSetting.getValue() == RotationPolicy.CUSTOM;
   }

   private boolean horizontalSpeedVisibility(Double value) {
      return this.modeSetting.getValue() == RotationPolicy.CUSTOM;
   }
}
