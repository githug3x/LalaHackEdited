package lalahack.mod.gui.hud;

import bichi.event.system.Subscribe;
import net.minecraft.client.gui.screen.ChatScreen;
import org.joml.Vector2f;
import lalahack.api.events.input.MouseButtonEvent;
import lalahack.api.events.render.Render2DEvent;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.gui.FontRendererUtil;
import lalahack.util.render.effects.Render2DUtil;
import lalahack.util.types.settings.Setting;

public abstract class DraggableHudElement extends Module {
   public final Setting<Vector2f> positionSetting = this.addVector2f("Position", 0.5F, 0.5F);
   private float amount;
   private float dragOffsetY;
   private float elementWidth;
   private float elementHeight;
   private boolean flagValue;
   private boolean dragging;

   public DraggableHudElement(String text, String text2, float value, float value2) {
      super(text, text2, Category.HUD);
      this.elementWidth = value;
      this.elementHeight = value2;
   }

   public float getResolvedX() {
      float value = (float)mc.getWindow().getScaledWidth() * ((Vector2f)this.positionSetting.getValue()).x();
      return this.isRightAligned() ? value - this.elementWidth : value;
   }

   public float getResolvedY() {
      float value = (float)(mc.getWindow().getScaledHeight() - 14);
      float value2 = (float)mc.getWindow().getScaledHeight() * ((Vector2f)this.positionSetting.getValue()).y();
      float value3 = value2 + this.getAmount4();
      if (mc.currentScreen instanceof ChatScreen) {
         value2 = Math.min(value3, value) - this.getAmount4();
      }

      return value2;
   }

   @Subscribe
   public void onRender2DEvent(Render2DEvent event) {
      this.render(event);
   }

   @Subscribe
   public void onMouseButtonEvent(MouseButtonEvent mouseButtonEvent) {
      if (mc.currentScreen instanceof HudEditorScreen && !isNotInGame()) {
         if (mouseButtonEvent.getCountValue2() == 0) {
            this.dragging = false;
            this.flagValue = false;
            HudEditorScreen.getInstance().draggableHudElement = null;
         }

         if (mouseButtonEvent.getCountValue2() == 1 && this.isMouseOver()) {
            this.dragging = true;
         }
      }
   }

   protected void render(Render2DEvent event) {
      if (mc.currentScreen instanceof HudEditorScreen && !isNotInGame()) {
         float value = this.getResolvedX();
         float value2 = this.getResolvedY();
         if (this.dragging) {
            if (!this.flagValue && this.isMouseOver() && HudEditorScreen.getInstance().draggableHudElement == null) {
               this.amount = (float)this.getMouseX() - value;
               this.dragOffsetY = (float)this.getMouseY() - value2;
               this.flagValue = true;
               HudEditorScreen.getInstance().draggableHudElement = this;
            }

            if (this.flagValue) {
               float value3 = Math.min(Math.max((float)this.getMouseX() - this.amount, 0.0F), (float)mc.getWindow().getScaledWidth() - this.elementWidth);
               float value4 = Math.min(Math.max((float)this.getMouseY() - this.dragOffsetY, 0.0F), (float)mc.getWindow().getScaledHeight() - this.elementHeight);
               float value5 = this.isRightAligned() ? value3 + this.elementWidth : value3;
               ((Vector2f)this.positionSetting.getValue()).x = value5 / (float)mc.getWindow().getScaledWidth();
               ((Vector2f)this.positionSetting.getValue()).y = value4 / (float)mc.getWindow().getScaledHeight();
            }
         } else {
            this.flagValue = false;
         }

         boolean flag = this.isMouseOver() && !HudEditorScreen.getInstance().flagValue;
         if (HudEditorScreen.getInstance().draggableHudElement != null) {
            flag = HudEditorScreen.getInstance().draggableHudElement == this;
         }

         if (flag) {
            int index = FontRendererUtil.getWidth(this.getName());
            int index2 = FontRendererUtil.getFontHeight();
            float value6 = value + this.elementWidth + 5.0F;
            if (value6 + (float)index > (float)mc.getWindow().getScaledWidth()) {
               value6 = value - 5.0F - (float)index;
            }

            FontRendererUtil.drawText(event.getContext(), this.getName(), (double)value6, (double)(value2 + this.elementHeight / 2.0F - (float)index2 / 2.0F), -1, true);
            HudEditorScreen.getInstance().flagValue = true;
         }

         Render2DUtil.drawBorder(
            event.getContext(),
            value - 1.0F,
            value2 - 1.0F,
            value + this.elementWidth + 1.0F,
            value2 + this.elementHeight + 1.0F,
            lalahack.LaLaHack.themeColor.getColor().getRGB(),
            1.0F
         );
      }
   }

   public int getMouseX() {
      return (int)(mc.mouse.getX() / (double)mc.getWindow().getScaleFactor());
   }

   public int getMouseY() {
      return (int)(mc.mouse.getY() / (double)mc.getWindow().getScaleFactor());
   }

   public void setBoundsAndSavePosition(float value, float value2, float value3, float value4) {
      this.elementWidth = value3;
      this.elementHeight = value4;
      float value5 = this.isRightAligned() ? value + value3 : value;
      ((Vector2f)this.positionSetting.getValue()).x = value5 / (float)mc.getWindow().getScaledWidth();
      ((Vector2f)this.positionSetting.getValue()).y = value2 / (float)mc.getWindow().getScaledHeight();
   }

   public boolean isMouseOver() {
      float value = this.getResolvedX();
      float value2 = this.getResolvedY();
      int index = this.getMouseX();
      int index2 = this.getMouseY();
      return (float)index >= value - 1.0F
         && (float)index <= value + this.elementWidth + 1.0F
         && (float)index2 >= value2 - 1.0F
         && (float)index2 <= value2 + this.elementHeight + 1.0F;
   }

   public float getAmount3() {
      return this.elementWidth;
   }

   public float getAmount4() {
      return this.elementHeight;
   }

   public void setAmount3(float value) {
      this.elementWidth = value;
   }

   public void setAmount4(float value) {
      this.elementHeight = value;
   }

   protected boolean isRightAligned() {
      return false;
   }
}
