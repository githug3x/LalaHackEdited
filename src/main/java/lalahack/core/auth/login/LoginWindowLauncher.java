package lalahack.core.auth.login;

import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.ActionEvent;
import java.util.Arrays;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import lalahack.core.auth.credentials.CredentialStore;
import lalahack.core.auth.credentials.StoredCredentials;
import lalahack.core.auth.session.AuthUser;
import lalahack.mod.gui.clickgui.AuthLoginWindow;
import lalahack.util.gui.DocumentChangeListener;
import lalahack.util.security.LoginWindowAdapter;
import lalahack.util.security.LoginWorker;

public final class LoginWindowLauncher {
   private LoginWindowLauncher() {
   }

   public static AuthUser authenticateWithWindow(String text) {
      AtomicReference<AuthUser> atomicReference = new AtomicReference<>();
      Runnable action = () -> openLoginDialog(text, atomicReference);

      try {
         if (SwingUtilities.isEventDispatchThread()) {
            action.run();
         } else {
            SwingUtilities.invokeAndWait(action);
         }
      } catch (Exception cause) {
         throw new IllegalStateException("Unable to open the lalahack.LaLaHack login window.", cause);
      }

      return (AuthUser)atomicReference.get();
   }

   private static void showLoginDialog(String text, AtomicReference atomicReference) {
      Optional<StoredCredentials> optional = CredentialStore.loadToken(text);
      AuthLoginWindow authLoginWindow = new AuthLoginWindow(text);
      authLoginWindow.getJTextField().setText(optional.map(StoredCredentials::getLabel).orElse(""));
      authLoginWindow.getJPasswordField().setText(optional.map(StoredCredentials::getLabel2).orElse(""));
      authLoginWindow.getJCheckBox().setSelected(optional.isPresent());
      AtomicBoolean atomicBoolean = new AtomicBoolean();
      AtomicReference atomicReference2 = new AtomicReference();
      Timer[] value = new Timer[]{null};
      Runnable action = () -> cancelAutoSignIn(value, authLoginWindow);
      authLoginWindow.getLoginWindowButton4().addActionListener(event -> handleCancelButton(action, event));
      authLoginWindow.getLoginWindowButton2().addActionListener(event -> copyHwidToClipboard(text, authLoginWindow, event));
      authLoginWindow.getLoginWindowButton().addActionListener(event -> handleLoginSubmit(action, atomicBoolean, atomicReference2, authLoginWindow, text, atomicReference, event));
      DocumentChangeListener documentChangeListener = new DocumentChangeListener(action);
      authLoginWindow.getJTextField().getDocument().addDocumentListener(documentChangeListener);
      authLoginWindow.getJPasswordField().getDocument().addDocumentListener(documentChangeListener);
      authLoginWindow.addWindowListener(new LoginWindowAdapter(optional, authLoginWindow, value, action, atomicBoolean, atomicReference2));
      authLoginWindow.runLoginLoop();
   }

   private static void handleLoginSubmit(
      Runnable action, AtomicBoolean atomicBoolean, AtomicReference atomicReference, AuthLoginWindow authLoginWindow, String text, AtomicReference atomicReference2, ActionEvent actionEvent
   ) {
      action.run();
      if (!atomicBoolean.get() && atomicReference.get() == null) {
         String text2 = authLoginWindow.getJTextField().getText().trim();
         char[] value = authLoginWindow.getJPasswordField().getPassword();
         if (!text2.isEmpty() && value.length != 0) {
            String text3 = new String(value);
            Arrays.fill(value, '\u0000');
            boolean flag = authLoginWindow.getJCheckBox().isSelected();
            authLoginWindow.setControlsEnabled(true);
            authLoginWindow.setStatus("Connecting and verifying your account\u2026", false);
            LoginWorker loginWorker = new LoginWorker(text2, text3, text, atomicBoolean, authLoginWindow, flag, atomicReference2, atomicReference);
            atomicReference.set(loginWorker);
            loginWorker.execute();
         } else {
            Arrays.fill(value, '\u0000');
            authLoginWindow.setStatus("Enter your username and password.", true);
            if (text2.isEmpty()) {
               authLoginWindow.getJTextField().requestFocusInWindow();
            } else {
               authLoginWindow.getJPasswordField().requestFocusInWindow();
            }
         }
      }
   }

   private static void copyHwidToClipboard(String text, AuthLoginWindow authLoginWindow, ActionEvent actionEvent) {
      try {
         Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(text), null);
         authLoginWindow.setStatus("HWID copied.", false);
      } catch (RuntimeException runtimeException) {
         authLoginWindow.setStatus("Clipboard is busy. Please try again.", true);
      }
   }

   private static void handleCancelButton(Runnable action, ActionEvent actionEvent) {
      action.run();
   }

   private static void cancelAutoSignIn(Timer[] value, AuthLoginWindow authLoginWindow) {
      if (value[0] != null) {
         value[0].stop();
         value[0] = null;
         authLoginWindow.setStatus("Auto sign-in cancelled. You can sign in manually.", false);
      }

      authLoginWindow.setExtraButtonVisible(false);
   }

   private static void openLoginDialog(String text, AtomicReference atomicReference) {
      showLoginDialog(text, atomicReference);
   }
}
