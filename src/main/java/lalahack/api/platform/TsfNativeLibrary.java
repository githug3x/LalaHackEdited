package lalahack.api.platform;

import com.sun.jna.Library;
import com.sun.jna.Pointer;
public interface TsfNativeLibrary extends Library {
   int TSF_Init();

   void TSF_Cleanup();

   int TSF_GetComposition(Pointer pointer, int value);

   int TSF_GetCandidateCount();

   int TSF_GetCandidate(int value, Pointer pointer2, int value2);
}
