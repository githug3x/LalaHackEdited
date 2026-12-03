package lalahack.util.domain.common.game_state;

import java.util.Map;
import lalahack.util.types.records.ScanState;
public interface ScanListener {
   void postStateChange(ScanState scanState, String text);

   void onLoginResponse(Map map);
}
