package lalahack.mod.gui.hud;

import net.minecraft.util.Identifier;
import net.minecraft.client.gui.DrawContext;
import org.joml.Vector2f;
import lalahack.api.events.render.Render2DEvent;
import lalahack.core.media.MusicPlayerManager;
import lalahack.mod.gui.render.RoundedBlurRenderer;
import lalahack.mod.gui.render.RoundedRectRenderer;
import lalahack.mod.gui.text.IconGlyphConstants;
import lalahack.mod.modules.client.MusicPlayerModule;
import lalahack.util.domain.common.media.SongInfo;
import lalahack.util.gui.TextDrawUtil;
import lalahack.util.types.settings.Setting;

public final class MusicPlayerHud extends DraggableHudElement {
   public final Setting<Float> hudSizeSetting = this.addNumber("HudSize", 9.0F, 6.0F, 18.0F, 0.5F);
   public final Setting<Float> radiusSetting = this.addNumber("Radius", 6.0F, 0.0F, 20.0F, 0.5F);
   public final Setting<Float> paddingSetting = this.addNumber("Padding", 6.0F, 2.0F, 16.0F, 0.5F);
   public final Setting<Boolean> progressSetting = this.addBoolean("Progress", true);
   public final Setting<Boolean> coverSetting = this.addBoolean("Cover", true);
   public final Setting<Float> lyricSizeSetting = this.addNumber("LyricSize", 9.0F, 6.0F, 24.0F, 0.5F);
   public final Setting<Boolean> lyricShadowSetting = this.addBoolean("LyricShadow", true);
   public final Setting<Boolean> lyricNextLineSetting = this.addBoolean("LyricNextLine", true);
   public final Setting<Float> lyricYSetting = this.addNumber("LyricY", -60.0F, -300.0F, 300.0F, 1.0F);

   public MusicPlayerHud() {
      super("Music", "Displays the currently playing track.", 140.0F, 40.0F);
      super.positionSetting.setValueSilently(new Vector2f(0.0F, 0.11629633F));
   }

   @Override
   protected void render(Render2DEvent event) {
      MusicPlayerManager musicPlayerManager = MusicPlayerModule.getConstantValue();
      SongInfo song = musicPlayerManager.getSongInfo();
      float value = (Float)this.hudSizeSetting.getValue();
      float value2 = (Float)this.paddingSetting.getValue();
      float value3 = (float)TextDrawUtil.getHeightAtScale(value);
      float value4 = Math.max(1.0F, value2 * 0.4F);
      float value5 = value3 * 2.0F + value4;
      float value6 = this.coverSetting.getValue() ? value5 : 0.0F;
      float value7 = this.progressSetting.getValue() ? Math.max(2.0F, value2 * 0.5F) : 0.0F;
      String text = song == null ? "Nothing playing" : song.getLabel2();
      String text2 = song == null ? "" : song.getLabel3();
      float value8 = Math.min(value * 15.0F, Math.max(value * 4.0F, (float)Math.max(TextDrawUtil.getWidthAtScale(text, value), TextDrawUtil.getWidthAtScale(text2, value))));
      float value9 = value2 * 2.0F + value8 + (value6 > 0.0F ? value6 + value4 : 0.0F);
      float value10 = value2 * 2.0F + value5 + (value7 > 0.0F ? value4 + value7 : 0.0F);
      this.setBoundsAndSavePosition(this.getResolvedX(), this.getResolvedY(), value9, value10);
      super.render(event);
      if (!isNotInGame() && MusicPlayerModule.getConstantValue2().searchOpen) {
         DrawContext context = event.getContext();
         float value11 = this.getResolvedX();
         float value12 = this.getResolvedY();
         float value13 = value11 + value2;
         float value14 = value12 + value2;
         Identifier id = song != null && !(value6 <= 0.0F) ? musicPlayerManager.resolveAlbumArt(song) : null;
         RoundedBlurRenderer.drawRoundedBlurRect(context, 6, value11, value12, value9, value10, (Float)this.radiusSetting.getValue(), -1777069028);
         if (value7 > 0.0F) {
            float value15 = value11 + value2;
            float value16 = value12 + value10 - value2 - value7;
            float value17 = value9 - value2 * 2.0F;
            RoundedRectRenderer.drawRoundedRect(context, value15, value16, value17, value7, value7 * 0.5F, 872415231);
            long time = song == null ? 0L : song.getTimeValue2();
            if (time > 0L) {
               float value18 = Math.min(1.0F, (float)musicPlayerManager.getPlaybackPosition() / (float)time);
               RoundedRectRenderer.drawRoundedRect(context, value15, value16, value17 * value18, value7, value7 * 0.5F, -8622864);
            }
         }

         if (value6 > 0.0F) {
            float value19 = (Float)this.radiusSetting.getValue() * 0.5F;
            if (id == null) {
               RoundedRectRenderer.drawRoundedRect(context, value13, value14, value6, value6, value19, -14803418);
            } else {
               RoundedRectRenderer.drawRoundedRect(context, id, value13, value14, value6, value19);
            }
         }

         float value20 = value6 > 0.0F ? value13 + value6 + value4 : value11 + value2;
         int index = (int)value8;
         if (song == null) {
            TextDrawUtil.drawStringAtScale(context, truncateText(text, index, value), value20, value12 + value2 + (value5 - value3) / 2.0F, value, -9539974, false);
         } else {
            TextDrawUtil.drawStringAtScale(context, truncateText(text, index, value), value20, value12 + value2, value, -855307, false);
            TextDrawUtil.drawStringAtScale(context, truncateText(text2, index, value), value20, value12 + value2 + value3 + value4, value, -6645083, false);
         }

         if (value6 > 0.0F && id == null) {
            TextDrawUtil.drawTextCentered(context, IconGlyphConstants.sharedSourceGlyph, value13 + value6 / 2.0F, value14 + value6 / 2.0F, value * 1.2F, -10855834);
         }
      }
   }

   private static String truncateText(String text, int index, float value) {
      if (text != null && !text.isEmpty()) {
         if (TextDrawUtil.getWidthAtScale(text, value) <= index) {
            return text;
         } else {
            int index2 = index - TextDrawUtil.getWidthAtScale("...", value);
            if (index2 <= 0) {
               return "";
            } else {
               int count = 0;
               int count2 = 0;

               while (count < text.length()) {
                  int index3 = text.codePointAt(count);
                  int index4 = Character.charCount(index3);
                  int index5 = TextDrawUtil.getWidthAtScale(text.substring(count, count + index4), value);
                  if (count2 + index5 > index2) {
                     break;
                  }

                  count2 += index5;
                  count += index4;
               }

               return text.substring(0, count) + "...";
            }
         }
      } else {
         return "";
      }
   }
}
