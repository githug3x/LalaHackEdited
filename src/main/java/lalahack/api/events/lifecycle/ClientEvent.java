package lalahack.api.events.lifecycle;

import lalahack.api.events.base.Event;
import lalahack.mod.settings.enums.ui.Configurable;
import lalahack.util.network.ClientEventType;
import lalahack.util.types.settings.Setting;

public class ClientEvent extends Event {
   private final ClientEventType clientEventType;
   private final Configurable configurable;
   private Setting setting;

   public ClientEvent(ClientEventType clientEventType2, Configurable configurable2) {
      this.clientEventType = clientEventType2;
      this.configurable = configurable2;
   }

   public ClientEvent(Setting setting2) {
      this(ClientEventType.SETTING_UPDATE, setting2.getOwner());
      this.setting = setting2;
   }

   public ClientEventType getClientEventType() {
      return this.clientEventType;
   }

   public Configurable getConfigurable() {
      return this.configurable;
   }

   public Setting getSetting() {
      return this.setting;
   }
}
