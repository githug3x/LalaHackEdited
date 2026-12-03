package lalahack.mod.gui.components;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JButton;
import javax.swing.border.EmptyBorder;
import lalahack.mod.gui.clickgui.AuthLoginWindow;
public class LoginWindowButton extends JButton {
   private final boolean flagValue;

   public LoginWindowButton(String text, boolean flag) {
      super(text);
      this.flagValue = flag;
      this.setFont(AuthLoginWindow.createFont(flag ? 14 : 11, flag ? 1 : 0));
      this.setForeground(flag ? new Color(18, 25, 52) : AuthLoginWindow.textColor);
      this.setContentAreaFilled(false);
      this.setBorderPainted(false);
      this.setFocusPainted(false);
      this.setOpaque(false);
      this.setCursor(Cursor.getPredefinedCursor(12));
      this.setBorder(new EmptyBorder(4, 8, 4, 8));
   }

   @Override
   protected void paintComponent(Graphics graphics) {
      Graphics2D graphics2D = AuthLoginWindow.createAntialiasedGraphics(graphics);
      if (!this.isEnabled()) {
         graphics2D.setComposite(AlphaComposite.SrcOver.derive(0.45F));
      }

      if (this.flagValue) {
         graphics2D.setPaint(new GradientPaint(0.0F, 0.0F, new Color(185, 194, 255), (float)this.getWidth(), (float)this.getHeight(), new Color(135, 174, 247)));
      } else {
         graphics2D.setColor(new Color(148, 166, 216, this.getModel().isRollover() ? 35 : 14));
      }

      graphics2D.fillRoundRect(0, 0, this.getWidth(), this.getHeight(), 12, 12);
      if (this.getModel().isPressed()) {
         graphics2D.setColor(new Color(0, 0, 0, 24));
         graphics2D.fillRoundRect(0, 0, this.getWidth(), this.getHeight(), 12, 12);
      }

      if (this.hasFocus()) {
         graphics2D.setColor(AuthLoginWindow.accentColor);
         graphics2D.drawRoundRect(1, 1, this.getWidth() - 3, this.getHeight() - 3, 11, 11);
      }

      graphics2D.setFont(this.getFont());
      graphics2D.setColor(this.isEnabled() ? this.getForeground() : AuthLoginWindow.textColor);
      FontMetrics fontMetrics = graphics2D.getFontMetrics();
      graphics2D.drawString(this.getText(), (this.getWidth() - fontMetrics.stringWidth(this.getText())) / 2, (this.getHeight() - fontMetrics.getHeight()) / 2 + fontMetrics.getAscent());
      graphics2D.dispose();
   }
}
