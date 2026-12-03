package lalahack.mod.gui.hud;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.minecraft.entity.player.PlayerEntity;
import org.joml.Vector2f;
import lalahack.api.events.render.Render2DEvent;
import lalahack.mod.gui.text.ColoredText;
import lalahack.util.gui.FontRendererUtil;
import lalahack.util.types.settings.Setting;

public final class NearbyPlayersHud extends DraggableHudElement {
   public final Setting<Double> rangeSetting = this.addNumber("Range", 64.0, 1.0, 256.0, 1.0);
   public final Setting<Integer> maxPlayersSetting = this.addNumber("MaxPlayers", 8, 1, 32);
   public final Setting<Boolean> healthSetting = this.addBoolean("Health", true);
   public final Setting<Boolean> distanceSetting = this.addBoolean("Distance", true);
   public final Setting<Boolean> shadowSetting = this.addBoolean("Shadow", true);
   public final Setting<Color> playerColorSetting = this.addColor("PlayerColor", Color.WHITE);
   public final Setting<Color> friendColorSetting = this.addColor("FriendColor", 85, 255, 85, 255);

   public NearbyPlayersHud() {
      super("TextRadar", "Displays nearby players, health, and distance.", 96.0F, 12.0F);
      super.positionSetting.setValueSilently(new Vector2f(0.001666673F, 0.05925926F));
   }

   @Override
   protected void render(Render2DEvent event) {
      List<ColoredText> list = this.buildLines();
      int index = FontRendererUtil.getFontHeight();
      int count = 0;
      float value = this.getResolvedY();

      for (ColoredText coloredText : list) {
         FontRendererUtil.drawText(
            event.getContext(), coloredText.text(), (double)this.getResolvedX(), (double)value, coloredText.getCountValue(), (Boolean)this.shadowSetting.getValue()
         );
         count = Math.max(count, FontRendererUtil.getWidth(coloredText.text()));
         value += (float)index;
      }

      this.setAmount3(Math.max(96.0F, (float)count));
      this.setAmount4((float)Math.max(index, list.size() * index));
      super.render(event);
   }

   private List<ColoredText> buildLines() {
      if (isNotInGame()) {
         return mc.currentScreen instanceof HudEditorScreen ? List.of(new ColoredText("TextRadar", -1)) : List.of();
      } else {
         double value = (Double)this.rangeSetting.getValue() * (Double)this.rangeSetting.getValue();
         ArrayList<PlayerEntity> list = new ArrayList<>();

         for (PlayerEntity player : mc.world.getPlayers()) {
            if (player != mc.player
               && player.isAlive()
               && !player.isSpectator()
               && !player.getGameProfile().name().isEmpty()
               && mc.player.squaredDistanceTo(player) <= value) {
               list.add(player);
            }
         }

         list.sort(Comparator.comparingDouble(mc.player::squaredDistanceTo));
         ArrayList<ColoredText> list2 = new ArrayList<>();

         for (PlayerEntity player2 : list) {
            if (list2.size() >= (Integer)this.maxPlayersSetting.getValue()) {
               break;
            }

            StringBuilder stringBuilder = new StringBuilder(player2.getGameProfile().name());
            if ((Boolean)this.healthSetting.getValue()) {
               stringBuilder.append(String.format(Locale.ROOT, " %.1f", player2.getHealth() + player2.getAbsorptionAmount()));
            }

            if ((Boolean)this.distanceSetting.getValue()) {
               stringBuilder.append(String.format(Locale.ROOT, " %.1fm", mc.player.distanceTo(player2)));
            }

            int index = lalahack.LaLaHack.friendManager != null && lalahack.LaLaHack.friendManager.isFriend(player2)
               ? ((Color)this.friendColorSetting.getValue()).getRGB()
               : ((Color)this.playerColorSetting.getValue()).getRGB();
            list2.add(new ColoredText(stringBuilder.toString(), index));
         }

         if (list2.isEmpty() && mc.currentScreen instanceof HudEditorScreen) {
            list2.add(new ColoredText("TextRadar", -1));
         }

         return list2;
      }
   }
}
