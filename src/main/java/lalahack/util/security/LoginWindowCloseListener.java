package lalahack.util.security;

import java.awt.SecondaryLoop;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import lalahack.mod.gui.clickgui.AuthLoginWindow;
public class LoginWindowCloseListener extends WindowAdapter {
   final SecondaryLoop secondaryLoop;

   public LoginWindowCloseListener(AuthLoginWindow authLoginWindow, SecondaryLoop secondaryLoop2) {
      this.secondaryLoop = secondaryLoop2;
   }

   @Override
   public void windowClosed(WindowEvent windowEvent) {
      this.secondaryLoop.exit();
   }
}
