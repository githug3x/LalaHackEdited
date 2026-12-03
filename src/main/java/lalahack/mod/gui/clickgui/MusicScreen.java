package lalahack.mod.gui.clickgui;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.gui.Click;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import lalahack.core.media.MusicConfig;
import lalahack.core.media.MusicPlayerManager;
import lalahack.core.media.NeteaseLoginManager;
import lalahack.mod.gui.media.MusicSource;
import lalahack.mod.gui.render.RoundedBlurRenderer;
import lalahack.mod.gui.render.RoundedRectRenderer;
import lalahack.mod.gui.text.IconGlyphConstants;
import lalahack.util.domain.common.media.SongInfo;
import lalahack.util.domain.common.media.SongListSupplier;
import lalahack.util.domain.security.MusicLoginCallback;
import lalahack.util.gui.TextDrawUtil;
import lalahack.util.render.effects.Render2DUtil;
import lalahack.util.types.options.RepeatMode;

public final class MusicScreen extends Screen {
   public final MusicPlayerManager musicPlayerManager;
   private final MusicConfig musicConfig;
   private final NeteaseLoginManager neteaseLoginManager = NeteaseLoginManager.getInstance();
   private final List<SongInfo> listValue = new ArrayList<>();
   private MusicSource musicSource = MusicSource.EXPLORE;
   private String label = "";
   private boolean flagValue;
   private boolean listLoading;
   private String statusMessage = "";
   private float amount;
   private long timeValue = System.currentTimeMillis();
   private boolean loginPanelVisible;
   private String loginCodeInput;
   private Identifier identifier;
   public String loginQrStatusText = "";
   private boolean draggingProgress;
   private boolean draggingVolume;
   private final List<SongInfo> stationSongs = new ArrayList<>();
   private boolean stationModeActive;
   private boolean stationTopUpPending;
   private long stationRetryAt;
   private int countValue;
   private int panelTopY;
   private int panelWidth;
   private int panelHeight;
   private SongInfo songInfo;
   private long playbackPosition;
   private long songDuration;
   private boolean playing;
   private float volume;

   public MusicScreen(MusicPlayerManager musicPlayerManager2, MusicConfig musicConfig2) {
      super(Text.literal("Music"));
      this.musicPlayerManager = musicPlayerManager2;
      this.musicConfig = musicConfig2;
      this.label = musicConfig2.searchQuery == null ? "" : musicConfig2.searchQuery;
   }

   public boolean shouldPause() {
      return false;
   }

   protected void init() {
      this.layout();
      if (!this.label.isBlank() && this.listValue.isEmpty()) {
         this.submitSearch();
      }
   }

   public void tick() {
      this.onPlaybackFinished();
   }

   private void layout() {
      this.panelWidth = Math.max(320, Math.min(560, this.width - 40));
      this.panelHeight = Math.max(220, Math.min(380, this.height - 40));
      this.countValue = (this.width - this.panelWidth) / 2;
      this.panelTopY = (this.height - this.panelHeight) / 2;
   }

   private int getListRight() {
      return this.countValue + 140;
   }

   private int getContentRight() {
      return this.countValue + this.panelWidth;
   }

   private int getListBottom() {
      return this.panelTopY + 46;
   }

   private int getListTop() {
      return this.panelTopY + this.panelHeight - 64;
   }

   private int getControlY() {
      return this.panelTopY + 10;
   }

   private int getSearchRight() {
      return this.getContentRight() - 14 - 26;
   }

   private int getHeaderRight() {
      return this.getSearchRight() - 4 - 26;
   }

   private int getListLeft() {
      return this.getListRight() + 14;
   }

   private int getSearchY() {
      return this.panelTopY + 10;
   }

   private int getSearchWidth() {
      return Math.max(60, Math.min(240, this.getHeaderRight() - 10 - this.getListLeft()));
   }

   private int getRowHeight() {
      int index = this.getHeaderTop() - 8 - (this.panelTopY + 52);
      return Math.max(27, Math.min(32, index / MusicSource.musicSourceArray.length));
   }

   private int getRowY(int index) {
      return this.panelTopY + 52 + index * this.getRowHeight();
   }

   private int getHeaderTop() {
      return this.getListTop() - 42;
   }

   private int getScrollbarX() {
      return this.countValue + 8;
   }

   private int getScrollbarHeight() {
      return this.panelWidth - 16;
   }

   private int getControlRight() {
      return this.getContentRight() - 14 - 60;
   }

   private float getProgressCenterX() {
      return (float)this.countValue + (float)this.panelWidth / 2.0F;
   }

   private float getProgressY() {
      return (float)this.getListTop() + 32.0F;
   }

   private int getListTopInset() {
      return this.getListTop() + 10 + 2;
   }

   private int getCenteredLeft() {
      return this.countValue + (this.panelWidth - 236) / 2;
   }

   private int getCenteredTop() {
      return this.panelTopY + (this.panelHeight - 264) / 2;
   }

   private int getLoginPanelX() {
      return this.getCenteredLeft() + 46;
   }

   private int getLoginPanelY() {
      return this.getCenteredTop() + 42;
   }

   private int getSearchFieldRight() {
      return this.getContentRight() - 14 - 8;
   }

   private int getSectionBottom() {
      return this.getSearchFieldRight() - 22;
   }

   private int getSongRowY(int index) {
      return this.getListBottom() + index * 46 - Math.round(this.amount);
   }

   private int getVisibleRows() {
      return Math.max(0, (int)(this.amount / 46.0F));
   }

   private int min() {
      return Math.min(this.listValue.size(), this.getVisibleRows() + (this.getListTop() - this.getListBottom()) / 46 + 2);
   }

   public void renderBackground(DrawContext context, int index, int index2, float value) {
   }

   public void render(DrawContext context, int index, int index2, float value) {
      this.layout();
      this.syncSongInfo();
      this.drawBackground(context, index, index2);
      this.drawListDivider(context, index, index2);
      if (this.loginPanelVisible) {
         this.drawLoginPanel(context, index, index2);
         this.drawLoginPrompt(context, index, index2);
      }
   }

   private void syncSongInfo() {
      this.songInfo = this.musicPlayerManager.getSongInfo();
      this.playbackPosition = this.musicPlayerManager.getPlaybackPosition();
      this.songDuration = this.songInfo == null ? 0L : this.songInfo.getTimeValue2();
      this.playing = this.musicPlayerManager.isFlagValue();
      this.volume = this.musicPlayerManager.getAmount();
   }

   private void drawBackground(DrawContext context, int index, int index2) {
      RoundedBlurRenderer.drawRoundedBlurRect(context, 8, (float)this.countValue, (float)this.panelTopY, (float)this.panelWidth, (float)this.panelHeight, 8.0F, -770436068);
      this.drawSourceTabs(context, index, index2);
      this.drawSearchField(context, index, index2);
      this.drawSongList(context, index, index2);
      this.drawScrollbar(context, index, index2);
   }

   private void drawSourceTabs(DrawContext context, int count, int count2) {
      for (int i = 0; i < MusicSource.musicSourceArray.length; i++) {
         this.drawSourceTab(context, count, count2, this.getRowY(i), this.musicSource == MusicSource.musicSourceArray[i]);
      }

      int index = this.getHeaderTop();
      if (this.isHovered((double)count, (double)count2, this.countValue, index, 140, 32)) {
         RoundedRectRenderer.drawRoundedRect(context, (float)(this.countValue + 8), (float)index, 124.0F, 32.0F, 4.0F, 352321535);
      }
   }

   private void drawSourceTab(DrawContext context, int index, int index2, int index3, boolean flag) {
      boolean flag2 = this.isHovered((double)index, (double)index2, this.countValue, index3, 140, 26);
      if (flag || flag2) {
         RoundedRectRenderer.drawRoundedRect(context, (float)(this.countValue + 8), (float)index3, 124.0F, 26.0F, 4.0F, flag ? 645688560 : 352321535);
      }

      if (flag) {
         RoundedRectRenderer.drawRoundedRect(context, (float)(this.countValue + 8), (float)index3 + 7.0F, 3.0F, 12.0F, 1.5F, -8622864);
      }
   }

   private void drawSearchField(DrawContext context, int index, int index2) {
      RoundedRectRenderer.drawRoundedRect(
         context, (float)this.getListLeft(), (float)this.getSearchY(), (float)this.getSearchWidth(), 26.0F, 4.0F, this.flagValue ? 645688560 : 637534208
      );
      this.drawSearchButton(context, index, index2, this.getHeaderRight(), this.musicConfig.flagValue);
      this.drawSearchButton(context, index, index2, this.getSearchRight(), this.musicConfig.searchOpen);
   }

   private void drawSearchButton(DrawContext context, int index, int index2, int index3, boolean flag) {
      int index4 = this.getControlY();
      if (flag || this.isHovered((double)index, (double)index2, index3, index4, 26, 26)) {
         RoundedRectRenderer.drawRoundedRect(context, (float)index3, (float)index4, 26.0F, 26.0F, 4.0F, flag ? 645688560 : 352321535);
      }
   }

   private void drawSongList(DrawContext context, int index, int index2) {
      int index3 = this.getListBottom();
      int index4 = this.getListTop();

      for (int i = this.getVisibleRows(); i < this.min(); i++) {
         int index5 = this.getSongRowY(i);
         SongInfo song = (SongInfo)this.listValue.get(i);
         boolean flag = this.isCurrentSong(song);
         if (flag || this.isSongRowHovered((double)index, (double)index2, index5)) {
            float value = (float)Math.max(index5, index3);
            float value2 = (float)Math.min(index5 + 46, index4);
            if (value2 - value > 2.0F) {
               RoundedRectRenderer.drawRoundedRect(
                  context, (float)(this.getListRight() + 6), value, (float)(this.panelWidth - 140 - 12), value2 - value, 4.0F, flag ? 645688560 : 352321535
               );
            }
         }

         this.drawTextureRounded(context, this.musicPlayerManager.resolveAlbumArt(song), this.getListRight() + 14, index5 + 5, 36, (float)index3, (float)index4);
      }
   }

   private void drawScrollbar(DrawContext context, int index, int index2) {
      int index3 = this.getListTop();
      float value = (float)this.getScrollbarX();
      float value2 = (float)this.getScrollbarHeight();
      RoundedRectRenderer.drawRoundedRect(context, value, (float)index3, value2, 3.0F, 1.5F, 452984831);
      if (this.songDuration > 0L) {
         float value3 = Math.min(1.0F, (float)this.playbackPosition / (float)this.songDuration);
         RoundedRectRenderer.drawRoundedRect(context, value, (float)index3, value2 * value3, 3.0F, 1.5F, -8622864);
      }

      float value4 = this.getProgressCenterX();
      float value5 = this.getProgressY();
      boolean flag = this.isHovered((double)index, (double)index2, (int)(value4 - 15.0F), (int)(value5 - 15.0F), 30, 30);
      RoundedRectRenderer.drawRoundedRect(context, value4 - 15.0F, value5 - 15.0F, 30.0F, 30.0F, 15.0F, flag ? -7635723 : -8622864);
      int index4 = this.getControlRight();
      RoundedRectRenderer.drawRoundedRect(context, (float)index4, value5 - 1.5F, 60.0F, 3.0F, 1.5F, 872415231);
      if (this.volume > 0.0F) {
         RoundedRectRenderer.drawRoundedRect(context, (float)index4, value5 - 1.5F, 60.0F * this.volume, 3.0F, 1.5F, -855307);
      }

      RoundedRectRenderer.drawRoundedRect(context, (float)index4 + 60.0F * this.volume - 3.0F, value5 - 3.0F, 6.0F, 6.0F, 3.0F, -855307);
      if (this.songInfo != null) {
         this.drawAlbumArt(context, this.musicPlayerManager.getAlbumArt(), this.countValue + 14, this.getListTopInset(), 44);
      }
   }

   private void drawListDivider(DrawContext context, int index, int index2) {
      Render2DUtil.drawRect(
         context, (float)this.getListRight(), (float)(this.getListBottom() - 1), (float)this.getContentRight() - 8.0F, (float)this.getListBottom(), 352321535
      );
      Render2DUtil.drawRect(context, (float)(this.getListRight() - 1), (float)this.panelTopY + 8.0F, (float)this.getListRight(), (float)this.getListTop(), 352321535);
      this.drawTitle(context);
      this.drawSearchHint(context, index, index2);
      this.renderContent(context, index, index2);
      this.drawProgressBar(context, index, index2);
   }

   private void drawTitle(DrawContext context) {
      TextDrawUtil.drawTextWithShadow(context, "lalahack.LaLaHack Music", (float)(this.countValue + 14), (float)(this.panelTopY + 16), -855307, false);
      TextDrawUtil.drawTextWithShadow(context, "\u7f51\u6613\u4e91", (float)(this.countValue + 14), (float)(this.panelTopY + 30), -10855834, false);

      for (int i = 0; i < MusicSource.musicSourceArray.length; i++) {
         MusicSource musicSource2 = MusicSource.musicSourceArray[i];
         this.drawTabLabel(context, this.getRowY(i), musicSource2.label, musicSource2.displayName, this.musicSource == musicSource2);
      }

      boolean flag = this.neteaseLoginManager.isScanSuccess();
      int index = this.getHeaderTop();
      TextDrawUtil.drawTextCentered(
         context,
         flag ? IconGlyphConstants.loggedInGlyph : IconGlyphConstants.loggedOutGlyph,
         (float)(this.countValue + 14 + 8),
         (float)(index + 16),
         11.0F,
         flag ? -8622864 : -6645083
      );
      TextDrawUtil.drawTextWithShadow(
         context,
         flag ? "\u5df2\u767b\u5f55" : "\u626b\u7801\u767b\u5f55",
         (float)(this.countValue + 14 + 22),
         (float)(index + 11),
         flag ? -855307 : -6645083,
         false
      );
   }

   private void drawTabLabel(DrawContext context, int index, String text, String text2, boolean flag) {
      TextDrawUtil.drawTextCentered(context, text, (float)(this.countValue + 14 + 8), (float)index + 13.0F, 11.0F, flag ? -855307 : -6645083);
      TextDrawUtil.drawTextWithShadow(context, text2, (float)(this.countValue + 14 + 22), (float)index + 13.0F - 4.0F, flag ? -855307 : -6645083, false);
   }

   private void drawSearchHint(DrawContext context, int index, int index2) {
      int index3 = this.getListLeft();
      int index4 = this.getSearchY();
      int index5 = this.getSearchWidth();
      TextDrawUtil.drawTextCentered(context, IconGlyphConstants.searchGlyph, (float)(index3 + 14), (float)index4 + 13.0F, 10.0F, this.flagValue ? -855307 : -10855834);
      int index6 = index3 + 26;
      int index7 = index5 - 38;
      if (this.label.isEmpty() && !this.flagValue) {
         TextDrawUtil.drawTextWithShadow(
            context, TextDrawUtil.trimToWidth("\u641c\u7d22\u6b4c\u66f2\u3001\u6b4c\u624b", index7), (float)index6, (float)(index4 + 8), -10855834, false
         );
      } else {
         String text = TextDrawUtil.trimToWidth(this.label, index7);
         TextDrawUtil.drawTextWithShadow(context, text, (float)index6, (float)(index4 + 8), -855307, false);
         if (this.flagValue && (System.currentTimeMillis() - this.timeValue) % 1000L < 500L) {
            int index8 = index6 + TextDrawUtil.getWidth(text) + 1;
            Render2DUtil.drawRect(context, (float)index8, (float)(index4 + 7), (float)(index8 + 1), (float)(index4 + 26 - 7), -8622864);
         }
      }

      String text2 = this.listLoading ? (this.musicSource == MusicSource.EXPLORE ? "\u641c\u7d22\u4e2d\u2026" : "\u52a0\u8f7d\u4e2d\u2026") : this.statusMessage;
      if (!text2.isEmpty()) {
         int index9 = index3 + index5 + 10;
         int index10 = this.getHeaderRight() - 8 - index9;
         if (index10 > 20) {
            TextDrawUtil.drawTextWithShadow(context, TextDrawUtil.trimToWidth(text2, index10), (float)index9, (float)(index4 + 8), this.listLoading ? -6645083 : -10855834, false);
         }
      }

      this.drawIconButton(context, index, index2, this.getHeaderRight(), IconGlyphConstants.settingsGlyph, this.musicConfig.flagValue);
      this.drawIconButton(context, index, index2, this.getSearchRight(), IconGlyphConstants.sharedSourceGlyph, this.musicConfig.searchOpen);
   }

   private void drawIconButton(DrawContext context, int index, int index2, int index3, String text, boolean flag) {
      int index4 = this.getControlY();
      boolean flag2 = this.isHovered((double)index, (double)index2, index3, index4, 26, 26);
      TextDrawUtil.drawTextCentered(context, text, (float)index3 + 13.0F, (float)index4 + 13.0F, 11.0F, flag ? -8622864 : (flag2 ? -855307 : -6645083));
   }

   private void renderContent(DrawContext context, int index, int index2) {
      int index3 = this.getListBottom();
      int index4 = this.getListTop();
      int index5 = this.getListRight();
      if (this.listValue.isEmpty()) {
         String text = this.listLoading
            ? ""
            : (
               this.musicSource.flagValue && !this.neteaseLoginManager.isScanSuccess()
                  ? "\u9700\u8981\u767b\u5f55\uff0c\u70b9\u51fb\u5de6\u4e0b\u89d2\u626b\u7801"
                  : this.musicSource.emptyMessage
            );
         TextDrawUtil.drawCenteredString(context, text, (float)index5 + (float)(this.panelWidth - 140) / 2.0F, (float)(index3 + index4) / 2.0F - 4.0F, -10855834, false);
      } else {
         context.enableScissor(index5, index3, this.getContentRight(), index4);

         for (int i = this.getVisibleRows(); i < this.min(); i++) {
            this.drawSongRow(context, index, index2, (SongInfo)this.listValue.get(i), i, this.getSongRowY(i));
         }

         context.disableScissor();
      }
   }

   private void drawSongRow(DrawContext context, int index, int index2, SongInfo song, int index3, int index4) {
      int index5 = this.getListRight();
      boolean flag = this.isSongRowHovered((double)index, (double)index2, index4);
      boolean flag2 = this.isCurrentSong(song);
      int index6 = index5 + 14;
      int index7 = index4 + 5;
      this.drawAlbumPlaceholder(context, this.musicPlayerManager.resolveAlbumArt(song), index6, index7, 36);
      int index8 = index6 + 36 + 10;
      int index9 = this.isLoginSuccess() ? this.getSectionBottom() - 10 - 6 : this.getContentRight() - 14 - 40;
      int index10 = Math.max(0, index9 - index8 - 48);
      TextDrawUtil.drawTextWithShadow(context, TextDrawUtil.trimToWidth(song.getLabel2(), index10), (float)index8, (float)(index4 + 11), flag2 ? -8622864 : -855307, false);
      TextDrawUtil.drawTextWithShadow(context, TextDrawUtil.trimToWidth(song.getLabel3(), index10), (float)index8, (float)(index4 + 25), -6645083, false);
      if (flag && this.isLoginSuccess()) {
         boolean flag3 = this.musicPlayerManager.isLiked(song.getTimeValue());
         TextDrawUtil.drawTextCentered(
            context,
            IconGlyphConstants.favouriteGlyph,
            (float)this.getSectionBottom(),
            (float)index4 + 23.0F,
            11.0F,
            flag3 ? -1294015 : (this.isLoginButtonHovered((double)index, (double)index2, index4) ? -855307 : -10855834)
         );
      }

      float value = (float)this.getSearchFieldRight();
      if (flag2) {
         TextDrawUtil.drawTextCentered(
            context, this.playing ? IconGlyphConstants.playGlyph : IconGlyphConstants.sharedSourceGlyph, value, (float)index4 + 23.0F, 10.0F, -8622864
         );
      } else if (flag) {
         TextDrawUtil.drawTextCentered(context, IconGlyphConstants.label, value, (float)index4 + 23.0F, 11.0F, -855307);
      } else {
         String text = String.valueOf(index3 + 1);
         TextDrawUtil.drawTextWithShadow(context, text, value - (float)TextDrawUtil.getWidth(text) / 2.0F, (float)index4 + 23.0F - 4.0F, -10855834, false);
      }
   }

   private void drawProgressBar(DrawContext context, int index, int index2) {
      float value = this.getProgressCenterX();
      float value2 = this.getProgressY();
      boolean flag = this.musicPlayerManager.getRepeatMode() == RepeatMode.LOOP_ONE;
      this.drawRoundButton(context, index, index2, flag ? IconGlyphConstants.repeatOneGlyph : IconGlyphConstants.repeatGlyph, value - 76.0F, value2, 10.0F, flag);
      this.drawRoundButton(context, index, index2, IconGlyphConstants.previousTrackGlyph, value - 40.0F, value2, 12.0F, false);
      TextDrawUtil.drawTextCentered(
         context, !this.playing && this.songInfo != null ? IconGlyphConstants.playGlyph : IconGlyphConstants.label, value, value2, 13.0F, -15724518
      );
      this.drawRoundButton(context, index, index2, IconGlyphConstants.nextTrackGlyph, value + 40.0F, value2, 12.0F, false);
      if (this.songInfo != null) {
         int index3 = this.getListTopInset();
         this.drawAlbumPlaceholder(context, this.musicPlayerManager.getAlbumArt(), this.countValue + 14, index3, 44);
         int index4 = this.countValue + 14 + 44 + 10;
         int index5 = Math.max(0, (int)(value - 90.0F) - index4);
         TextDrawUtil.drawTextWithShadow(context, TextDrawUtil.trimToWidth(this.songInfo.getLabel2(), index5), (float)index4, (float)(index3 + 10), -855307, false);
         TextDrawUtil.drawTextWithShadow(context, TextDrawUtil.trimToWidth(this.songInfo.getLabel3(), index5), (float)index4, (float)(index3 + 24), -6645083, false);
      } else {
         TextDrawUtil.drawTextWithShadow(context, "\u672a\u5728\u64ad\u653e", (float)(this.countValue + 14), value2 - 4.0F, -10855834, false);
      }

      if (this.panelWidth >= 460) {
         String text = formatDuration(this.playbackPosition) + " / " + formatDuration(this.songDuration);
         TextDrawUtil.drawTextWithShadow(context, text, (float)(this.getControlRight() - 24 - TextDrawUtil.getWidth(text)), value2 - 4.0F, -10855834, false);
      }

      TextDrawUtil.drawTextCentered(
         context, this.volume <= 0.001F ? IconGlyphConstants.volumeMuteGlyph : IconGlyphConstants.volumeOnGlyph, (float)(this.getControlRight() - 13), value2, 10.0F, -6645083
      );
   }

   private void drawRoundButton(DrawContext context, int index, int index2, String text, float value, float value2, float value3, boolean flag) {
      boolean flag2 = this.isHovered((double)index, (double)index2, (int)(value - 13.0F), (int)(value2 - 13.0F), 26, 26);
      TextDrawUtil.drawTextCentered(context, text, value, value2, value3, flag ? -8622864 : (flag2 ? -855307 : -6645083));
   }

   private void drawLoginPanel(DrawContext context, int index, int index2) {
      int index3 = this.getCenteredLeft();
      int index4 = this.getCenteredTop();
      Render2DUtil.drawRect(
         context, (float)this.countValue, (float)this.panelTopY, (float)this.getContentRight(), (float)(this.panelTopY + this.panelHeight), -1728053248
      );
      RoundedBlurRenderer.drawRoundedBlurRect(context, 8, (float)index3, (float)index4, 236.0F, 264.0F, 8.0F, -937813470);
      RoundedRectRenderer.drawRoundedRect(context, (float)(this.getLoginPanelX() - 6), (float)(this.getLoginPanelY() - 6), 156.0F, 156.0F, 4.0F, -1);
      RoundedRectRenderer.drawRoundedRect(
         context, (float)index3 + 70.0F, (float)(index4 + 264 - 38), 96.0F, 26.0F, 4.0F, this.isHovered((double)index, (double)index2) ? 352321535 : 637534208
      );
   }

   private void drawLoginPrompt(DrawContext context, int index, int index2) {
      int index3 = this.getCenteredLeft();
      int index4 = this.getCenteredTop();
      TextDrawUtil.drawTextWithShadow(context, "\u7f51\u6613\u4e91\u626b\u7801\u767b\u5f55", (float)(index3 + 14), (float)(index4 + 14), -855307, false);
      boolean flag = this.isHovered((double)index, (double)index2, index3 + 236 - 36, index4 + 10, 26, 26);
      TextDrawUtil.drawTextCentered(context, IconGlyphConstants.closeGlyph, (float)(index3 + 236 - 23), (float)(index4 + 23), 11.0F, flag ? -855307 : -6645083);
      if (this.identifier != null) {
         context.drawTexture(RenderPipelines.GUI_TEXTURED, this.identifier, this.getLoginPanelX(), this.getLoginPanelY(), 0.0F, 0.0F, 144, 144, 144, 144, 144, 144);
      } else {
         TextDrawUtil.drawCenteredString(
            context, "\u4e8c\u7ef4\u7801\u751f\u6210\u4e2d\u2026", (float)index3 + 118.0F, (float)this.getLoginPanelY() + 72.0F - 4.0F, -12961212, false
         );
      }

      TextDrawUtil.drawCenteredString(
         context,
         this.loginQrStatusText.isEmpty() ? "\u8bf7\u7528\u7f51\u6613\u4e91\u97f3\u4e50 App \u626b\u7801" : this.loginQrStatusText,
         (float)index3 + 118.0F,
         (float)(this.getLoginPanelY() + 144 + 16),
         -6645083,
         false
      );
      int index5 = this.isHovered((double)index, (double)index2) ? -855307 : -6645083;
      float value = (float)(16 + TextDrawUtil.getWidth("\u5237\u65b0\u4e8c\u7ef4\u7801"));
      float value2 = (float)index3 + 118.0F - value / 2.0F;
      TextDrawUtil.drawTextCentered(context, IconGlyphConstants.refreshGlyph, value2 + 5.0F, (float)(index4 + 264 - 25), 10.0F, index5);
      TextDrawUtil.drawTextWithShadow(context, "\u5237\u65b0\u4e8c\u7ef4\u7801", value2 + 16.0F, (float)(index4 + 264 - 29), index5, false);
   }

   private void drawAlbumArt(DrawContext context, Identifier id, int index, int index2, int index3) {
      this.drawTextureRounded(context, id, index, index2, index3, (float)index2, (float)(index2 + index3));
   }

   private void drawTextureRounded(DrawContext context, Identifier id, int index, int index2, int index3, float value, float value2) {
      if (id != null) {
         RoundedRectRenderer.drawRoundedRectClipped(context, id, (float)index, (float)index2, (float)index3, 4.0F, value, value2);
      } else {
         float value3 = Math.max((float)index2, value);
         float value4 = Math.min((float)(index2 + index3), value2);
         if (!(value4 - value3 <= 1.0F)) {
            RoundedRectRenderer.drawRoundedRect(context, (float)index, value3, (float)index3, value4 - value3, 4.0F, -14803418);
         }
      }
   }

   private void drawAlbumPlaceholder(DrawContext context, Identifier id, int index, int index2, int index3) {
      if (id == null) {
         TextDrawUtil.drawTextCentered(
            context, IconGlyphConstants.sharedSourceGlyph, (float)index + (float)index3 / 2.0F, (float)index2 + (float)index3 / 2.0F, (float)index3 * 0.34F, -10855834
         );
      }
   }

   public boolean mouseClicked(Click click, boolean flag) {
      this.layout();
      double value = click.x();
      double value2 = click.y();
      if (this.loginPanelVisible) {
         return this.isLoginPanelHovered(value, value2);
      } else if (!this.isHovered(value, value2, this.countValue, this.panelTopY, this.panelWidth, this.panelHeight)) {
         this.close();
         return true;
      } else if (value2 >= (double)this.getListTop()) {
         return this.isScrollbarHovered(value, value2);
      } else if (value < (double)this.getListRight()) {
         for (int i = 0; i < MusicSource.musicSourceArray.length; i++) {
            if (this.isHovered(value, value2, this.countValue, this.getRowY(i), 140, 26)) {
               this.switchSource(MusicSource.musicSourceArray[i]);
               return true;
            }
         }

         if (this.isHovered(value, value2, this.countValue, this.getHeaderTop(), 140, 32)) {
            if (this.neteaseLoginManager.isScanSuccess()) {
               this.reloadAll();
            } else {
               this.startLogin();
            }

            return true;
         } else {
            return true;
         }
      } else if (this.isHovered(value, value2, this.getListLeft(), this.getSearchY(), this.getSearchWidth(), 26)) {
         this.flagValue = true;
         this.timeValue = System.currentTimeMillis();
         return true;
      } else {
         this.flagValue = false;
         if (this.isHovered(value, value2, this.getHeaderRight(), this.getControlY(), 26, 26)) {
            this.musicConfig.flagValue = !this.musicConfig.flagValue;
            this.musicConfig.save();
            return true;
         } else if (this.isHovered(value, value2, this.getSearchRight(), this.getControlY(), 26, 26)) {
            this.musicConfig.searchOpen = !this.musicConfig.searchOpen;
            this.musicConfig.save();
            return true;
         } else {
            if (value2 >= (double)this.getListBottom() && value2 < (double)this.getListTop()) {
               int index = (int)((value2 - (double)this.getListBottom() + (double)this.amount) / 46.0);
               if (index >= 0 && index < this.listValue.size()) {
                  if (this.isLoginButtonHovered(value, value2, this.getSongRowY(index))) {
                     this.playSongAt(index);
                     return true;
                  }

                  this.musicPlayerManager.setPlaylistAndPlay(new ArrayList(this.listValue), index);
                  this.stationModeActive = this.musicSource == MusicSource.FM;
                  return true;
               }
            }

            return true;
         }
      }
   }

   private boolean isScrollbarHovered(double value, double value2) {
      int index = this.getListTop();
      if (this.isHovered(value, value2, this.getScrollbarX() - 4, index - 4, this.getScrollbarHeight() + 8, 12)) {
         this.draggingProgress = true;
         this.seekToProgress(value);
         return true;
      } else {
         float value3 = this.getProgressCenterX();
         float value4 = this.getProgressY();
         if (this.isHovered(value, value2, (int)(value3 - 15.0F), (int)(value4 - 15.0F), 30, 30)) {
            if (this.musicPlayerManager.isFlagValue()) {
               this.musicPlayerManager.resume();
            } else {
               this.musicPlayerManager.pause();
            }

            return true;
         } else if (this.isHovered(value, value2, (int)(value3 - 53.0F), (int)(value4 - 13.0F), 26, 26)) {
            this.musicPlayerManager.hasPrevious();
            return true;
         } else if (this.isHovered(value, value2, (int)(value3 + 27.0F), (int)(value4 - 13.0F), 26, 26)) {
            this.musicPlayerManager.hasNext();
            return true;
         } else if (this.isHovered(value, value2, (int)(value3 - 89.0F), (int)(value4 - 13.0F), 26, 26)) {
            this.musicPlayerManager.setRepeatMode(this.musicPlayerManager.getRepeatMode() == RepeatMode.LOOP_ONE ? RepeatMode.QUEUE : RepeatMode.LOOP_ONE);
            return true;
         } else if (this.isHovered(value, value2, this.getControlRight() - 4, (int)value4 - 8, 68, 16)) {
            this.draggingVolume = true;
            this.seekByCursor(value);
            return true;
         } else {
            return true;
         }
      }
   }

   private boolean isLoginPanelHovered(double value, double value2) {
      int index = this.getCenteredLeft();
      int index2 = this.getCenteredTop();
      if (this.isHovered(value, value2, index + 236 - 36, index2 + 10, 26, 26) || !this.isHovered(value, value2, index, index2, 236, 264)) {
         this.cancelLogin();
         return true;
      } else if (this.isHovered(value, value2)) {
         this.startLogin();
         return true;
      } else {
         return true;
      }
   }

   public boolean mouseDragged(Click click, double value, double value2) {
      this.layout();
      if (this.draggingProgress) {
         this.seekToProgress(click.x());
         return true;
      } else if (this.draggingVolume) {
         this.seekByCursor(click.x());
         return true;
      } else {
         return super.mouseDragged(click, value, value2);
      }
   }

   public boolean mouseReleased(Click click) {
      this.draggingProgress = false;
      this.draggingVolume = false;
      return super.mouseReleased(click);
   }

   public boolean mouseScrolled(double value, double value2, double value3, double value4) {
      this.layout();
      int index = this.getListTop() - this.getListBottom();
      float size = (float)Math.max(0, this.listValue.size() * 46 - index);
      this.amount = Math.max(0.0F, Math.min(size, this.amount - (float)value4 * 46.0F));
      return true;
   }

   public boolean charTyped(CharInput charInput) {
      if (this.flagValue && charInput.isValidChar()) {
         this.label = this.label + charInput.asString();
         this.timeValue = System.currentTimeMillis();
         return true;
      } else {
         return false;
      }
   }

   public boolean keyPressed(KeyInput keyInput) {
      int index = keyInput.key();
      if (this.loginPanelVisible && index == 256) {
         this.cancelLogin();
         return true;
      } else {
         if (this.flagValue) {
            if (index == 259 && !this.label.isEmpty()) {
               this.label = this.label.substring(0, this.label.offsetByCodePoints(this.label.length(), -1));
               this.timeValue = System.currentTimeMillis();
               return true;
            }

            if (index == 257 || index == 335) {
               this.submitSearch();
               return true;
            }

            if (index == 256) {
               this.flagValue = false;
               return true;
            }
         }

         return super.keyPressed(keyInput);
      }
   }

   public void close() {
      this.musicConfig.searchQuery = this.label;
      this.musicConfig.save();
      this.cancelLogin();
      super.close();
   }

   private void seekToProgress(double value) {
      SongInfo song = this.musicPlayerManager.getSongInfo();
      if (song != null && song.getTimeValue2() > 0L) {
         float value2 = (float)Math.max(0.0, Math.min(1.0, (value - (double)this.getScrollbarX()) / (double)this.getScrollbarHeight()));
         this.musicPlayerManager.seekTo((long)((float)song.getTimeValue2() * value2));
      }
   }

   private void seekByCursor(double value) {
      float value2 = (float)Math.max(0.0, Math.min(1.0, (value - (double)this.getControlRight()) / 60.0));
      this.musicPlayerManager.setVolume(value2);
      this.musicConfig.amount = value2;
   }

   private void playSongAt(int index) {
      SongInfo song = (SongInfo)this.listValue.get(index);
      boolean flag = !this.musicPlayerManager.isLiked(song.getTimeValue());
      boolean flag2 = !flag && this.musicSource == MusicSource.LIKED;
      if (flag2) {
         this.listValue.remove(index);
      }

      this.musicPlayerManager.toggleLikeAsync(song.getTimeValue(), flag, success -> this.toggleFavouriteDelayed(flag2, index, song, (Boolean) success));
   }

   private void submitSearch() {
      if (!this.label.isBlank() && !this.listLoading) {
         this.musicSource = MusicSource.EXPLORE;
         this.listLoading = true;
         this.statusMessage = "";
         this.musicConfig.addSearchHistory(this.label);
         String text = this.label;
         CompletableFuture.runAsync(() -> this.searchSongs(text));
      }
   }

   private void switchSource(MusicSource source) {
      boolean changed = this.musicSource != source;
      this.musicSource = source;
      if (changed) {
         this.amount = 0.0F;
         if (source != MusicSource.EXPLORE) {
            this.listValue.clear();
         }
      }
      if (!changed && !this.listValue.isEmpty()) {
         return;
      }
      if (source == MusicSource.DAILY) {
         this.loadSongList(MusicSource.DAILY, this::fetchDailyRecommendTab);
      } else if (source == MusicSource.FM) {
         this.refreshList();
      } else if (source == MusicSource.PODCAST) {
         this.loadSongList(MusicSource.PODCAST, this::fetchNewSongsTab);
      } else if (source == MusicSource.LIKED) {
         this.loadSongList(MusicSource.LIKED, this::fetchLikedTabSongs);
      }
   }

   private void loadSongList(MusicSource musicSource2, SongListSupplier songListSupplier) {
      if (!this.listLoading) {
         if (musicSource2.flagValue && !this.neteaseLoginManager.isScanSuccess()) {
            this.statusMessage = "\u9700\u8981\u767b\u5f55";
         } else {
            this.listLoading = true;
            this.statusMessage = "";
            CompletableFuture.runAsync(() -> this.loadTabSongs(songListSupplier, musicSource2));
         }
      }
   }

   private void refreshList() {
      if (this.stationSongs.isEmpty()) {
         this.loadDefaultList();
      } else {
         this.listValue.addAll(this.stationSongs);
         this.statusMessage = this.stationSongs.size() + " \u9996";
      }
   }

   private void loadDefaultList() {
      if (!this.listLoading) {
         if (!this.neteaseLoginManager.isScanSuccess()) {
            this.statusMessage = "\u9700\u8981\u767b\u5f55";
         } else {
            this.listLoading = true;
            this.statusMessage = "";
            CompletableFuture.runAsync(this::startStation);
         }
      }
   }

   private void onPlaybackFinished() {
      if (this.stationModeActive && !this.stationTopUpPending && !this.stationSongs.isEmpty()) {
         if (this.musicPlayerManager.getCurrentIndex() <= 1) {
            if (System.currentTimeMillis() >= this.stationRetryAt) {
               this.stationTopUpPending = true;
               CompletableFuture.runAsync(this::refreshStationSongs);
            }
         }
      }
   }

   private void startLogin() {
      this.loginPanelVisible = true;
      this.loginQrStatusText = "";
      this.releaseTexture();
      this.neteaseLoginManager.logout();
      ((CompletableFuture<String>) (CompletableFuture<?>) this.neteaseLoginManager.supplyAsync()).thenAccept(this::openLoginDelayed).exceptionally(this::onLoginFailed);
   }

   private void submitLoginCode(String text) {
      BufferedImage bufferedImage = this.neteaseLoginManager.generateQrImage(text);
      if (bufferedImage == null) {
         this.loginQrStatusText = "\u4e8c\u7ef4\u7801\u751f\u6210\u5931\u8d25";
      } else {
         int index = bufferedImage.getWidth();
         int index2 = bufferedImage.getHeight();
         NativeImage nativeImage = new NativeImage(index, index2, false);

         for (int i = 0; i < index2; i++) {
            for (int j = 0; j < index; j++) {
               int index3 = bufferedImage.getRGB(j, i);
               int index4 = index3 >> 16 & 0xFF;
               int index5 = index3 >> 8 & 0xFF;
               int index6 = index3 & 0xFF;
               nativeImage.setColorArgb(j, i, 0xFF000000 | index6 << 16 | index5 << 8 | index4);
            }
         }

         Identifier id = Identifier.of("lalahack", "music/login_qr");
         NativeImageBackedTexture nativeImageBackedTexture = new NativeImageBackedTexture(id::toString, nativeImage);
         this.client.getTextureManager().registerTexture(id, nativeImageBackedTexture);
         this.identifier = id;
      }
   }

   public void cancelLogin() {
      this.loginPanelVisible = false;
      this.neteaseLoginManager.stopPolling();
      this.releaseTexture();
   }

   private void releaseTexture() {
      if (this.identifier != null) {
         this.client.getTextureManager().destroyTexture(this.identifier);
         this.identifier = null;
      }
   }

   private void reloadAll() {
      this.neteaseLoginManager.logout();
      this.musicPlayerManager.getMusicApiClient().clearSession();
      this.stationSongs.clear();
      this.stationModeActive = false;
      if (this.musicSource.flagValue) {
         this.listValue.clear();
         this.statusMessage = "";
      }
   }

   private boolean isHovered(double value, double value2, int index, int index2, int index3, int index4) {
      return value >= (double)index && value < (double)(index + index3) && value2 >= (double)index2 && value2 < (double)(index2 + index4);
   }

   private boolean isSongRowHovered(double value, double value2, int index) {
      return this.isHovered(value, value2, this.getListRight(), index, this.panelWidth - 140, 46)
         && value2 >= (double)this.getListBottom()
         && value2 < (double)this.getListTop();
   }

   private boolean isCurrentSong(SongInfo song) {
      return this.songInfo != null && this.songInfo.getTimeValue() == song.getTimeValue();
   }

   private boolean isLoginSuccess() {
      return this.neteaseLoginManager.isScanSuccess();
   }

   private boolean isLoginButtonHovered(double value, double value2, int index) {
      return this.isLoginSuccess() && this.isHovered(value, value2, this.getSectionBottom() - 10, index + 13, 20, 20);
   }

   private boolean isHovered(double value, double value2) {
      return this.isHovered(value, value2, this.getCenteredLeft() + 70, this.getCenteredTop() + 264 - 38, 96, 26);
   }

   private static String formatDuration(long time) {
      if (time <= 0L) {
         return "0:00";
      } else {
         long time2 = time / 1000L;
         return time2 / 60L + ":" + String.format("%02d", time2 % 60L);
      }
   }

   private Void onLoginFailed(Throwable cause) {
      this.client.execute(this::clearLoginQrStatus);
      return null;
   }

   private void clearLoginQrStatus() {
      this.loginQrStatusText = "\u83b7\u53d6\u4e8c\u7ef4\u7801\u5931\u8d25";
   }

   private void openLoginDelayed(String text) {
      this.client.execute(() -> this.startLoginWithCode(text));
   }

   private void startLoginWithCode(String text) {
      this.loginCodeInput = text;
      this.submitLoginCode(text);
      this.neteaseLoginManager.startLoginPolling(text, new MusicLoginCallback(this));
   }

   private void refreshStationSongs() {
      List list;
      try {
         list = this.musicPlayerManager.getMusicApiClient().fetchRadioSongs();
      } catch (Throwable cause) {
         this.client.execute(this::onStationTopUpFailed);
         return;
      }

      this.client.execute(() -> this.applyStationSongs(list));
   }

   private void applyStationSongs(List list) {
      this.stationTopUpPending = false;
      if (list.isEmpty()) {
         this.stationRetryAt = System.currentTimeMillis() + 10000L;
      } else {
         this.stationSongs.addAll(list);
         this.musicPlayerManager.appendPlaylist(list);
         if (this.musicSource == MusicSource.FM) {
            this.listValue.addAll(list);
         }
      }
   }

   private void onStationTopUpFailed() {
      this.stationRetryAt = System.currentTimeMillis() + 10000L;
      this.stationTopUpPending = false;
   }

   private void startStation() {
      try {
         List list = this.musicPlayerManager.getMusicApiClient().fetchRadioSongs();
         this.client.execute(() -> this.applyStationPlaylist(list));
      } catch (Throwable cause) {
         this.client.execute(this::onStationStartFailed);
      }
   }

   private void onStationStartFailed() {
      this.listLoading = false;
      if (this.musicSource == MusicSource.FM) {
         this.statusMessage = "\u7535\u53f0\u52a0\u8f7d\u5931\u8d25";
      }
   }

   private void applyStationPlaylist(List list) {
      this.listLoading = false;
      if (this.musicSource == MusicSource.FM) {
         this.stationSongs.clear();
         this.stationSongs.addAll(list);
         this.listValue.clear();
         this.listValue.addAll(list);
         this.amount = 0.0F;
         this.stationRetryAt = 0L;
         if (!list.isEmpty()) {
            this.musicPlayerManager.setPlaylistAndPlay(new ArrayList(this.stationSongs), 0);
            this.stationModeActive = true;
            this.statusMessage = "\u7535\u53f0\u64ad\u653e\u4e2d";
         }
      }
   }

   private void loadTabSongs(SongListSupplier songListSupplier, MusicSource musicSource2) {
      try {
         List list = songListSupplier.getSongs();
         this.client.execute(() -> this.applyTabSongs(musicSource2, list));
      } catch (Throwable cause) {
         this.client.execute(() -> this.onTabLoadFailed(musicSource2));
      }
   }

   private void onTabLoadFailed(MusicSource musicSource2) {
      this.listLoading = false;
      if (this.musicSource == musicSource2) {
         this.statusMessage = "\u52a0\u8f7d\u5931\u8d25";
      }
   }

   private void applyTabSongs(MusicSource musicSource2, List list) {
      this.listLoading = false;
      if (this.musicSource == musicSource2) {
         this.listValue.clear();
         this.listValue.addAll(list);
         this.amount = 0.0F;
         this.statusMessage = list.isEmpty() ? "" : list.size() + " \u9996";
      }
   }

   private List fetchLikedTabSongs() throws Exception {
      return this.musicPlayerManager.getMusicApiClient().fetchPlaylistTracks(0L, 200);
   }

   private List fetchNewSongsTab() throws Exception {
      return this.musicPlayerManager.getMusicApiClient().fetchNewSongs(60);
   }

   private List fetchDailyRecommendTab() throws Exception {
      return this.musicPlayerManager.getMusicApiClient().fetchDailyRecommend();
   }

   private void searchSongs(String text) {
      try {
         List list = this.musicPlayerManager.getMusicApiClient().searchSongsV1(text, 50, 0);
         this.client.execute(() -> this.applySearchResults(list));
      } catch (Throwable cause) {
         this.client.execute(this::onSearchFailed);
      }
   }

   private void onSearchFailed() {
      this.listLoading = false;
      this.statusMessage = "\u641c\u7d22\u5931\u8d25";
   }

   private void applySearchResults(List list) {
      this.listLoading = false;
      if (this.musicSource == MusicSource.EXPLORE) {
         this.listValue.clear();
         this.listValue.addAll(list);
         this.amount = 0.0F;
         this.statusMessage = list.isEmpty() ? "\u6ca1\u6709\u7ed3\u679c" : list.size() + " \u9996";
      }
   }

   private void toggleFavouriteDelayed(boolean flag, int index, SongInfo song, Boolean value) {
      this.client.execute(() -> this.applyFavouriteToggle(value, flag, index, song));
   }

   private void applyFavouriteToggle(Boolean value, boolean flag, int index, SongInfo song) {
      if (!value) {
         this.statusMessage = "\u6536\u85cf\u5931\u8d25";
         if (flag && this.musicSource == MusicSource.LIKED && index <= this.listValue.size()) {
            this.listValue.add(index, song);
         }
      }
   }

   public static MinecraftClient getVar0Client(MusicScreen musicScreen) {
      return musicScreen.client;
   }

   static MinecraftClient getClientAccessor(MusicScreen musicScreen) {
      return musicScreen.client;
   }
}
