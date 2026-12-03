package lalahack.util.domain.security;

import java.util.Map;
import lalahack.mod.gui.clickgui.MusicScreen;
import lalahack.util.domain.common.game_state.ScanListener;
import lalahack.util.types.records.ScanState;
public class MusicLoginCallback implements ScanListener {
   final MusicScreen musicScreen;

   public MusicLoginCallback(MusicScreen musicScreen2) {
      this.musicScreen = musicScreen2;
   }

   @Override
   public void postStateChange(ScanState scanState, String text) {
      MusicScreen.getVar0Client(this.musicScreen).execute(() -> this.updateLoginStatus(text));
   }

   @Override
   public void onLoginResponse(Map map) {
      MusicScreen.getVar0Client(this.musicScreen).execute(() -> this.applyLoginCookies(map));
   }

   private void applyLoginCookies(Map map) {
      this.musicScreen.musicPlayerManager.getMusicApiClient().setCookies(map);
      this.musicScreen.loginQrStatusText = "\u767b\u5f55\u6210\u529f";
      this.musicScreen.cancelLogin();
   }

   private void updateLoginStatus(String text) {
      this.musicScreen.loginQrStatusText = text == null ? "" : text;
   }
}
