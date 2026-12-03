package lalahack.util.misc.render;

import lalahack.api.network.HashedMessageKey;
import lalahack.api.network.MessageKey;

public class LhColors {
   public static final MessageKey constantValue;
   public static final MessageKey formattedMessageKey = HashedMessageKey.ofLong(0L);
   public static final MessageKey errorMessageKey = HashedMessageKey.ofLong(1L);

   static {
      long time = 4359112853876825317L;
      long time2 = -4359112853876825318L;
      byte value = -1;
      long time3 = -1L;
      constantValue = HashedMessageKey.ofLong(time3);
   }
}
