package lalahack.mod.modules.misc;

import bichi.event.system.Subscribe;
import lalahack.api.events.lifecycle.ClientTickEvent;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.network.ChatPrefixStyle;
import lalahack.util.render.cache.IndicatorColor;
import lalahack.util.types.settings.Setting;
public class ChatModule extends Module {
   public static ChatModule INSTANCE;
   public final Setting<Boolean> antiScrollSetting = this.addBoolean("AntiScroll", true);
   public final Setting<Boolean> timeStampsSetting = this.addBoolean("TimeStamps", true);
   public final Setting<Boolean> animationSetting = this.addBoolean("Animation", true);
   public final Setting<Boolean> prefixSetting = this.addBoolean("Prefix", true);
   public final Setting<IndicatorColor> prefixModeSetting = this.addEnum("PrefixMode", IndicatorColor.GREEN);
   public final Setting<Boolean> suffixSetting = this.addBoolean("Suffix", false);
   public final Setting<ChatPrefixStyle> suffixModeSetting = this.addEnum("SuffixMode", ChatPrefixStyle.LALAH4CK);
   public static String label;
   public static String suffixLabel = ChatPrefixStyle.LALAH4CK.getLabel();

   public ChatModule() {
      super("Chat", "LaLahack chat improvements", Category.MISC);
      INSTANCE = this;
      this.prefixModeSetting.setVisibility(this::prefixModeVisible);
      this.suffixModeSetting.setVisibility(this::suffixModeVisible);
   }

   @Subscribe
   public void onClientTickChat(ClientTickEvent event) {
      if ((Boolean)this.prefixSetting.getValue()) {
         label = ((IndicatorColor)this.prefixModeSetting.getValue()).getLabel();
      } else {
         label = "";
      }

      if ((Boolean)this.suffixSetting.getValue()) {
         suffixLabel = ((ChatPrefixStyle)this.suffixModeSetting.getValue()).getLabel();
      } else {
         suffixLabel = "";
      }
   }

   public static String getPrefix() {
      return INSTANCE != null && INSTANCE.isEnabled() && INSTANCE.prefixSetting.getValue()
         ? ((IndicatorColor)INSTANCE.prefixModeSetting.getValue()).getLabel()
         : "";
   }

   public static String getSuffix() {
      return INSTANCE != null && INSTANCE.isEnabled() && INSTANCE.suffixSetting.getValue()
         ? ((ChatPrefixStyle)INSTANCE.suffixModeSetting.getValue()).getLabel()
         : "";
   }

   private boolean suffixModeVisible(ChatPrefixStyle chatPrefixStyle) {
      return (Boolean)this.suffixSetting.getValue();
   }

   private boolean prefixModeVisible(IndicatorColor indicatorColor) {
      return (Boolean)this.prefixSetting.getValue();
   }
}
