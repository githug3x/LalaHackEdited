package lalahack.api.platform;

import com.sun.jna.Library;
import com.sun.jna.Native;
public interface ProcessorFeatureNative extends Library {
   ProcessorFeatureNative INSTANCE = (ProcessorFeatureNative)Native.load("kernel32", ProcessorFeatureNative.class);

   boolean IsProcessorFeaturePresent(int value);
}
