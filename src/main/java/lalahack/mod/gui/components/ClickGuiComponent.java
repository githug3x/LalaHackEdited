package lalahack.mod.gui.components;

import java.awt.Color;
import net.minecraft.client.gui.DrawContext;
import lalahack.mod.settings.enums.ui.Configurable;
import lalahack.util.gui.FontRendererUtil;
public class ClickGuiComponent extends Configurable {
   public static DrawContext context;
   protected float amount;
   protected float y;
   protected int countValue;
   protected int height;
   private boolean flagValue;

   public ClickGuiComponent(String text) {
      super(text);
   }

   public void setPosition(float value, float value2) {
      this.amount = value;
      this.y = value2;
   }

   public void drawScreen(DrawContext context, int index, int index2, float value) {
   }

   public void mouseClicked(int index, int index2, int index3) {
   }

   public void mouseReleased(int index, int index2, int index3) {
   }

   public void update() {
   }

   public void onKeyTyped(String text, int index) {
   }

   public boolean onKeyPressed(int index) {
      return false;
   }

   public float getAmount() {
      return this.amount;
   }

   public float getAmount2() {
      return this.y;
   }

   public int getCountValue() {
      return this.countValue;
   }

   public void setCountValue(int index) {
      this.countValue = index;
   }

   public int getHeight() {
      return this.height;
   }

   public void setCountValue2(int index) {
      this.height = index;
   }

   public boolean isFlagValue() {
      return this.flagValue;
   }

   public boolean setExpanded(boolean flag) {
      this.flagValue = flag;
      return this.flagValue;
   }

   protected void drawText(String text, double value, double value2, Color color) {
      this.drawText(text, value, value2, color.hashCode());
   }

   protected void drawText(String text, double value, double value2, int index) {
      FontRendererUtil.drawText(context, text, value, value2, index, false);
   }

   public boolean isHovering(int index, int index2) {
      return false;
   }
}
