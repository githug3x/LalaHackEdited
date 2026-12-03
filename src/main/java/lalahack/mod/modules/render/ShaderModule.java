package lalahack.mod.modules.render;

import java.awt.Color;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.thrown.ThrownEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.render.effects.ChamsMode;
import lalahack.util.render.effects.ShaderMode;
import lalahack.util.types.settings.Setting;
public class ShaderModule extends Module {
   private static ShaderModule shaderModule;
   public final Setting<Boolean> selfSetting = this.addBoolean("Self", true);
   public final Setting<Boolean> crystalsSetting = this.addBoolean("Crystals", true);
   public final Setting<Boolean> animalsSetting = this.addBoolean("Animals", false);
   public final Setting<Boolean> hostilesSetting = this.addBoolean("Hostiles", false);
   public final Setting<Boolean> thrownSetting = this.addBoolean("Thrown", true);
   public final Setting<Boolean> handsSetting = this.addBoolean("Hands", true);
   public final Setting<Boolean> itemsSetting = this.addBoolean("Items", false);
   public final Setting<Boolean> invisibleSetting = this.addBoolean("Invisible", false);
   public final Setting<Boolean> playersSetting = this.addBoolean("Players", true);
   public final Setting<ShaderMode> shaderSetting = this.addEnum("Shader", ShaderMode.COLOR);
   public final Setting<Color> colorSetting = this.addColor("Color", 222, 191, 222, 0);
   public final Setting<Color> color2Setting = this.addColor("Color2", 255, 0, 255, 100);
   public final Setting<Color> outlineSetting = this.addColor("Outline", 106, 197, 222, 255);
   public final Setting<Color> outline2Setting = this.addColor("Outline2", 255, 0, 255, 255);
   public final Setting<ChamsMode> outlineTypeSetting = this.addEnum("OutlineType", ChamsMode.MULTILAYER);
   public final Setting<Integer> outlineWidthSetting = this.addNumber("OutlineWidth", 10, 0, 50);
   public final Setting<Integer> speedSetting = this.addNumber("Speed", 2, 1, 100);
   public final Setting<Float> fractalSetting = this.addNumber("Fractal", 2.5F, 0.0F, 10.0F);
   public final Setting<Float> factorSetting = this.addNumber("Factor", 2.0F, 0.0F, 20.0F);
   public final Setting<Integer> countSetting = this.addNumber("Count", 8, 0, 20);
   public final Setting<Float> stepsSetting = this.addNumber("Steps", 60.0F, 5.0F, 100.0F);
   public final Setting<Boolean> rangeSetting = this.addBoolean("Range", true);
   public final Setting<Double> rangeValueSetting = this.addNumber("RangeValue", 83.8, 0.1, 300.0);

   public ShaderModule() {
      super("Shader", "Earthhack entity shader effects", Category.RENDER);
      this.color2Setting.setVisibility(this::shaderColorVisibility);
      this.outline2Setting.setVisibility(this::outlineColorVisibility);
      this.fractalSetting.setVisibility(this::fractalVisibility);
      this.factorSetting.setVisibility(this::factorVisibility);
      this.countSetting.setVisibility(this::countVisibility);
      this.stepsSetting.setVisibility(this::stepsVisibility);
      this.rangeValueSetting.setVisibility(this::rangeVisibility);
      shaderModule = this;
   }

   @Override
   public void onDisable() {
      if (lalahack.LaLaHack.renderShaderManager != null) {
         lalahack.LaLaHack.renderShaderManager.closeResources();
      }
   }

   public boolean shouldRenderEntity(Entity entity) {
      if (entity == null) {
         return false;
      } else if (entity.isInvisible() && !(Boolean)this.invisibleSetting.getValue()) {
         return false;
      } else if ((Boolean)this.rangeSetting.getValue()
         && mc.player != null
         && mc.player.squaredDistanceTo(entity) > (Double)this.rangeValueSetting.getValue() * (Double)this.rangeValueSetting.getValue()) {
         return false;
      } else if (entity instanceof PlayerEntity && !(Boolean)this.playersSetting.getValue()) {
         return false;
      } else if (entity instanceof ClientPlayerEntity && !(Boolean)this.selfSetting.getValue()) {
         return false;
      } else if (entity instanceof EndCrystalEntity && !(Boolean)this.crystalsSetting.getValue()) {
         return false;
      } else if (entity instanceof AnimalEntity && !(Boolean)this.animalsSetting.getValue()) {
         return false;
      } else if (entity instanceof HostileEntity && !(Boolean)this.hostilesSetting.getValue()) {
         return false;
      } else {
         return entity instanceof ThrownEntity && !this.thrownSetting.getValue() ? false : !(entity instanceof ItemEntity) || (Boolean)this.itemsSetting.getValue();
      }
   }

   public Color getColorSetting() {
      return (Color)this.colorSetting.getValue();
   }

   public Color getColor2Setting() {
      return (Color)this.color2Setting.getValue();
   }

   public Color getOutlineSetting() {
      return (Color)this.outlineSetting.getValue();
   }

   public Color getOutline2Setting() {
      return (Color)this.outline2Setting.getValue();
   }

   public float getFillAlpha() {
      return (float)((Color)this.colorSetting.getValue()).getAlpha() / 255.0F;
   }

   public float getOutlineAlpha() {
      return (float)((Color)this.outlineSetting.getValue()).getAlpha() / 255.0F;
   }

   public static ShaderModule getShaderModule() {
      return shaderModule;
   }

   public static boolean isShaderActive() {
      return shaderModule != null && shaderModule.isEnabled();
   }

   private boolean rangeVisibility(Double value) {
      return (Boolean)this.rangeSetting.getValue();
   }

   private boolean stepsVisibility(Float value) {
      return this.shaderSetting.getValue() == ShaderMode.CIRCLE;
   }

   private boolean countVisibility(Integer integer) {
      return this.shaderSetting.getValue() == ShaderMode.LINES;
   }

   private boolean factorVisibility(Float value) {
      return this.shaderSetting.getValue() == ShaderMode.GRADIENT;
   }

   private boolean fractalVisibility(Float value) {
      return this.shaderSetting.getValue() == ShaderMode.GRADIENT;
   }

   private boolean outlineColorVisibility(Color color) {
      return this.shaderSetting.getValue() == ShaderMode.CIRCLE;
   }

   private boolean shaderColorVisibility(Color color) {
      return this.shaderSetting.getValue() == ShaderMode.CIRCLE;
   }
}
