package lalahack.api.platform;

import com.sun.jna.Library;
import com.sun.jna.Native;
import com.sun.jna.Pointer;
public interface Imm32Native extends Library {
   Imm32Native IMM32 = (Imm32Native)Native.load("imm32", Imm32Native.class);
   Imm32Native USER32 = (Imm32Native)Native.load("user32", Imm32Native.class);

   Pointer GetForegroundWindow();

   Pointer ImmGetContext(Pointer pointer);

   Pointer ImmAssociateContext(Pointer pointer, Pointer pointer2);

   boolean ImmReleaseContext(Pointer pointer2, Pointer pointer3);
}
