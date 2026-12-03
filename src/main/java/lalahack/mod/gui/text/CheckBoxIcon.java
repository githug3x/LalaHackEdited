package lalahack.mod.gui.text;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.Icon;
import lalahack.mod.gui.clickgui.AuthLoginWindow;
public class CheckBoxIcon implements Icon {
   private final boolean flagValue;

   public CheckBoxIcon(boolean IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll11ll) {
      this.flagValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll11ll;
   }

   @Override
   public int getIconWidth() {
      return 16;
   }

   @Override
   public int getIconHeight() {
      return 16;
   }

   @Override
   public void paintIcon(Component component, Graphics graphics, int index, int index2) {
      Graphics2D graphics2D = AuthLoginWindow.createAntialiasedGraphics(graphics);
      graphics2D.translate(index, index2);
      graphics2D.setColor(this.flagValue ? AuthLoginWindow.accentColor : new Color(34, 42, 61));
      graphics2D.fillRoundRect(0, 0, 15, 15, 5, 5);
      graphics2D.setColor(this.flagValue ? new Color(25, 33, 58) : new Color(112, 129, 161));
      if (this.flagValue) {
         graphics2D.setStroke(new BasicStroke(1.7F));
         graphics2D.drawLine(4, 8, 7, 11);
         graphics2D.drawLine(7, 11, 12, 5);
      } else {
         graphics2D.drawRoundRect(0, 0, 15, 15, 5, 5);
      }

      graphics2D.dispose();
   }

   public boolean isFlagValue() {
      return this.flagValue;
   }
}
