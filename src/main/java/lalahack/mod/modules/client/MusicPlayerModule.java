package lalahack.mod.modules.client;

import java.util.Locale;
import lalahack.api.runtime.Globals;
import lalahack.core.media.MusicConfig;
import lalahack.core.media.MusicPlayerManager;
import lalahack.mod.gui.clickgui.MusicScreen;
import lalahack.mod.gui.media.MusicProvider;
import lalahack.mod.gui.render.LyricOverlayRenderer;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.types.settings.Setting;
public class MusicPlayerModule extends Module {
   private static final MusicPlayerManager constantValue = new MusicPlayerManager();
   private static final MusicConfig musicConfig = MusicConfig.load();
   public final Setting setting = this.addEnum("Source", getMusicProvider());
   public final Setting bitrateSetting = this.addNumber("Bitrate", musicConfig.countValue, 128, 999, 1);
   private static MusicPlayerModule musicPlayerModule;

   public MusicPlayerModule() {
      super("MusicPlayer", "Netease music player with lyrics and a mini HUD.", Category.CLIENT);
      musicPlayerModule = this;
      constantValue.setVolume(musicConfig.amount);
      this.updateHudScale();
      Globals.eventBus.register(new LyricOverlayRenderer(constantValue, musicConfig));
   }

   public static MusicPlayerModule getMusicPlayerModule() {
      return musicPlayerModule;
   }

   public static MusicPlayerManager getConstantValue() {
      return constantValue;
   }

   public static MusicConfig getConstantValue2() {
      return musicConfig;
   }

   private static MusicProvider getMusicProvider() {
      if (musicConfig.label == null) {
         return MusicProvider.NETEASE;
      } else {
         try {
            return MusicProvider.valueOf(musicConfig.label.trim().toUpperCase(Locale.ROOT));
         } catch (Throwable cause) {
            return MusicProvider.NETEASE;
         }
      }
   }

   private void updateHudScale() {
      int index = this.bitrateSetting == null ? musicConfig.countValue : (Integer)this.bitrateSetting.getValue();
      int index2 = index >= 870 ? 999 : (index >= 530 ? 740 : (index >= 256 ? 320 : (index >= 160 ? 192 : 128)));
      constantValue.getMusicApiClient()
         .setCookie((this.setting == null ? MusicProvider.NETEASE : (MusicProvider)this.setting.getValue()).name().toLowerCase(Locale.ROOT));
      constantValue.getMusicApiClient().setBitrate(index2);
      musicConfig.label = constantValue.getMusicApiClient().getLabel();
      musicConfig.countValue = constantValue.getMusicApiClient().getCountValue();
      musicConfig.save();
   }

   @Override
   public void onEnable() {
      if (mc != null) {
         this.updateHudScale();
         mc.setScreen(new MusicScreen(constantValue, musicConfig));
      }

      this.syncState();
   }
}
