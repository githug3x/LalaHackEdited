package lalahack.mod.modules.render;

import java.awt.Color;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.mob.SlimeEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.model.Model;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.types.settings.Setting;
public class ChamsModule extends Module {
   public static ChamsModule INSTANCE;
   public final Setting<Boolean> throughWallSetting = this.addBoolean("ThroughWall", true);
   public final Setting<Boolean> cancelVanillaSetting = this.addBoolean("CancelVanilla", false);
   public final Setting<Integer> modelAlphaSetting = this.addNumber("ModelAlpha", 91, 0, 255, 1);
   public final Setting<Boolean> playersSetting = this.addBoolean("Players", true);
   public final Setting<Boolean> mobsSetting = this.addBoolean("Mobs", false);
   public final Setting<Boolean> animalsSetting = this.addBoolean("Animals", false);
   public final Setting<Boolean> slimesSetting = this.addBoolean("Slimes", false);
   public final Setting<Boolean> filledSetting = this.addBoolean("Filled", true);
   public final Setting<Boolean> outlineSetting = this.addBoolean("Outline", false);
   public final Setting<Float> lineWidthSetting = this.addNumber("LineWidth", 1.4F, 0.5F, 8.0F, 0.1F);
   public final Setting<Color> fillColorSetting = this.addColor("FillColor", 255, 255, 255, 64);
   public final Setting<Color> outlineColorSetting = this.addColor("OutlineColor", 255, 255, 255, 204);
   public final Setting<Color> handSetting = this.addColor("Hand", Color.WHITE);
   public final Setting<Color> itemSetting = this.addColor("Item", Color.WHITE);
   private final Set setValue = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap()));
   private final Map mapValue = Collections.synchronizedMap(new WeakHashMap());

   public ChamsModule() {
      super("Chams", "Renders TrollHack-style entity chams.", Category.RENDER);
      INSTANCE = this;
   }

   public boolean shouldRenderChams(Entity entity) {
      if (!this.isEnabled() || isNotInGame() || entity == null || entity == mc.player || entity instanceof EndCrystalEntity) {
         return false;
      } else if (entity instanceof SlimeEntity) {
         return (Boolean)this.slimesSetting.getValue();
      } else if (entity instanceof PlayerEntity) {
         return (Boolean)this.playersSetting.getValue();
      } else {
         return entity instanceof AnimalEntity ? (Boolean)this.animalsSetting.getValue() : entity instanceof MobEntity && (Boolean)this.mobsSetting.getValue();
      }
   }

   public void trackRenderState(Entity entity, Object object) {
      if (object instanceof LivingEntityRenderState livingEntityRenderState) {
         if (this.shouldRenderChams(entity)) {
            this.setValue.add(livingEntityRenderState);
         } else {
            this.setValue.remove(livingEntityRenderState);
         }
      }
   }

   public boolean isChamsRenderState(Object object) {
      if (object instanceof LivingEntityRenderState livingEntityRenderState && this.setValue.contains(livingEntityRenderState)) {
         return true;
      }

      return false;
   }

   public void storeModel(Object object, Model model) {
      if (object instanceof LivingEntityRenderState livingEntityRenderState) {
         this.mapValue.put(livingEntityRenderState, model);
      }
   }

   public boolean isStoredModel(Object object, Model model) {
      if (object instanceof LivingEntityRenderState livingEntityRenderState2 && this.mapValue.get(livingEntityRenderState2) == model) {
         return true;
      }

      return false;
   }

   public boolean isFilledEnabled() {
      return this.isEnabled() && (Boolean)this.filledSetting.getValue();
   }

   public boolean isOutlineEnabled() {
      return this.isEnabled() && (Boolean)this.outlineSetting.getValue();
   }

   public boolean isCancelVanillaEnabled() {
      return this.isEnabled() && (Boolean)this.cancelVanillaSetting.getValue();
   }

   public int getModelColor() {
      return (Integer)this.modelAlphaSetting.getValue() << 24 | 16777215;
   }

   public int getFillColor() {
      return ((Color)this.fillColorSetting.getValue()).getRGB();
   }

   public int getOutlineColor() {
      return ((Color)this.outlineColorSetting.getValue()).getRGB();
   }

   public float getLineWidthSetting() {
      return (Float)this.lineWidthSetting.getValue();
   }

   public boolean isHandColorCustom() {
      return this.isEnabled() && ((Color)this.handSetting.getValue()).getRGB() != Color.WHITE.getRGB();
   }

   public int getHandColor() {
      return ((Color)this.handSetting.getValue()).getRGB();
   }

   public boolean isItemColorCustom() {
      return this.isEnabled() && ((Color)this.itemSetting.getValue()).getRGB() != Color.WHITE.getRGB();
   }

   public int getItemColor() {
      return ((Color)this.itemSetting.getValue()).getRGB();
   }
}
