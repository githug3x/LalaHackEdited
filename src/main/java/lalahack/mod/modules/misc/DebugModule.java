package lalahack.mod.modules.misc;

import bichi.event.system.Subscribe;
import java.io.BufferedWriter;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.NetworkSide;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.common.KeepAliveS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.c2s.common.KeepAliveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.s2c.common.CommonPingS2CPacket;
import net.minecraft.network.packet.c2s.common.CommonPongC2SPacket;
import net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket;
import net.minecraft.network.packet.PlayPackets;
import net.minecraft.network.packet.PacketType;
import lalahack.api.events.world.PacketInboundEvent;
import lalahack.api.events.world.PacketSendEvent;
import lalahack.api.network.PacketLogger;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.network.PacketInterceptSettings;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.mod.settings.enums.ui.ConfigScope;
import lalahack.util.network.PacketLogFormatter;
import lalahack.util.types.enums.InteractMode;
import lalahack.util.types.settings.Setting;
public class DebugModule extends Module {
   public final Setting<ConfigScope> pageSetting = this.addEnum("Page", ConfigScope.SERVER);
   public final Setting<Boolean> chatSetting = this.addBoolean("Chat", true);
   public final Setting<Boolean> fileLogSetting = this.addBoolean("FileLog", false);
   public final Setting<Boolean> ignoreKeepAliveSetting = this.addBoolean("IgnoreKeepAlive", true);
   public final Setting<Boolean> enableAllServerSetting = this.addBoolean("EnableAllServer", false);
   public final Setting<Boolean> enableAllClientSetting = this.addBoolean("EnableAllClient", false);
   private final Map<PacketType<?>, PacketInterceptSettings> mapValue = new LinkedHashMap();
   private final Map<PacketType<?>, PacketInterceptSettings> clientPacketSettings = new LinkedHashMap();
   private final ScheduledExecutorService scheduledExecutorService = Executors.newSingleThreadScheduledExecutor(DebugModule::threadFactory);
   private final Set setValue = Collections.newSetFromMap(new ConcurrentHashMap());
   private final PacketLogger packetLogger = new PacketLogger("debug");

   public DebugModule() {
      super("Debug", "Exhaustive packet inspector with cancel & delay control.", Category.MISC);
      this.chatSetting.setVisibility(this::chatVisibility);
      this.fileLogSetting.setVisibility(this::fileLogVisibility);
      this.ignoreKeepAliveSetting.setVisibility(this::ignoreKeepAliveVisibility);
      this.enableAllServerSetting.setVisibility(this::enableAllServerVisibility);
      this.enableAllClientSetting.setVisibility(this::enableAllClientVisibility);
      this.dumpPacketRegistry();
   }

   private void dumpPacketRegistry() {
      Field[] value2 = PlayPackets.class.getDeclaredFields();
      ArrayList<String> list = new ArrayList();
      ArrayList<String> list2 = new ArrayList();

      for (Field field : value2) {
         try {
            field.setAccessible(true);
            if (field.get(null) instanceof PacketType packetType) {
               NetworkSide networkSide = packetType.side();
               String text = packetType.id().getPath();
               if (networkSide == NetworkSide.CLIENTBOUND) {
                  Setting<Boolean> setting = this.addBoolean(text, false);
                  setting.setVisibility(this::serverPacketToggleVisibility);
                  Setting<InteractMode> setting2 = this.addEnum(text + "_Mode", InteractMode.NONE);
                  setting2.setParent(setting);
                  setting2.setVisibility(value -> this.serverPacketModeVisibility(setting, value));
                  Setting<Integer> setting3 = this.addNumber(text + "_Delay", 100, 10, 5000, 10);
                  setting3.setParent(setting);
                  setting3.setVisibility(value -> this.serverPacketDelayVisibility(setting, setting2, value));
                  this.mapValue.put(packetType, new PacketInterceptSettings(setting, setting2, setting3));
                  list.add(String.format(Locale.ROOT, "[ServerPacket] %-35s -> ID: %s", text, packetType.id()));
               } else if (networkSide == NetworkSide.SERVERBOUND) {
                  Setting<Boolean> setting4 = this.addBoolean(text, false);
                  setting4.setVisibility(this::clientPacketToggleVisibility);
                  Setting<InteractMode> setting5 = this.addEnum(text + "_Mode", InteractMode.NONE);
                  setting5.setParent(setting4);
                  setting5.setVisibility(value -> this.clientPacketModeVisibility(setting4, value));
                  Setting<Integer> setting6 = this.addNumber(text + "_Delay", 100, 10, 5000, 10);
                  setting6.setParent(setting4);
                  setting6.setVisibility(value -> this.clientPacketDelayVisibility(setting4, setting5, value));
                  this.clientPacketSettings.put(packetType, new PacketInterceptSettings(setting4, setting5, setting6));
                  list2.add(String.format(Locale.ROOT, "[ClientPacket] %-35s -> ID: %s", text, packetType.id()));
               }
            }
         } catch (Throwable cause) {
         }
      }

      Collections.sort(list);
      Collections.sort(list2);
      this.writeRegistryLog(list, list2);
      System.out.println("[DebugModule] Successfully loaded " + this.mapValue.size() + " Server packets and " + this.clientPacketSettings.size() + " Client packets.");
   }

   private void writeRegistryLog(List<String> list, List<String> list2) {

      try {
         Path path = FabricLoader.getInstance().getGameDir().resolve("lalahack").resolve("packetlog");
         Files.createDirectories(path);
         Path path2 = path.resolve("all_packets_registry.log");

         try (BufferedWriter bufferedWriter = Files.newBufferedWriter(path2, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            bufferedWriter.write("================================================================================");
            bufferedWriter.newLine();
            bufferedWriter.write(
               "          Minecraft 1.21.11 \u5b98\u65b9\u7f51\u7edc\u6570\u636e\u5305\u5b8c\u6574\u6ce8\u518c\u8868 (\u5171 "
                  + (list.size() + list2.size())
                  + " \u4e2a)"
            );
            bufferedWriter.newLine();
            bufferedWriter.write("================================================================================");
            bufferedWriter.newLine();
            bufferedWriter.newLine();
            bufferedWriter.write("------------------ \u3010CLIENT \u5ba2\u6237\u7aef\u4e0a\u4f20\u5305 (\u5171 " + list2.size() + " \u4e2a)\u3011 ------------------");
            bufferedWriter.newLine();

            for (String text : list2) {
               bufferedWriter.write(text);
               bufferedWriter.newLine();
            }

            bufferedWriter.newLine();
            bufferedWriter.write("------------------ \u3010SERVER \u670d\u52a1\u7aef\u4e0b\u53d1\u5305 (\u5171 " + list.size() + " \u4e2a)\u3011 ------------------");
            bufferedWriter.newLine();

            for (String text2 : list) {
               bufferedWriter.write(text2);
               bufferedWriter.newLine();
            }
         }
      } catch (Throwable cause) {
      }
   }

   @Override
   public void onEnable() {
      this.setValue.clear();
      this.packetLogger.beginLogging((Boolean)this.chatSetting.getValue(), (Boolean)this.fileLogSetting.getValue());
   }

   @Override
   public void onDisable() {
      this.setValue.clear();
      this.packetLogger.closeWriter();
   }

   @Subscribe
   public void onPacketReceiveEvent(PacketInboundEvent event) {
      if (this.isEnabled()) {
         Packet packet = event.getPacket();
         if (!(Boolean)this.ignoreKeepAliveSetting.getValue() || !(packet instanceof KeepAliveS2CPacket) && !(packet instanceof CommonPingS2CPacket)) {
            PacketInterceptSettings packetInterceptSettings = (PacketInterceptSettings)this.mapValue.get(packet.getPacketType());
            boolean flag = packetInterceptSettings != null && (Boolean)packetInterceptSettings.setting.getValue();
            if ((Boolean)this.enableAllServerSetting.getValue() || flag) {
               String text = "RECV";
               if (flag && packetInterceptSettings.modeSetting.getValue() != InteractMode.NONE) {
                  text = packetInterceptSettings.modeSetting.getValue() == InteractMode.CANCEL ? "DROP" : "HOLD";
               }

               this.packetLogger.writeLogLine(text, this.formatPacketDetail(packet));
            }

            if (flag && packetInterceptSettings.modeSetting.getValue() != InteractMode.NONE) {
               if (packetInterceptSettings.modeSetting.getValue() == InteractMode.CANCEL) {
                  event.cancel();
               } else if (packetInterceptSettings.modeSetting.getValue() == InteractMode.DELAY) {
                  event.cancel();
                  int index = (Integer)packetInterceptSettings.delaySetting.getValue();
                  this.scheduledExecutorService.schedule(() -> DebugModule.applyPacketDelayed(packet), (long)index, TimeUnit.MILLISECONDS);
               }
            }
         }
      }
   }

   @Subscribe
   public void onPacketSendEvent(PacketSendEvent event) {
      if (this.isEnabled()) {
         Packet packet = event.getPacket();
         if (!this.setValue.remove(packet)) {
            if (!(Boolean)this.ignoreKeepAliveSetting.getValue() || !(packet instanceof KeepAliveC2SPacket) && !(packet instanceof CommonPongC2SPacket)) {
               PacketInterceptSettings packetInterceptSettings = (PacketInterceptSettings)this.clientPacketSettings.get(packet.getPacketType());
               boolean flag = packetInterceptSettings != null && (Boolean)packetInterceptSettings.setting.getValue();
               if ((Boolean)this.enableAllClientSetting.getValue() || flag) {
                  String text = "SEND";
                  if (flag && packetInterceptSettings.modeSetting.getValue() != InteractMode.NONE) {
                     text = packetInterceptSettings.modeSetting.getValue() == InteractMode.CANCEL ? "DROP" : "HOLD";
                  }

                  this.packetLogger.writeLogLine(text, this.formatPacketDetail(packet));
               }

               if (flag && packetInterceptSettings.modeSetting.getValue() != InteractMode.NONE) {
                  if (packetInterceptSettings.modeSetting.getValue() == InteractMode.CANCEL) {
                     event.cancel();
                  } else if (packetInterceptSettings.modeSetting.getValue() == InteractMode.DELAY) {
                     event.cancel();
                     int index = (Integer)packetInterceptSettings.delaySetting.getValue();
                     this.scheduledExecutorService.schedule(() -> this.sendAndRecordPacket(packet), (long)index, TimeUnit.MILLISECONDS);
                  }
               }
            }
         }
      }
   }

   private String formatPacketDetail(Packet packet) {
      String text = PacketLogFormatter.formatPacket(packet);
      if (!text.startsWith(packet.getClass().getSimpleName())) {
         return text;
      } else if (packet instanceof ExplosionS2CPacket explosionS2CPacket) {
         Vec3d vec = explosionS2CPacket.center();
         String text2 = explosionS2CPacket.playerKnockback().map(DebugModule::formatVec3d).orElse("");
         return String.format(
            Locale.ROOT,
            "%-22s pos=(%.2f, %.2f, %.2f) radius=%.2f blocks=%d%s",
            "Explode",
            vec.x,
            vec.y,
            vec.z,
            explosionS2CPacket.radius(),
            explosionS2CPacket.blockCount(),
            text2
         );
      } else if (packet instanceof EntityVelocityUpdateS2CPacket entityVelocityUpdateS2CPacket) {
         Vec3d vec2 = entityVelocityUpdateS2CPacket.getVelocity();
         return String.format(
            Locale.ROOT, "%-22s entity=%d motion=(%.3f, %.3f, %.3f)", "EntityMotion", entityVelocityUpdateS2CPacket.getEntityId(), vec2.x, vec2.y, vec2.z
         );
      } else if (packet instanceof PlayerInteractItemC2SPacket playerInteractItemC2SPacket) {
         return String.format(
            Locale.ROOT,
            "%-22s hand=%s seq=%d rot=(%.1f, %.1f)",
            "UseItem",
            playerInteractItemC2SPacket.getHand(),
            playerInteractItemC2SPacket.getSequence(),
            playerInteractItemC2SPacket.getYaw(),
            playerInteractItemC2SPacket.getPitch()
         );
      } else if (packet instanceof PlayerInteractBlockC2SPacket playerInteractBlockC2SPacket) {
         return String.format(
            Locale.ROOT,
            "%-22s hand=%s pos=%s side=%s seq=%d",
            "UseItemOn",
            playerInteractBlockC2SPacket.getHand(),
            playerInteractBlockC2SPacket.getBlockHitResult().getBlockPos().toShortString(),
            playerInteractBlockC2SPacket.getBlockHitResult().getSide(),
            playerInteractBlockC2SPacket.getSequence()
         );
      } else if (packet instanceof PlayerActionC2SPacket playerActionC2SPacket) {
         return String.format(
            Locale.ROOT,
            "%-22s action=%s pos=%s dir=%s seq=%d",
            "PlayerAction",
            playerActionC2SPacket.getAction(),
            playerActionC2SPacket.getPos().toShortString(),
            playerActionC2SPacket.getDirection(),
            playerActionC2SPacket.getSequence()
         );
      } else if (packet instanceof UpdateSelectedSlotC2SPacket updateSelectedSlotC2SPacket) {
         return String.format(Locale.ROOT, "%-22s slot=%d", "SetCarriedItem", updateSelectedSlotC2SPacket.getSelectedSlot());
      } else if (packet instanceof HandSwingC2SPacket handSwingC2SPacket) {
         return String.format(Locale.ROOT, "%-22s hand=%s", "Swing", handSwingC2SPacket.getHand());
      } else if (packet instanceof BlockUpdateS2CPacket blockUpdateS2CPacket) {
         return String.format(
            Locale.ROOT,
            "%-22s pos=%s block=%s",
            "BlockUpdate",
            blockUpdateS2CPacket.getPos().toShortString(),
            blockUpdateS2CPacket.getState().getBlock().getName().getString()
         );
      } else {
         return packet instanceof EntityDamageS2CPacket entityDamageS2CPacket
            ? String.format(Locale.ROOT, "%-22s entity=%d", "DamageEvent", entityDamageS2CPacket.entityId())
            : String.format(Locale.ROOT, "%-22s", packet.getPacketType().id().getPath());
      }
   }

   private static String formatVec3d(Vec3d vec) {
      return String.format(Locale.ROOT, " kb=(%.2f, %.2f, %.2f)", vec.x, vec.y, vec.z);
   }

   private void sendAndRecordPacket(Packet packet) {
      if (mc.getNetworkHandler() != null) {
         this.setValue.add(packet);
         mc.getNetworkHandler().sendPacket(packet);
      }
   }

   private static void applyPacketDelayed(Packet packet) {
      MinecraftClient.getInstance().execute(() -> DebugModule.applyPacket(packet));
   }

   private static void applyPacket(Packet packet) {
      if (mc.getNetworkHandler() != null) {
         try {
            packet.apply(mc.getNetworkHandler());
         } catch (Throwable cause) {
         }
      }
   }

   private boolean clientPacketDelayVisibility(Setting setting, Setting setting2, Integer integer) {
      return this.pageSetting.getValue() == ConfigScope.CLIENT && (Boolean)setting.getValue() && setting.isAvailable() && setting2.getValue() == InteractMode.DELAY;
   }

   private boolean clientPacketModeVisibility(Setting setting, InteractMode interactMode) {
      return this.pageSetting.getValue() == ConfigScope.CLIENT && (Boolean)setting.getValue() && setting.isAvailable();
   }

   private boolean clientPacketToggleVisibility(Boolean value) {
      return this.pageSetting.getValue() == ConfigScope.CLIENT;
   }

   private boolean serverPacketDelayVisibility(Setting setting, Setting setting2, Integer integer) {
      return this.pageSetting.getValue() == ConfigScope.SERVER && (Boolean)setting.getValue() && setting.isAvailable() && setting2.getValue() == InteractMode.DELAY;
   }

   private boolean serverPacketModeVisibility(Setting setting, InteractMode interactMode) {
      return this.pageSetting.getValue() == ConfigScope.SERVER && (Boolean)setting.getValue() && setting.isAvailable();
   }

   private boolean serverPacketToggleVisibility(Boolean value) {
      return this.pageSetting.getValue() == ConfigScope.SERVER;
   }

   private boolean enableAllClientVisibility(Boolean value) {
      return this.pageSetting.getValue() == ConfigScope.CLIENT || this.pageSetting.getValue() == ConfigScope.GENERAL;
   }

   private boolean enableAllServerVisibility(Boolean value) {
      return this.pageSetting.getValue() == ConfigScope.SERVER || this.pageSetting.getValue() == ConfigScope.GENERAL;
   }

   private boolean ignoreKeepAliveVisibility(Boolean value) {
      return this.pageSetting.getValue() == ConfigScope.GENERAL;
   }

   private boolean fileLogVisibility(Boolean value) {
      return this.pageSetting.getValue() == ConfigScope.GENERAL;
   }

   private boolean chatVisibility(Boolean value) {
      return this.pageSetting.getValue() == ConfigScope.GENERAL;
   }

   private static Thread threadFactory(Runnable action) {
      Thread thread = new Thread(action, "PacketDebug-Scheduler");
      thread.setDaemon(true);
      return thread;
   }
}
