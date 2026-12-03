package lalahack.mod.modules.render;

import bichi.event.system.Subscribe;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.block.BlockState;
import net.minecraft.util.hit.BlockHitResult;
import lalahack.api.events.render.Render3DEvent;
import lalahack.api.events.world.BlockOutlineEvent;
import lalahack.mod.modules.combat.AutoCrystalModule;
import lalahack.mod.modules.player.SpeedMineModule;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.misc.support.FadingBlockHighlight;
import lalahack.util.render.effects.BoxInterpolator;
import lalahack.util.render.effects.Render2DUtil;
import lalahack.util.types.settings.Setting;
public class BlockHighlightModule extends Module {
   public static BlockHighlightModule INSTANCE;
   public final Setting<Color> boxSetting = this.addColor("Box", 255, 255, 255, 16);
   public final Setting<Color> lineSetting = this.addColor("Line", 248, 239, 239, 255);
   public final Setting<Float> widthSetting = this.addNumber("Width", 1.2F, 0.0F, 2.0F);
   public final Setting<Boolean> depthSetting = this.addBoolean("Depth", false);
   public final Setting<Boolean> fadeSetting = this.addBoolean("Fade", true);
   public final Setting<Long> timeSetting = this.addNumber("Time", 500L, 0L, 1000L, 1L);
   public final Setting<Boolean> animationSetting = this.addBoolean("Animation", true);
   public final Setting<Float> speedSetting = this.addNumber("Speed", 1.0F, 0.0F, 1.0F);
   private final BoxInterpolator boxInterpolator = new BoxInterpolator();
   private final List<FadingBlockHighlight> listValue = new ArrayList();
   private Block highlightBlock;
   private long timeValue;

   public BlockHighlightModule() {
      super("BlockHighlight", "Highlights the block you're looking at", Category.RENDER);
      INSTANCE = this;
      this.speedSetting.setParent(this.animationSetting);
      this.speedSetting.setVisibility(this::animationSpeedVisibility);
      this.timeSetting.setParent(this.fadeSetting);
      this.timeSetting.setVisibility(this::fadeTimeVisibility);
   }

   @Override
   public String getDisplayInfo() {
      return this.highlightBlock != null ? this.highlightBlock.getName().getString() : null;
   }

   @Override
   public void onDisable() {
      this.highlightBlock = null;
      this.listValue.clear();
   }

   @Subscribe
   public void onBlockOutlineEvent(BlockOutlineEvent blockOutlineEvent) {
      blockOutlineEvent.cancel();
   }

   @Subscribe
   @Override
   public void onRender3D(Render3DEvent now) {
      if (!isNotInGame()) {
         long now2 = System.nanoTime();
         float value = this.timeValue == 0L ? 0.0F : Math.min((float)(now2 - this.timeValue) * 1.0E-9F, 0.25F);
         this.timeValue = now2;
         this.boxInterpolator.updateInterpolation((Float)this.speedSetting.getValue() * 20.0F, value);
         long now3 = System.currentTimeMillis();
         this.listValue.removeIf(highlight -> BlockHighlightModule.isExpiredHighlight(now3, highlight));
         BlockPos pos = this.getTargetBlockPos();
         if (pos == null) {
            this.highlightBlock = null;
            this.renderHighlights(now, now3);
         } else if (pos.equals(BlockPos.ofFloored(mc.getEntityRenderDispatcher().camera.getCameraPos()))) {
            this.renderHighlights(now, now3);
         } else {
            BlockPos pos2 = SpeedMineModule.getTargetBlockPos();
            if (pos2 != null && pos2.equals(pos)) {
               this.renderHighlights(now, now3);
            } else {
               BlockPos pos3 = AutoCrystalModule.getRegistryPos();
               if (pos3 != null && pos3.equals(pos)) {
                  this.renderHighlights(now, now3);
               } else {
                  BlockState state = mc.world.getBlockState(pos);
                  VoxelShape voxelShape = state.getOutlineShape(mc.world, pos);
                  if (voxelShape.isEmpty()) {
                     this.highlightBlock = state.getBlock();
                     this.renderHighlights(now, now3);
                  } else {
                     this.highlightBlock = state.getBlock();
                     Box box = voxelShape.getBoundingBox().offset((double)pos.getX(), (double)pos.getY(), (double)pos.getZ());
                     this.boxInterpolator.setTargetBox(box, false);
                     if ((Boolean)this.fadeSetting.getValue()) {
                        this.listValue.removeIf(highlight -> BlockHighlightModule.isSamePosition(pos, highlight));
                        Box box2 = this.animationSetting.getValue() ? this.boxInterpolator.createBox() : box;
                        this.listValue
                           .add(
                              new FadingBlockHighlight(
                                 pos,
                                 box2,
                                 (Color)this.boxSetting.getValue(),
                                 (Color)this.lineSetting.getValue(),
                                 (Float)this.widthSetting.getValue(),
                                 (Boolean)this.depthSetting.getValue(),
                                 now3,
                                 (Long)this.timeSetting.getValue()
                              )
                           );
                     } else if ((Boolean)this.animationSetting.getValue()) {
                        this.renderBox(
                           now,
                           this.boxInterpolator.createBox(),
                           (Color)this.boxSetting.getValue(),
                           (Color)this.lineSetting.getValue(),
                           (Float)this.widthSetting.getValue(),
                           (Boolean)this.depthSetting.getValue()
                        );
                     } else {
                        this.renderBox(
                           now,
                           box,
                           (Color)this.boxSetting.getValue(),
                           (Color)this.lineSetting.getValue(),
                           (Float)this.widthSetting.getValue(),
                           (Boolean)this.depthSetting.getValue()
                        );
                     }

                     this.renderHighlights(now, now3);
                  }
               }
            }
         }
      }
   }

   private BlockPos getTargetBlockPos() {
      if (mc.crosshairTarget != null && mc.crosshairTarget.getType() == net.minecraft.util.hit.HitResult.Type.BLOCK) {
         return mc.crosshairTarget instanceof BlockHitResult hit ? hit.getBlockPos() : null;
      } else {
         return null;
      }
   }

   private void renderHighlights(Render3DEvent event, long time) {

      for (FadingBlockHighlight fadingBlockHighlight : this.listValue) {
         Color color = fadingBlockHighlight.applyFade(fadingBlockHighlight.color, time);
         Color color2 = fadingBlockHighlight.applyFade(fadingBlockHighlight.lineColor, time);
         this.renderBox(event, fadingBlockHighlight.box, color, color2, fadingBlockHighlight.amount, fadingBlockHighlight.flagValue);
      }
   }

   private void renderBox(Render3DEvent event, Box box, Color color, Color color2, float value, boolean flag) {
      Render2DUtil.drawBoxFill(event.getMatrices(), box, color, flag);
      Render2DUtil.drawBoxOutlineRaw(event.getMatrices(), box, color2, value, flag);
   }

   private static boolean isSamePosition(BlockPos pos, FadingBlockHighlight fadingBlockHighlight) {
      return pos.equals(fadingBlockHighlight.blockPos);
   }

   private static boolean isExpiredHighlight(long time, FadingBlockHighlight fadingBlockHighlight) {
      return fadingBlockHighlight.isExpired(time);
   }

   private boolean fadeTimeVisibility(Long value) {
      return (Boolean)this.fadeSetting.getValue() && this.fadeSetting.isAvailable();
   }

   private boolean animationSpeedVisibility(Float value) {
      return (Boolean)this.animationSetting.getValue() && this.animationSetting.isAvailable();
   }
}
