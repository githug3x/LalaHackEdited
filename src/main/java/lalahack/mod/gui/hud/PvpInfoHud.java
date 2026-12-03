package lalahack.mod.gui.hud;

import java.util.ArrayList;
import net.minecraft.util.Formatting;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.block.BlockState;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import org.joml.Vector2f;
import lalahack.api.events.render.Render2DEvent;
import lalahack.util.gui.FontRendererUtil;
import lalahack.util.types.enums.Axis;
import lalahack.util.types.settings.Setting;

public final class PvpInfoHud extends DraggableHudElement {
   public static PvpInfoHud pvpInfoHud;
   public final Setting<Axis> modeSetting = this.addEnum("Mode", Axis.VERTICAL);
   public final Setting<Boolean> hTRSetting = this.addBoolean("HTR", true);
   public final Setting<Boolean> pLRSetting = this.addBoolean("PLR", true);
   public final Setting<Boolean> pingSetting = this.addBoolean("Ping", true);
   public final Setting<Boolean> totemSetting = this.addBoolean("Totem", true);
   public final Setting<Boolean> lBYSetting = this.addBoolean("LBY", true);

   public PvpInfoHud() {
      super("PvpInfo", "Displays critical PvP combat indicators.", 50.0F, 50.0F);
      super.positionSetting.setValueSilently(new Vector2f(0.0016666661F, 0.37592593F));
      pvpInfoHud = this;
   }

   @Override
   protected void render(Render2DEvent event) {
      super.render(event);
      if (!isNotInGame() && mc.player != null && mc.world != null) {
         DrawContext context = event.getContext();
         int index = (int)this.getResolvedX();
         int index2 = (int)this.getResolvedY();
         ArrayList<String> list = new ArrayList<>();
         PlayerEntity player = this.findNearestPlayer(12.0);
         if ((Boolean)this.hTRSetting.getValue()) {
            boolean flag = player != null && mc.player.distanceTo(player) <= 4.0F;
            list.add((flag ? Formatting.GREEN : Formatting.DARK_RED) + "HTR");
         }

         if ((Boolean)this.pLRSetting.getValue()) {
            boolean flag2 = player != null && mc.player.distanceTo(player) <= 10.0F;
            list.add((flag2 ? Formatting.GREEN : Formatting.DARK_RED) + "PLR");
         }

         if ((Boolean)this.pingSetting.getValue()) {
            int index3 = this.getPing();
            Formatting formatting = index3 < 40 ? Formatting.GREEN : (index3 < 80 ? Formatting.YELLOW : Formatting.RED);
            list.add("" + formatting + index3 + " MS");
         }

         if ((Boolean)this.totemSetting.getValue()) {
            int index4 = this.countTotems();
            Formatting formatting2 = index4 > 0 ? Formatting.GREEN : Formatting.RED;
            list.add("" + formatting2 + index4);
         }

         if ((Boolean)this.lBYSetting.getValue()) {
            boolean flag3 = this.hasNearbyHazardBlock();
            list.add((flag3 ? Formatting.GREEN : Formatting.DARK_RED) + "LBY");
         }

         if (!list.isEmpty()) {
            if (this.modeSetting.getValue() == Axis.VERTICAL) {
               float amount = 0.0F;
               int index5 = index2;
               float amount2 = 10.0F;

               for (String text2 : list) {
                  FontRendererUtil.drawText(context, text2, (double)index, (double)index5, -1, true);
                  amount = Math.max(amount, (float)FontRendererUtil.getWidth(text2));
                  index5 += 10;
               }

               this.setAmount3(amount);
               this.setAmount4((float)list.size() * amount2);
            } else {
               StringBuilder stringBuilder = new StringBuilder();

               for (int i = 0; i < list.size(); i++) {
                  stringBuilder.append((String)list.get(i));
                  if (i < list.size() - 1) {
                     stringBuilder.append(Formatting.RESET).append(" ");
                  }
               }

               String text = stringBuilder.toString();
               FontRendererUtil.drawText(context, text, (double)index, (double)index2, -1, true);
               this.setAmount3((float)FontRendererUtil.getWidth(text));
               this.setAmount4(10.0F);
            }
         }
      }
   }

   private int countTotems() {
      int index = mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING) ? mc.player.getOffHandStack().getCount() : 0;

      for (int i = 0; i < 36; i++) {
         ItemStack stack = mc.player.getInventory().getStack(i);
         if (stack.isOf(Items.TOTEM_OF_UNDYING)) {
            index += stack.getCount();
         }
      }

      return index;
   }

   private int getPing() {
      if (mc.getNetworkHandler() != null && mc.player != null) {
         PlayerListEntry playerListEntry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
         return playerListEntry != null ? playerListEntry.getLatency() : 0;
      } else {
         return 0;
      }
   }

   private PlayerEntity findNearestPlayer(double value) {
      PlayerEntity player = null;
      double value2 = value * value;

      for (PlayerEntity player2 : mc.world.getPlayers()) {
         if (player2 != mc.player && player2.isAlive() && !player2.isSpectator() && (lalahack.LaLaHack.friendManager == null || !lalahack.LaLaHack.friendManager.isFriend(player2))) {
            double value3 = mc.player.squaredDistanceTo(player2);
            if (value3 <= value2) {
               value2 = value3;
               player = player2;
            }
         }
      }

      return player;
   }

   private boolean hasNearbyHazardBlock() {
      BlockPos pos = mc.player.getBlockPos();
      Direction[] value = new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};

      for (Direction dir : value) {
         BlockPos pos2 = pos.offset(dir);
         BlockState state = mc.world.getBlockState(pos2);
         if (!state.isOf(Blocks.BEDROCK)
            && !state.isOf(Blocks.OBSIDIAN)
            && !state.isOf(Blocks.CRYING_OBSIDIAN)
            && !state.isOf(Blocks.RESPAWN_ANCHOR)) {
            return false;
         }
      }

      return true;
   }
}
