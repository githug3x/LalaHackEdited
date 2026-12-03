package lalahack.mod.modules.misc;

import java.awt.Color;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.crypto.spec.SecretKeySpec;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.sound.SoundEvents;
import net.minecraft.sound.SoundCategory;
import net.minecraft.client.render.Camera;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.network.PlayerListEntry;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import lalahack.api.events.render.Render2DEvent;
import lalahack.api.events.render.Render3DEvent;
import lalahack.api.network.MessageKey;
import lalahack.mod.commands.base.Command;
import lalahack.mod.gui.clickgui.ScreenPosition;
import lalahack.mod.gui.render.CoordinateMarker;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.render.ChatScope2;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.mod.settings.enums.ui.Keybind;
import lalahack.util.misc.render.LhColors;
import lalahack.util.network.ChatMarkerPayload;
import lalahack.util.render.effects.Render2DUtil;
import lalahack.util.types.settings.Setting;

public final class PunctuationModule extends Module {
   public static PunctuationModule punctuationModule;
   private static final Pattern constantValue = Pattern.compile("EnemyHere\\{(-?\\d+),(-?\\d+),(-?\\d+),(-?\\d+)\\}");
   private static final Pattern angleBracketPattern = Pattern.compile("<(.*?)>");
   public final Setting<Boolean> soundSetting = this.addBoolean("Sound", true);
   public final Setting<Double> clearTimeSetting = this.addNumber("ClearTime", 10.0, 0.0, 100.0, 0.1);
   public final Setting<Color> colorSetting = this.addColor("Color", 79, 219, 208, 100);
   public final Setting<Keybind> enemySpotSetting = this.addKeybind("EnemySpot", Keybind.createKeybind());
   public final Setting<String> encryptKeySetting = this.addString("EncryptKey", "IDKWTFTHIS");
   public final Setting<ChatScope2> sendModeSetting = this.addEnum("SendMode", ChatScope2.Public);
   public final Setting<String> singleNameSetting = this.addString("SingleName", "TargetPlayer");
   public final Setting<Double> friendDelaySetting = this.addNumber("FriendDelay", 1.0, 0.1, 10.0, 0.1);
   public final Map<String, CoordinateMarker> mapValue;
   private final Queue<String> queue;
   private String label;
   private long timeValue;
   private boolean flagValue;

   public PunctuationModule() {
      super("Punctuation", "Shares encrypted coordinate markers with other DiDaHack users.", Category.MISC);
      this.mapValue = new ConcurrentHashMap();
      this.queue = new ConcurrentLinkedQueue();
      this.label = "";
      punctuationModule = this;
      this.soundSetting.setDescription("Plays a sound when a marker is created or received.");
      this.clearTimeSetting.setDescription("Seconds before a received or local marker expires.");
      this.colorSetting.setDescription("Beam color and the color sent with this marker.");
      this.enemySpotSetting.setDescription("Marks the block currently under the crosshair.");
      this.encryptKeySetting.setDescription("Only players using the same key can read marker messages.");
      this.sendModeSetting.setDescription("Sends the encrypted marker publicly, to one player, or to every online friend.");
      this.singleNameSetting.setDescription("The recipient used by Single mode.");
      this.friendDelaySetting.setDescription("Delay between direct messages in Friend mode.");
      this.singleNameSetting.setVisibility(this::singleNameVisibility);
      this.friendDelaySetting.setVisibility(this::friendDelayVisibility);
   }

   @Override
   public void onDisable() {
      this.mapValue.clear();
      this.queue.clear();
      this.label = "";
      this.flagValue = false;
   }

   @Override
   public void onTick() {
      if (!isNotInGame()) {
         long now = System.currentTimeMillis();
         long time = (long)((Double)this.clearTimeSetting.getValue() * 1000.0);
         this.mapValue.values().removeIf(marker -> PunctuationModule.isMarkerExpired(now, time, marker));
         boolean flag = ((Keybind)this.enemySpotSetting.getValue()).isPressed();
         if (flag && !this.flagValue && mc.currentScreen == null) {
            this.shareMarkerAtCrosshair();
         }

         this.flagValue = flag;
         this.tickFriendMessageQueue(now);
      }
   }

   @Override
   public void onRender3D(Render3DEvent event) {
      if (!isNotInGame()) {
         MatrixStack matrices = event.getMatrices();

         for (CoordinateMarker coordinateMarker : this.mapValue.values()) {
            BlockPos pos = coordinateMarker.getBlockPos();
            Render2DUtil.drawBoxOutline(
               matrices,
               new Box(
                  (double)pos.getX() + 0.25,
                  -60.0,
                  (double)pos.getZ() + 0.25,
                  (double)pos.getX() + 0.75,
                  320.0,
                  (double)pos.getZ() + 0.75
               ),
               coordinateMarker.getColor()
            );
         }
      }
   }

   @Override
   public void onRender2D(Render2DEvent event) {
      int count = 0;
      if (!isNotInGame()) {
         for (CoordinateMarker coordinateMarker : this.mapValue.values()) {
            ScreenPosition screenPosition = this.projectToScreen(coordinateMarker.getBlockPos().toCenterPos().add(0.0, 1.0, 0.0));
            if (screenPosition != null) {
               String text = coordinateMarker.getLabel().isBlank() ? "Unknown" : coordinateMarker.getLabel();
               count = coordinateMarker.getBlockPos().getX();
               int count2 = coordinateMarker.getBlockPos().getZ();
               int index = coordinateMarker.getBlockPos().getY();
               int index2 = count;
               String text2 = " (" + index2 + ", " + index + ", " + count2 + ")";
               int index3 = mc.textRenderer.getWidth(text);
               int index4 = index3 + mc.textRenderer.getWidth(text2);
               event.getContext().getMatrices().pushMatrix();
               event.getContext().getMatrices().translate(screenPosition.getAmount(), screenPosition.getAmount2());
               event.getContext().getMatrices().scale(0.5F, 0.5F);
               event.getContext().drawText(mc.textRenderer, text, -index4 / 2, -10, -11141291, true);
               event.getContext().drawText(mc.textRenderer, text2, -index4 / 2 + index3, -10, -1, true);
               event.getContext().getMatrices().popMatrix();
            }
         }
      }
   }

   public boolean handleMarkerChatMessage(String text) {
      if (this.isEnabled() && !isNotInGame() && text != null) {
         try {
            String text2 = text.replaceAll("\\u00a7[0-9A-FK-ORa-fk-or]", "");
            ChatMarkerPayload chatMarkerPayload = this.findMarkerPayloadInChat(text2);
            if (chatMarkerPayload == null) {
               return false;
            } else {
               String text3 = this.parseMarkerLabel(text2);
               String now = text3.isBlank() ? "marker-" + System.nanoTime() : text3;
               this.mapValue.put(text3, new CoordinateMarker(text3, chatMarkerPayload.getBlockPos(), chatMarkerPayload.getColor(), System.currentTimeMillis()));
               this.playMarkerSound();
               Command.notify(
                  "{aqua} %s marked at {white}(%d, %d, %d).",
                  LhColors.constantValue,
                  new Object[]{
                     text3.isBlank() ? "Unknown" : text3, chatMarkerPayload.getBlockPos().getX(), chatMarkerPayload.getBlockPos().getY(), chatMarkerPayload.getBlockPos().getZ()
                  }
               );
               return true;
            }
         } catch (RuntimeException runtimeException) {
            return false;
         }
      } else {
         return false;
      }
   }

   public String encodeMarkerMessage(String text) {

      try {
         Matcher matcher = constantValue.matcher(text);
         if (!matcher.find()) {
            return null;
         } else {
            byte[] data = new byte[15];
            data[0] = 1;
            writeIntBigEndian(data, 1, Integer.parseInt(matcher.group(1)));
            writeShortBigEndian(data, 5, (short)Integer.parseInt(matcher.group(2)));
            writeIntBigEndian(data, 7, Integer.parseInt(matcher.group(3)));
            writeIntBigEndian(data, 11, Integer.parseInt(matcher.group(4)));
            byte[] data2 = new byte[8];
            new SecureRandom().nextBytes(data2);
            byte[] data3 = xorCryptPayload(data, (String)this.encryptKeySetting.getValue(), toHexString(data2));
            byte[] data4 = new byte[8 + data3.length];
            System.arraycopy(data2, 0, data4, 0, 8);
            System.arraycopy(data3, 0, data4, 8, data3.length);
            return Base64.getEncoder().encodeToString(data4);
         }
      } catch (RuntimeException runtimeException) {
         return null;
      }
   }

   public String decodePayloadToMarkerString(String text) {
      int count = 0;
      ChatMarkerPayload chatMarkerPayload = this.decodeMarkerPayload(text);
      if (chatMarkerPayload == null) {
         return null;
      } else {
         BlockPos pos = chatMarkerPayload.getBlockPos();
         count = pos.getX();
         int index = pos.getY();
         int index2 = pos.getZ();
         int index3 = chatMarkerPayload.getColor().getRGB();
         int index4 = index2;
         int index5 = index;
         int index6 = count;
         return "EnemyHere{" + index6 + "," + index5 + "," + index4 + "," + index3 + "}";
      }
   }

   public static SecretKeySpec deriveAesKey(String text) {
      try {
         byte[] data = MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8));
         return new SecretKeySpec(Arrays.copyOf(data, 16), "AES");
      } catch (Exception cause) {
         return null;
      }
   }

   private void shareMarkerAtCrosshair() {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      // java.lang.IndexOutOfBoundsException: Index 1 out of bounds for length 0
      //   at java.base/jdk.internal.util.Preconditions.outOfBounds(Preconditions.java:100)
      //   at java.base/jdk.internal.util.Preconditions.outOfBoundsCheckIndex(Preconditions.java:106)
      //   at java.base/jdk.internal.util.Preconditions.checkIndex(Preconditions.java:302)
      //   at java.base/java.util.Objects.checkIndex(Objects.java:385)
      //   at java.base/java.util.ArrayList.get(ArrayList.java:427)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchHelper.simplifyNewEnumSwitch(SwitchHelper.java:337)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchHelper.simplify(SwitchHelper.java:41)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchHelper.simplifySwitches(SwitchHelper.java:30)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchHelper.simplifySwitches(SwitchHelper.java:34)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchHelper.simplifySwitches(SwitchHelper.java:34)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchHelper.simplifySwitches(SwitchHelper.java:34)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchHelper.simplifySwitches(SwitchHelper.java:34)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchHelper.simplifySwitches(SwitchHelper.java:34)
      //   at org.jetbrains.java.decompiler.main.rels.MethodProcessor.codeToJava(MethodProcessor.java:376)
      //
      // Bytecode:
      // 000: bipush 0
      // 001: getstatic lalahack/PunctuationModule.mc Lnet/minecraft/MinecraftClient;
      // 004: invokevirtual net/minecraft/MinecraftClient.getCameraEntity ()Lnet/minecraft/Entity;
      // 007: astore 2
      // 008: pop
      // 009: aload 2
      // 00a: ifnull 016
      // 00d: getstatic lalahack/PunctuationModule.mc Lnet/minecraft/MinecraftClient;
      // 010: invokevirtual net/minecraft/MinecraftClient.getNetworkHandler ()Lnet/minecraft/ClientPlayNetworkHandler;
      // 013: ifnonnull 017
      // 016: return
      // 017: aload 2
      // 018: ldc2_w 256.0
      // 01b: fconst_0
      // 01c: bipush 0
      // 01d: invokevirtual net/minecraft/Entity.raycast (DFZ)Lnet/minecraft/HitResult;
      // 020: astore 3
      // 021: aload 3
      // 022: instanceof net/minecraft/BlockHitResult
      // 025: ifeq 031
      // 028: aload 3
      // 029: checkcast net/minecraft/BlockHitResult
      // 02c: astore 4
      // 02e: goto 032
      // 031: return
      // 032: aload 4
      // 034: invokevirtual net/minecraft/BlockHitResult.getBlockPos ()Lnet/minecraft/BlockPos;
      // 037: astore 5
      // 039: aload 0
      // 03a: aload 5
      // 03c: invokevirtual net/minecraft/BlockPos.getX ()I
      // 03f: aload 5
      // 041: invokevirtual net/minecraft/BlockPos.getY ()I
      // 044: aload 5
      // 046: invokevirtual net/minecraft/BlockPos.getZ ()I
      // 049: aload 0
      // 04a: getfield lalahack/PunctuationModule.colorSetting Llalahack/Setting;
      // 04d: invokevirtual lalahack/Setting.getValue ()Ljava/lang/Object;
      // 050: checkcast java/awt/Color
      // 053: invokevirtual java/awt/Color.getRGB ()I
      // 056: istore 8
      // 058: istore 9
      // 05a: istore 10
      // 05c: istore 11
      // 05e: ldc_w "EnemyHere{"
      // 061: iload 11
      // 063: ldc_w ","
      // 066: iload 10
      // 068: ldc_w ","
      // 06b: iload 9
      // 06d: ldc_w ","
      // 070: iload 8
      // 072: ldc_w "}"
      // 075: invokedynamic makeConcatWithConstants (Ljava/lang/String;ILjava/lang/String;ILjava/lang/String;ILjava/lang/String;ILjava/lang/String;)Ljava/lang/String; bsm=java/lang/invoke/StringConcatFactory.makeConcatWithConstants (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite; args=[ "\u0001\u0001\u0001\u0001\u0001\u0001\u0001\u0001\u0001" ]
      // 07a: invokevirtual lalahack/PunctuationModule.encodeMarkerMessage (Ljava/lang/String;)Ljava/lang/String;
      // 07d: astore 6
      // 07f: aload 6
      // 081: ifnonnull 08e
      // 084: ldc_w "{red} Unable to encrypt Punctuation marker."
      // 087: getstatic lalahack/LhColors.constantValue3 Llalahack/MessageKey;
      // 08a: invokestatic lalahack/Command.notifyFormatted (Ljava/lang/String;Llalahack/MessageKey;)V
      // 08d: return
      // 08e: getstatic lalahack/PunctuationModule.mc Lnet/minecraft/MinecraftClient;
      // 091: getfield net/minecraft/MinecraftClient.player Lnet/minecraft/ClientPlayerEntity;
      // 094: invokevirtual net/minecraft/ClientPlayerEntity.getGameProfile ()Lcom/mojang/authlib/GameProfile;
      // 097: invokevirtual com/mojang/authlib/GameProfile.name ()Ljava/lang/String;
      // 09a: astore 7
      // 09c: aload 0
      // 09d: getfield lalahack/PunctuationModule.mapValue Ljava/util/Map;
      // 0a0: aload 7
      // 0a2: new lalahack/CoordinateMarker
      // 0a5: dup
      // 0a6: aload 7
      // 0a8: aload 5
      // 0aa: invokevirtual net/minecraft/BlockPos.toImmutable ()Lnet/minecraft/BlockPos;
      // 0ad: aload 0
      // 0ae: getfield lalahack/PunctuationModule.colorSetting Llalahack/Setting;
      // 0b1: invokevirtual lalahack/Setting.getValue ()Ljava/lang/Object;
      // 0b4: checkcast java/awt/Color
      // 0b7: invokestatic java/lang/System.currentTimeMillis ()J
      // 0ba: invokespecial lalahack/CoordinateMarker.<init> (Ljava/lang/String;Lnet/minecraft/BlockPos;Ljava/awt/Color;J)V
      // 0bd: invokeinterface java/util/Map.put (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object; 3
      // 0c2: pop
      // 0c3: aload 0
      // 0c4: invokevirtual lalahack/PunctuationModule.playMarkerSound ()V
      // 0c7: ldc_w "{aqua} %s marked at {white}(%d, %d, %d)."
      // 0ca: getstatic lalahack/LhColors.constantValue Llalahack/MessageKey;
      // 0cd: bipush 4
      // 0ce: anewarray 489
      // 0d1: dup
      // 0d2: bipush 0
      // 0d3: aload 7
      // 0d5: aastore
      // 0d6: dup
      // 0d7: bipush 1
      // 0d8: aload 5
      // 0da: invokevirtual net/minecraft/BlockPos.getX ()I
      // 0dd: invokestatic java/lang/Integer.valueOf (I)Ljava/lang/Integer;
      // 0e0: aastore
      // 0e1: dup
      // 0e2: bipush 2
      // 0e3: aload 5
      // 0e5: invokevirtual net/minecraft/BlockPos.getY ()I
      // 0e8: invokestatic java/lang/Integer.valueOf (I)Ljava/lang/Integer;
      // 0eb: aastore
      // 0ec: dup
      // 0ed: bipush 3
      // 0ee: aload 5
      // 0f0: invokevirtual net/minecraft/BlockPos.getZ ()I
      // 0f3: invokestatic java/lang/Integer.valueOf (I)Ljava/lang/Integer;
      // 0f6: aastore
      // 0f7: invokestatic lalahack/Command.notify (Ljava/lang/String;Llalahack/MessageKey;[Ljava/lang/Object;)V
      // 0fa: aload 0
      // 0fb: getfield lalahack/PunctuationModule.sendModeSetting Llalahack/Setting;
      // 0fe: invokevirtual lalahack/Setting.getValue ()Ljava/lang/Object;
      // 101: checkcast lalahack/ChatScope2
      // 104: invokevirtual lalahack/ChatScope2.ordinal ()I
      // 107: tableswitch 66 0 2 25 39 58
      // 120: getstatic lalahack/PunctuationModule.mc Lnet/minecraft/MinecraftClient;
      // 123: invokevirtual net/minecraft/MinecraftClient.getNetworkHandler ()Lnet/minecraft/ClientPlayNetworkHandler;
      // 126: aload 6
      // 128: invokevirtual net/minecraft/ClientPlayNetworkHandler.sendChatMessage (Ljava/lang/String;)V
      // 12b: goto 149
      // 12e: aload 0
      // 12f: aload 6
      // 131: aload 0
      // 132: getfield lalahack/PunctuationModule.singleNameSetting Llalahack/Setting;
      // 135: invokevirtual lalahack/Setting.getValue ()Ljava/lang/Object;
      // 138: checkcast java/lang/String
      // 13b: invokevirtual lalahack/PunctuationModule.sendDirectMessage (Ljava/lang/String;Ljava/lang/String;)V
      // 13e: goto 149
      // 141: aload 0
      // 142: aload 6
      // 144: aload 7
      // 146: invokevirtual lalahack/PunctuationModule.enqueueFriendRecipients (Ljava/lang/String;Ljava/lang/String;)V
      // 149: return
   }

   private void sendDirectMessage(String text, String text2) {
      if (text2 != null && !text2.isBlank()) {
         mc.getNetworkHandler().sendChatCommand("tell " + text2.trim() + " " + text);
      }
   }

   private void enqueueFriendRecipients(String text, String text2) {
      this.queue.clear();
      this.label = text;

      for (PlayerListEntry playerListEntry : mc.getNetworkHandler().getPlayerList()) {
         String text3 = playerListEntry.getProfile().name();
         if (!text3.equalsIgnoreCase(text2) && lalahack.LaLaHack.friendManager != null && lalahack.LaLaHack.friendManager.isFriendByName(text3)) {
            this.queue.add(text3);
         }
      }

      this.timeValue = 0L;
   }

   private void tickFriendMessageQueue(long time) {
      if (!this.queue.isEmpty() && this.sendModeSetting.getValue() == ChatScope2.Friend && mc.getNetworkHandler() != null) {
         if (time - this.timeValue >= (long)((Double)this.friendDelaySetting.getValue() * 1000.0)) {
            String text = (String)this.queue.poll();
            if (text != null) {
               mc.getNetworkHandler().sendChatCommand("tell " + text + " " + this.label);
               Command.notify("{gray} Marker sent to %s.", LhColors.constantValue, new Object[]{text});
               this.timeValue = time;
            }
         }
      }
   }

   private ChatMarkerPayload findMarkerPayloadInChat(String text) {

      for (String text3 : text.split("\\s+")) {
         String text2 = text3.replaceAll("[^a-zA-Z0-9+/=]", "");
         if (text2.length() >= 10) {
            ChatMarkerPayload chatMarkerPayload = this.decodeMarkerPayload(text2);
            if (chatMarkerPayload != null) {
               return chatMarkerPayload;
            }
         }
      }

      return null;
   }

   private ChatMarkerPayload decodeMarkerPayload(String text) {

      try {
         byte[] data = Base64.getDecoder().decode(text);
         if (data.length != 23) {
            return null;
         } else {
            byte[] data2 = Arrays.copyOf(data, 8);
            byte[] data3 = xorCryptPayload(Arrays.copyOfRange(data, 8, data.length), (String)this.encryptKeySetting.getValue(), toHexString(data2));
            if (data3[0] != 1) {
               return null;
            } else {
               BlockPos pos = new BlockPos(readIntBigEndian(data3, 1), readShortBigEndian(data3, 5), readIntBigEndian(data3, 7));
               return new ChatMarkerPayload(pos, new Color(readIntBigEndian(data3, 11), true));
            }
         }
      } catch (IllegalArgumentException illegalArgumentException) {
         return null;
      }
   }

   private String parseMarkerLabel(String text) {
      Matcher matcher = angleBracketPattern.matcher(text);
      if (matcher.find()) {
         return matcher.group(1).trim();
      } else {
         String[] names = text.trim().split("\\s+");
         return names.length == 0 ? "" : names[0].replaceAll("[^a-zA-Z0-9_]", "");
      }
   }

   private void playMarkerSound() {
      if ((Boolean)this.soundSetting.getValue() && mc.world != null) {
         mc.world.playSoundFromEntityClient(mc.player, SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 100.0F, 1.9F);
      }
   }

   private ScreenPosition projectToScreen(Vec3d vec) {
      Camera camera = mc.gameRenderer.getCamera();
      if (camera != null && camera.isReady()) {
         Vec3d vec2 = camera.getCameraPos();
         Vector3f vec3 = new Vector3f(
            (float)(vec.x - vec2.x), (float)(vec.y - vec2.y), (float)(vec.z - vec2.z)
         );
         vec3.rotate(new Quaternionf(camera.getRotation()).conjugate());
         if (vec3.z >= -0.05F) {
            return null;
         } else {
            float value = (float)mc.getWindow().getScaledWidth();
            float value2 = (float)mc.getWindow().getScaledHeight();
            if (!(value <= 0.0F) && !(value2 <= 0.0F)) {
               float value3 = (float)Math.toRadians((double)((Integer)mc.options.getFov().getValue()).intValue());
               float value4 = (float)Math.tan((double)(value3 * 0.5F));
               float value5 = -vec3.z;
               float value6 = value * 0.5F + vec3.x / (value5 * value4 * (value / value2)) * value * 0.5F;
               float value7 = value2 * 0.5F - vec3.y / (value5 * value4) * value2 * 0.5F;
               return !(value6 < -64.0F) && !(value6 > value + 64.0F) && !(value7 < -32.0F) && !(value7 > value2 + 32.0F) ? new ScreenPosition(value6, value7) : null;
            } else {
               return null;
            }
         }
      } else {
         return null;
      }
   }

   private static byte[] xorCryptPayload(byte[] data, String text, String text2) {

      try {
         MessageDigest digest = MessageDigest.getInstance("SHA-256");
         digest.update(text.getBytes(StandardCharsets.UTF_8));
         digest.update(text2.getBytes(StandardCharsets.UTF_8));
         byte[] data2 = digest.digest();
         byte[] data3 = new byte[data.length];

         for (int i = 0; i < data.length; i++) {
            if (i > 0 && i % 32 == 0) {
               digest.reset();
               digest.update(data2);
               digest.update((byte)(i / 32));
               data2 = digest.digest();
            }

            data3[i] = (byte)(data[i] ^ data2[i % 32]);
         }

         return data3;
      } catch (Exception cause) {
         return (byte[])data.clone();
      }
   }

   private static void writeIntBigEndian(byte[] data, int index, int index2) {
      data[index] = (byte)(index2 >>> 24);
      data[index + 1] = (byte)(index2 >>> 16);
      data[index + 2] = (byte)(index2 >>> 8);
      data[index + 3] = (byte)index2;
   }

   private static void writeShortBigEndian(byte[] data, int index, short value) {
      data[index] = (byte)(value >>> 8);
      data[index + 1] = (byte)value;
   }

   private static int readIntBigEndian(byte[] data, int index) {
      return (data[index] & 0xFF) << 24 | (data[index + 1] & 0xFF) << 16 | (data[index + 2] & 0xFF) << 8 | data[index + 3] & 0xFF;
   }

   private static short readShortBigEndian(byte[] data, int index) {
      return (short)((data[index] & 255) << 8 | data[index + 1] & 255);
   }

   private static String toHexString(byte[] data) {
      StringBuilder stringBuilder = new StringBuilder(data.length * 2);

      for (byte value : data) {
         stringBuilder.append(String.format("%02x", value));
      }

      return stringBuilder.toString();
   }

   private static boolean isMarkerExpired(long time, long time2, CoordinateMarker coordinateMarker) {
      return time - coordinateMarker.getTimeValue() >= time2;
   }

   private boolean friendDelayVisibility(Double value) {
      return this.sendModeSetting.getValue() == ChatScope2.Friend;
   }

   private boolean singleNameVisibility(String text) {
      return this.sendModeSetting.getValue() == ChatScope2.Single;
   }
}
