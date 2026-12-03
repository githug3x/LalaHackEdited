package lalahack.util.security;

import java.awt.event.ActionEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import lalahack.mod.gui.clickgui.AuthLoginWindow;
public class LoginWindowAdapter extends WindowAdapter {
   final Optional optional;
   final AuthLoginWindow authLoginWindow;
   final Timer[] timerArray;
   final Runnable runnable;
   final AtomicBoolean atomicBoolean;
   final AtomicReference atomicReference;

   public LoginWindowAdapter(Optional optional2, AuthLoginWindow authLoginWindow2, Timer[] value, Runnable action, AtomicBoolean atomicBoolean2, AtomicReference atomicReference2) {
      this.optional = optional2;
      this.authLoginWindow = authLoginWindow2;
      this.timerArray = value;
      this.runnable = action;
      this.atomicBoolean = atomicBoolean2;
      this.atomicReference = atomicReference2;
   }

   @Override
   public void windowOpened(WindowEvent windowEvent) {
      if (this.optional.isPresent()) {
         int[] values = new int[]{2};
         this.authLoginWindow.setExtraButtonVisible(true);
         this.authLoginWindow.setStatus("Saved login found. Signing in in 2 seconds.", false);
         this.timerArray[0] = new Timer(1000, event -> countdownTick(values, this.runnable, this.authLoginWindow, event));
         this.timerArray[0].start();
      } else {
         this.authLoginWindow.getJTextField().requestFocusInWindow();
      }
   }

   @Override
   public void windowClosing(WindowEvent windowEvent) {
      this.cancelAndClose();
   }

   @Override
   public void windowClosed(WindowEvent windowEvent) {
      this.cancelAndClose();
   }

   private void cancelAndClose() {
      this.atomicBoolean.set(true);
      this.runnable.run();
      SwingWorker swingWorker = (SwingWorker)this.atomicReference.get();
      if (swingWorker != null) {
         swingWorker.cancel(true);
      }
   }

   private static void countdownTick(int[] values, Runnable action, AuthLoginWindow authLoginWindow2, ActionEvent actionEvent) {
      if (--values[0] <= 0) {
         action.run();
         authLoginWindow2.getLoginWindowButton().doClick();
      } else {
         authLoginWindow2.setStatus("Saved login found. Signing in in " + values[0] + " second(s).", false);
      }
   }
}
