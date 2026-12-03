package lalahack.util.security;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import lalahack.mod.gui.clickgui.AuthLoginWindow;
public class LoginWindowCloseAdapter extends WindowAdapter {
   final AuthLoginWindow authLoginWindow;

   public LoginWindowCloseAdapter(AuthLoginWindow authLoginWindow2) {
      this.authLoginWindow = authLoginWindow2;
   }

   public void onWindowClosing(WindowEvent windowEvent) {
      this.authLoginWindow.jProgressBar.setIndeterminate(false);
      this.authLoginWindow.jPasswordField.setText("");
   }
}
