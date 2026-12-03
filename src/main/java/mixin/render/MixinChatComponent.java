package mixin.render;
import net.minecraft.text.Text;
import net.minecraft.client.gui.hud.ChatHudLine;
import net.minecraft.client.gui.hud.ChatHudLine.Visible;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.gui.hud.ChatHud.Backend;
import net.minecraft.util.math.MathHelper;
import net.minecraft.network.message.MessageSignatureData;
import net.minecraft.client.gui.hud.MessageIndicator;
import com.llamalad7.mixinextras.sugar.Local;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import org.joml.Matrix3x2f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import lalahack.LaLaHack;
import lalahack.mod.modules.misc.ChatModule;
import lalahack.util.domain.ui.ChatHudMessageAccess;

@Mixin({ChatHud.class})
public abstract class MixinChatComponent implements ChatHudMessageAccess {
   @Final
   @Shadow
   private MinecraftClient client;
   @Final
   @Shadow
   private List<ChatHudLine> messages;
   @Final
   @Shadow
   private List<net.minecraft.client.gui.hud.ChatHudLine.Visible> visibleMessages;
   @Shadow
   private int scrolledLines;
   @Shadow
   private boolean hasUnreadNewMessages;
   @Unique
   private int lalahack$scrollBeforeMessage;
   @Unique
   private net.minecraft.client.gui.hud.ChatHud.Backend lalahack$currentAccess;
   @Unique
   private float lalahack$currentXOffset;
   @Unique
   private static final Map<net.minecraft.client.gui.hud.ChatHudLine.Visible, Long> lalahack$animStartTimes = Collections.synchronizedMap(new WeakHashMap<>());

   @Shadow
   private void refresh() {
   }

   @Shadow
   public abstract int getVisibleLineCount();

   @Inject(
      method = {"forEachVisibleLine"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$protectForEachLine(@Coerce Object object, @Coerce Object object2, CallbackInfoReturnable callbackInfoReturnable) {
      if (this.visibleMessages != null && !this.visibleMessages.isEmpty()) {
         int size = Math.max(0, this.visibleMessages.size() - this.getVisibleLineCount());
         if (this.scrolledLines < 0 || this.scrolledLines > size) {
            this.scrolledLines = MathHelper.clamp(this.scrolledLines, 0, size);
         }
      } else {
         this.scrolledLines = 0;
         callbackInfoReturnable.setReturnValue(0);
      }
   }

   @Inject(
      method = {"clear"},
      at = {@At("RETURN")}
   )
   private void lalahack$onClearMessages(boolean flag, CallbackInfo callbackInfo) {
      this.scrolledLines = 0;
      this.lalahack$scrollBeforeMessage = 0;
      lalahack$animStartTimes.clear();
   }

   @Inject(
      method = {"render(Lnet/minecraft/client/gui/hud/ChatHud$Backend;IIZ)V"},
      at = {@At("HEAD")}
   )
   private void lalahack$captureAccess(net.minecraft.client.gui.hud.ChatHud.Backend backend, int index, int index2, boolean flag, CallbackInfo callbackInfo) {
      this.lalahack$currentAccess = backend;
      this.lalahack$currentXOffset = 0.0F;
   }

   @Inject(
      method = {"render(Lnet/minecraft/client/gui/hud/ChatHud$Backend;IIZ)V"},
      at = {@At("RETURN")}
   )
   private void lalahack$releaseAccess(net.minecraft.client.gui.hud.ChatHud.Backend backend, int index, int index2, boolean flag, CallbackInfo callbackInfo) {
      this.lalahack$currentAccess = null;
      this.lalahack$currentXOffset = 0.0F;
   }

   @Inject(
      method = {"forEachVisibleLine"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/hud/ChatHud$LineConsumer;accept(Lnet/minecraft/client/gui/hud/ChatHudLine$Visible;IF)V"
      )}
   )
   private void lalahack$beforeLineAccept(@Coerce Object object, @Coerce Object object2, CallbackInfoReturnable callbackInfoReturnable, @Local net.minecraft.client.gui.hud.ChatHudLine.Visible visible) {
      if (this.lalahack$currentAccess != null && visible != null) {
         ChatModule chatModule = (ChatModule)LaLaHack.moduleManager.getModule(ChatModule.class);
         if (chatModule != null && chatModule.isEnabled() && (Boolean)chatModule.animationSetting.getValue()) {
            if (this.client.inGameHud.getTicks() - visible.addedTime() <= 10) {
               long time = lalahack$animStartTimes.computeIfAbsent(visible, MixinChatComponent::lalahack$currentTimeMillis);
               long now = System.currentTimeMillis() - time;
               long time2 = 300L;
               if (now >= 0L && now < time2) {
                  double value = (double)now / 300.0;
                  double value2 = 1.0 - Math.pow(1.0 - value, 3.0);
                  double value3 = 1.0 - value2;
                  float value4 = (float)(value3 * -50.0);
                  this.lalahack$currentXOffset = value4;
                  this.lalahack$currentAccess.updatePose(pose -> lalahack$translateBeforeLine(value4, pose));
               } else {
                  this.lalahack$currentXOffset = 0.0F;
               }
            }
         }
      }
   }

   @Inject(
      method = {"forEachVisibleLine"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/hud/ChatHud$LineConsumer;accept(Lnet/minecraft/client/gui/hud/ChatHudLine$Visible;IF)V",
         shift = Shift.AFTER
      )}
   )
   private void lalahack$afterLineAccept(@Coerce Object object, @Coerce Object object2, CallbackInfoReturnable callbackInfoReturnable) {
      if (this.lalahack$currentAccess != null && this.lalahack$currentXOffset != 0.0F) {
         float value = -this.lalahack$currentXOffset;
         this.lalahack$currentAccess.updatePose(pose -> lalahack$translateAfterLine(value, pose));
         this.lalahack$currentXOffset = 0.0F;
      }
   }

   @Inject(
      method = {"addMessage(Lnet/minecraft/text/Text;Lnet/minecraft/network/message/MessageSignatureData;Lnet/minecraft/client/gui/hud/MessageIndicator;)V"},
      at = {@At("HEAD")}
   )
   private void lalahack$rememberScroll(Text text, MessageSignatureData messageSignatureData, MessageIndicator messageIndicator, CallbackInfo callbackInfo) {
      this.lalahack$scrollBeforeMessage = this.scrolledLines;
   }

   @Inject(
      method = {"addMessage(Lnet/minecraft/text/Text;Lnet/minecraft/network/message/MessageSignatureData;Lnet/minecraft/client/gui/hud/MessageIndicator;)V"},
      at = {@At("RETURN")}
   )
   private void lalahack$restoreScroll(Text text, MessageSignatureData messageSignatureData, MessageIndicator messageIndicator, CallbackInfo callbackInfo) {
      ChatModule chatModule = (ChatModule)LaLaHack.moduleManager.getModule(ChatModule.class);
      if (chatModule != null && chatModule.isEnabled() && (Boolean)chatModule.antiScrollSetting.getValue() && this.lalahack$scrollBeforeMessage > 0) {
         if (this.visibleMessages != null && !this.visibleMessages.isEmpty()) {
            int size = Math.max(0, this.visibleMessages.size() - this.getVisibleLineCount());
            this.scrolledLines = MathHelper.clamp(this.lalahack$scrollBeforeMessage, 0, size);
            this.hasUnreadNewMessages = true;
         } else {
            this.scrolledLines = 0;
         }
      }
   }

   @ModifyVariable(
      method = {"addMessage(Lnet/minecraft/text/Text;Lnet/minecraft/network/message/MessageSignatureData;Lnet/minecraft/client/gui/hud/MessageIndicator;)V"},
      at = @At("HEAD"),
      argsOnly = true
   )
   private Text lalahack$timestamp(Text text) {
      ChatModule chatModule = (ChatModule)LaLaHack.moduleManager.getModule(ChatModule.class);
      return (Text)(chatModule != null && chatModule.isEnabled() && chatModule.timeStampsSetting.getValue() && text != null
         ? Text.literal("[" + LocalTime.now().withNano(0) + "] ").append(text)
         : text);
   }

   @Override
   public void lalahack$addMessage(ChatHudLine chatHudLine) {
      if (this.client != null && !this.client.isOnThread()) {
         this.client.execute(() -> this.lalahack$addMessageLine(chatHudLine));
      } else {
         this.messages.add(0, chatHudLine);
         this.refresh();
      }
   }

   @Override
   public void lalahack$removeMessage(MessageSignatureData messageSignatureData) {
      if (this.client != null && !this.client.isOnThread()) {
         this.client.execute(() -> this.lalahack$removeMessagesBySignature(messageSignatureData));
      } else {
         this.messages.removeIf(message -> lalahack$matchesMessageSignature(messageSignatureData, message));
         this.refresh();
      }
   }

   private static boolean lalahack$matchesMessageSignature(MessageSignatureData messageSignatureData, ChatHudLine chatHudLine) {
      return messageSignatureData.equals(chatHudLine.signature());
   }

   private void lalahack$removeMessagesBySignature(MessageSignatureData messageSignatureData) {
      this.lalahack$removeMessage(messageSignatureData);
   }

   private void lalahack$addMessageLine(ChatHudLine chatHudLine) {
      this.lalahack$addMessage(chatHudLine);
   }

   private static void lalahack$translateAfterLine(float value, Matrix3x2f matrix3x2f) {
      matrix3x2f.translate(value, 0.0F);
   }

   private static void lalahack$translateBeforeLine(float value, Matrix3x2f matrix3x2f) {
      matrix3x2f.translate(value, 0.0F);
   }

   private static Long lalahack$currentTimeMillis(net.minecraft.client.gui.hud.ChatHudLine.Visible visible) {
      return System.currentTimeMillis();
   }
}
