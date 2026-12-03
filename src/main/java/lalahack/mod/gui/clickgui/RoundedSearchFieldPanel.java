package lalahack.mod.gui.clickgui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JPanel;
import javax.swing.JTextField;
public class RoundedSearchFieldPanel extends JPanel {
   final JTextField jTextField;

   RoundedSearchFieldPanel(JTextField jTextField2) {
      super(new BorderLayout(6, 0));
      this.jTextField = jTextField2;
   }

   @Override
   protected void paintComponent(Graphics graphics) {
      Graphics2D graphics2D = AuthLoginWindow.createAntialiasedGraphics(graphics);
      graphics2D.setColor(new Color(8, 13, 25, 160));
      graphics2D.fillRoundRect(0, 0, this.getWidth(), this.getHeight(), 13, 13);
      graphics2D.setColor(this.jTextField.hasFocus() ? AuthLoginWindow.accentColor : new Color(139, 156, 196, 62));
      graphics2D.drawRoundRect(0, 0, this.getWidth() - 1, this.getHeight() - 1, 13, 13);
      graphics2D.dispose();
   }
}
