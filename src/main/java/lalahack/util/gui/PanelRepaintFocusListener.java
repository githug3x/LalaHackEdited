package lalahack.util.gui;

import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.JPanel;
public class PanelRepaintFocusListener extends FocusAdapter {
   final JPanel jPanel;

   public PanelRepaintFocusListener(JPanel jPanel2) {
      this.jPanel = jPanel2;
   }

   @Override
   public void focusGained(FocusEvent focusEvent) {
      this.jPanel.repaint();
   }

   @Override
   public void focusLost(FocusEvent focusEvent) {
      this.jPanel.repaint();
   }
}
