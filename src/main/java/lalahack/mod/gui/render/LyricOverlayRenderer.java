package lalahack.mod.gui.render;

import bichi.event.system.Subscribe;
import net.minecraft.client.gui.DrawContext;
import lalahack.api.events.render.Render2DEvent;
import lalahack.api.runtime.Globals;
import lalahack.core.media.MusicConfig;
import lalahack.core.media.MusicPlayerManager;
import lalahack.mod.gui.hud.MusicPlayerHud;
import lalahack.util.domain.common.media.SongInfo;
import lalahack.util.gui.TextDrawUtil;

public final class LyricOverlayRenderer {
   private final MusicPlayerManager musicPlayerManager;
   private final MusicConfig musicConfig;

   public LyricOverlayRenderer(MusicPlayerManager musicPlayerManager2, MusicConfig musicConfig2) {
      this.musicPlayerManager = musicPlayerManager2;
      this.musicConfig = musicConfig2;
   }

   @Subscribe
   public void onRender2DEvent(Render2DEvent event) {
      if (Globals.mc != null && Globals.mc.getWindow() != null && this.musicConfig.flagValue) {
         SongInfo song = this.musicPlayerManager.getSongInfo();
         if (song != null) {
            this.renderLyrics(event.getContext(), song);
         }
      }
   }

   private void renderLyrics(DrawContext context, SongInfo song) {
      MusicPlayerHud musicPlayerHud = lalahack.LaLaHack.moduleManager == null ? null : (MusicPlayerHud)lalahack.LaLaHack.moduleManager.getModule(MusicPlayerHud.class);
      if (musicPlayerHud != null) {
         float value = (Float)musicPlayerHud.lyricSizeSetting.getValue();
         boolean flag = (Boolean)musicPlayerHud.lyricShadowSetting.getValue();
         int index = Globals.mc.getWindow().getScaledWidth();
         int index2 = Globals.mc.getWindow().getScaledHeight();
         long time = this.musicPlayerManager.getPlaybackPosition();
         String text = this.musicPlayerManager.getLyricLineAt(time);
         float value2 = (float)index2 - 54.0F + (Float)musicPlayerHud.lyricYSetting.getValue();
         float value3 = (float)TextDrawUtil.getHeightAtScale(value) + 3.0F;
         if (text != null && !text.isBlank()) {
            TextDrawUtil.drawCenteredStringScaled(context, text, (float)index / 2.0F, value2, value, -1, flag);
            if ((Boolean)musicPlayerHud.lyricNextLineSetting.getValue()) {
               String text2 = this.musicPlayerManager.getCurrentLyric(time);
               if (text2 != null && !text2.isBlank()) {
                  TextDrawUtil.drawCenteredStringScaled(context, text2, (float)index / 2.0F, value2 + value3, value, -1761607681, flag);
               }
            }
         } else {
            TextDrawUtil.drawCenteredStringScaled(context, song.getLabel2() + " - " + song.getLabel3(), (float)index / 2.0F, value2, value, -4934476, flag);
         }
      }
   }
}
