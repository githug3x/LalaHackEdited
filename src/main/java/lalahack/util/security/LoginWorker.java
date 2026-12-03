package lalahack.util.security;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.SwingWorker;
import lalahack.core.auth.clients.AuthApiClient;
import lalahack.core.auth.credentials.CredentialStore;
import lalahack.core.auth.session.AuthManager;
import lalahack.core.auth.session.AuthUser;
import lalahack.mod.gui.clickgui.AuthLoginWindow;
public class LoginWorker extends SwingWorker {
   final String label;
   final String password;
   final String hardwareId;
   final AtomicBoolean atomicBoolean;
   final AuthLoginWindow authLoginWindow;
   final boolean flagValue;
   final AtomicReference atomicReference;
   final AtomicReference inFlightWorker;

   public LoginWorker(String text, String text2, String text3, AtomicBoolean atomicBoolean2, AuthLoginWindow authLoginWindow2, boolean flag, AtomicReference atomicReference3, AtomicReference atomicReference4) {
      this.label = text;
      this.password = text2;
      this.hardwareId = text3;
      this.atomicBoolean = atomicBoolean2;
      this.authLoginWindow = authLoginWindow2;
      this.flagValue = flag;
      this.atomicReference = atomicReference3;
      this.inFlightWorker = atomicReference4;
   }

   protected AuthLoginResult performLogin() {
      return AuthApiClient.createLocalLoginResult(this.label, this.password, this.hardwareId);
   }

   @Override
   protected void done() {

      try {
         if (this.atomicBoolean.get() || this.isCancelled() || !this.authLoginWindow.isDisplayable()) {
            return;
         }

         AuthLoginResult authLoginResult = (AuthLoginResult)this.get();
         AuthUser authUser = AuthManager.applyLoginResult(authLoginResult, this.hardwareId);
         if (authUser != null) {
            if (this.flagValue) {
               try {
                  CredentialStore.saveToken(this.hardwareId, this.label, this.password);
               } catch (IOException iOException) {
                  System.err.println("lalahack.LaLaHack: remembered login could not be saved.");
               }
            } else {
               try {
                  CredentialStore.deleteIfExists();
               } catch (IOException caught) {
               }
            }

            this.atomicReference.set(authUser);
            this.authLoginWindow.getJPasswordField().setText("");
            this.authLoginWindow.dispose();
            return;
         }

         this.authLoginWindow
            .setStatus(
               authLoginResult != null && authLoginResult.getLabel6() != null && authLoginResult.getLabel6().matches("[\\x20-\\x7E\\r\\n\\t]*")
                  ? authLoginResult.getLabel6()
                  : "Sign-in failed. Check your account and try again.",
               true
            );
      } catch (Exception cause) {
         if (!this.atomicBoolean.get() && this.authLoginWindow.isDisplayable()) {
            this.authLoginWindow.setStatus("Sign-in request failed. Check your connection.", true);
         }
      } finally {
         this.inFlightWorker.set(null);
         if (this.authLoginWindow.isDisplayable()) {
            this.authLoginWindow.setControlsEnabled(false);
         }
      }
   }

   @Override
   protected Object doInBackground() throws Exception {
      return this.performLogin();
   }
}
