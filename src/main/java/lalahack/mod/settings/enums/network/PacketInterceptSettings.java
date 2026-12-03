package lalahack.mod.settings.enums.network;

import lalahack.util.types.settings.Setting;

public class PacketInterceptSettings {
   public final Setting setting;
   public final Setting modeSetting;
   public final Setting delaySetting;

   public PacketInterceptSettings(Setting setting4, Setting setting5, Setting setting6) {
      this.setting = setting4;
      this.modeSetting = setting5;
      this.delaySetting = setting6;
   }
}
