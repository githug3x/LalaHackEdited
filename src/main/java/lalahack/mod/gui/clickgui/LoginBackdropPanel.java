package lalahack.mod.gui.clickgui;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JPanel;
public class LoginBackdropPanel extends JPanel {
   boolean flagValue;

   LoginBackdropPanel() {
      this.setOpaque(false);
   }

   @Override
   protected void paintComponent(Graphics graphics) {
      Graphics2D graphics2D = (Graphics2D)graphics.create();
      graphics2D.setComposite(AlphaComposite.Src);
      graphics2D.setColor(new Color(10, 15, 24, this.flagValue ? 54 : 255));
      graphics2D.fillRect(0, 0, this.getWidth(), this.getHeight());
      graphics2D.setComposite(AlphaComposite.SrcOver);
      graphics2D.setColor(new Color(210, 222, 244, 48));
      graphics2D.drawRect(0, 0, this.getWidth() - 1, this.getHeight() - 1);
      graphics2D.dispose();
   }
}
