package lalahack.mod.modules.misc;

import bichi.event.system.Subscribe;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;
import lalahack.api.events.lifecycle.ClientTickEvent;
import lalahack.api.events.world.PacketInboundEvent;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.misc.security.FeatureAccessGate;
import lalahack.util.types.settings.Setting;
public class AutoAnswerModule extends Module {
   public static AutoAnswerModule INSTANCE;
   public final Setting<Boolean> autoAnswerSetting = this.addBoolean("AutoAnswer", true);
   private static final String[] stringArray = new String[]{"A", "B", "C"};
   private static final Map<String, String> mapValue = new HashMap<>();
   private boolean flagValue;

   public AutoAnswerModule() {
      super("AutoAnswer", "Answers queue-server questions automatically", Category.MISC);
      INSTANCE = this;
   }

   @Override
   public void onEnable() {
      if (!FeatureAccessGate.isFeatureAllowed("autoanswer")) {
         this.syncState();
      }
   }

   @Subscribe
   private void onClientTickEvent(ClientTickEvent event) {
      if (isNotInGame()) {
         this.flagValue = false;
      } else {
         this.flagValue = this.findItemSlot(Items.COMPASS, false) != -1;
      }
   }

   @Subscribe
   private void onPacketInboundEvent(PacketInboundEvent event) {
      if (!isNotInGame() && mc.getNetworkHandler() != null) {
         if ((Boolean)this.autoAnswerSetting.getValue()) {
            if (this.flagValue) {
               if (event.getPacket() instanceof GameMessageS2CPacket gameMessageS2CPacket) {
                  String text = gameMessageS2CPacket.content().getString();

                  for (Entry entry : mapValue.entrySet()) {
                     if (text.contains((CharSequence)entry.getKey())) {
                        for (String text2 : stringArray) {
                           if (text.contains(text2 + "." + (String)entry.getValue())) {
                              this.sendAnswer(text2.toLowerCase());
                              return;
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   public void onDisable() {
      this.flagValue = false;
   }

   private void sendAnswer(String text) {
      ChatModule chatModule = lalahack.LaLaHack.moduleManager == null ? null : (ChatModule)lalahack.LaLaHack.moduleManager.getModule(ChatModule.class);
      boolean flag = chatModule != null && (Boolean)chatModule.suffixSetting.getValue();
      if (chatModule != null) {
         chatModule.suffixSetting.setValueSilently(false);
      }

      try {
         mc.getNetworkHandler().sendChatMessage(text);
      } finally {
         if (chatModule != null) {
            chatModule.suffixSetting.setValueSilently(flag);
         }
      }
   }

   private int findItemSlot(Item item, boolean flag) {
      int size = flag ? 9 : mc.player.getInventory().size();

      for (int i = 0; i < size; i++) {
         if (mc.player.getInventory().getStack(i).isOf(item)) {
            return i;
         }
      }

      return -1;
   }

   static {
      mapValue.put("\u7ea2\u77f3\u706b\u628a", "15");
      mapValue.put("\u732a\u88ab\u95ea\u7535", "\u50f5\u5c38\u732a\u4eba");
      mapValue.put("\u5c0f\u7bb1\u5b50\u80fd", "27");
      mapValue.put("\u5f00\u670d\u5e74\u4efd", "2020");
      mapValue.put("\u5b9a\u4f4d\u672b\u5730\u9057\u8ff9", "0");
      mapValue.put("\u722c\u884c\u8005\u88ab\u95ea\u7535", "\u9ad8\u538b\u722c\u884c\u8005");
      mapValue.put("\u5927\u7bb1\u5b50\u80fd", "54");
      mapValue.put("\u7f8a\u9a7c\u4f1a\u4e3b\u52a8", "\u4e0d\u4f1a");
      mapValue.put("\u65e0\u9650\u6c34", "3");
      mapValue.put("\u6316\u6398\u901f\u5ea6\u6700\u5feb", "\u91d1\u9550");
      mapValue.put("\u51cb\u7075\u6b7b\u540e", "\u4e0b\u754c\u4e4b\u661f");
      mapValue.put("\u82e6\u529b\u6015\u7684\u5b98\u65b9", "\u722c\u884c\u8005");
      mapValue.put("\u5357\u74dc\u7684\u751f\u957f", "\u4e0d\u9700\u8981");
      mapValue.put("\u5b9a\u4f4d\u672b\u5730", "0");
   }
}
