package lalahack.mod.gui.hud;

import java.awt.Color;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.ShulkerBoxScreenHandler;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.gui.DrawContext;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import lalahack.api.events.render.Render2DEvent;
import lalahack.mod.modules.combat.AutoRegearModule;
import lalahack.util.gui.FontRendererUtil;
import lalahack.util.gui.ScreenProjectionUtil;
import lalahack.util.render.effects.EspRenderMode;
import lalahack.util.types.settings.Setting;
public class AutoRegearHud extends DraggableHudElement {
   public static AutoRegearHud INSTANCE;
   public final Setting<EspRenderMode> displayModeSetting = this.addEnum("DisplayMode", EspRenderMode.WORLD);
   public final Setting<Double> worldYOffsetSetting = this.addNumber("WorldYOffset", 0.8, 0.0, 3.0, 0.1);
   public final Setting<Boolean> backgroundSetting = this.addBoolean("Background", true);
   public final Setting<Color> bgColorSetting = this.addColor("BgColor", 0, 0, 0, 120);
   public final Setting<Boolean> outlineSetting = this.addBoolean("Outline", true);
   public final Setting<Color> outlineColorSetting = this.addColor("OutlineColor", 116, 222, 222, 154);
   public final Setting<Boolean> titleSetting = this.addBoolean("Title", true);
   public final Setting<Color> textColorSetting = this.addColor("TextColor", 255, 255, 255, 255);

   public AutoRegearHud() {
      super("Regear", "Displays AutoRegear's silent container contents.", 166.0F, 58.0F);
      INSTANCE = this;
      this.worldYOffsetSetting.setVisibility(this::worldYOffsetVisibility);
      this.bgColorSetting.setParent(this.backgroundSetting);
      this.outlineColorSetting.setParent(this.outlineSetting);
      this.textColorSetting.setParent(this.titleSetting);
   }

   @Override
   protected void render(Render2DEvent event) {
      short value = 166;
      byte value2 = 58;
      this.setAmount3(166.0F);
      this.setAmount4(58.0F);
      super.render(event);
      if (!isNotInGame()) {
         boolean flag = mc.currentScreen instanceof HudEditorScreen;
         if (flag || this.isHudVisible()) {
            if (flag || mc.player.currentScreenHandler instanceof GenericContainerScreenHandler || mc.player.currentScreenHandler instanceof ShulkerBoxScreenHandler) {
               int index;
               int index2;
               if (this.displayModeSetting.getValue() == EspRenderMode.WORLD && !flag) {
                  BlockPos pos = AutoRegearModule.INSTANCE.blockPos;
                  if (pos == null) {
                     return;
                  }

                  Vec3d vec = Vec3d.ofCenter(pos).add(0.0, (Double)this.worldYOffsetSetting.getValue(), 0.0);
                  Matrix4f matrix = ScreenProjectionUtil.buildProjectionMatrix();
                  Vector3f vec2 = ScreenProjectionUtil.project(vec, matrix);
                  if (vec2 == null) {
                     return;
                  }

                  index = (int)(vec2.x - 83.0F);
                  index2 = (int)(vec2.y - 58.0F);
               } else {
                  index = (int)this.getResolvedX();
                  index2 = (int)this.getResolvedY();
               }

               DrawContext context = event.getContext();
               if ((Boolean)this.titleSetting.getValue()) {
                  FontRendererUtil.drawText(
                     context, "Regear", (double)index, (double)(index2 - FontRendererUtil.getFontHeight() - 2), ((Color)this.textColorSetting.getValue()).getRGB(), true
                  );
               }

               if ((Boolean)this.backgroundSetting.getValue()) {
                  context.fill(index, index2, index + value, index2 + value2, ((Color)this.bgColorSetting.getValue()).getRGB());
               }

               if ((Boolean)this.outlineSetting.getValue()) {
                  this.drawHudBorder(context, index, index2, value, value2, ((Color)this.outlineColorSetting.getValue()).getRGB());
               }

               for (int i = 0; i < 27; i++) {
                  ItemStack stack = flag ? ItemStack.EMPTY : mc.player.currentScreenHandler.getSlot(i).getStack();
                  if (!stack.isEmpty()) {
                     int index3 = index + 2 + i % 9 * 18 + 1;
                     int index4 = index2 + 2 + i / 9 * 18 + 1;
                     context.drawItem(stack, index3, index4);
                     context.drawStackOverlay(mc.textRenderer, stack, index3, index4);
                  }
               }
            }
         }
      }
   }

   private boolean isHudVisible() {
      return AutoRegearModule.INSTANCE != null && AutoRegearModule.INSTANCE.isEnabled() && AutoRegearModule.INSTANCE.silentTriggered;
   }

   private void drawHudBorder(DrawContext context, int index, int index2, int index3, int index4, int index5) {
      context.fill(index, index2, index + index3, index2 + 1, index5);
      context.fill(index, index2 + index4 - 1, index + index3, index2 + index4, index5);
      context.fill(index, index2 + 1, index + 1, index2 + index4 - 1, index5);
      context.fill(index + index3 - 1, index2 + 1, index + index3, index2 + index4 - 1, index5);
   }

   private boolean worldYOffsetVisibility(Double value) {
      return this.displayModeSetting.getValue() == EspRenderMode.WORLD;
   }
}
