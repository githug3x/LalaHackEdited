package lalahack.mod.modules.misc;

import bichi.event.system.Subscribe;
import java.util.List;
import mixin.inventory.AccessorAbstractContainerMenu;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.s2c.play.CloseScreenS2CPacket;
import net.minecraft.network.packet.s2c.play.InventoryS2CPacket;
import net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import lalahack.api.events.lifecycle.ClientTickEvent;
import lalahack.api.events.world.PacketInboundEvent;
import lalahack.api.events.world.PacketSendEvent;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.types.helpers.StopwatchTimer;
import lalahack.util.types.settings.Setting;
public class NoPacketModule extends Module {
   public static NoPacketModule INSTANCE;
   public final Setting<Boolean> s2CCloseScreenSetting = this.addBoolean("S2CCloseScreen", true);
   public final Setting<Boolean> s2CRotateSetting = this.addBoolean("S2CRotate", true);
   public final Setting<Boolean> applyYawSetting = this.addBoolean("ApplyYaw", true);
   public final Setting<Boolean> s2CInventorySetting = this.addBoolean("S2CInventory", false);
   public final Setting<Long> timeoutSetting = this.addNumber("Timeout", 500L, 0L, 1000L, 10L);
   public final Setting<Boolean> autoSyncSetting = this.addBoolean("AutoSync", false);
   public final Setting<Long> delaySetting = this.addNumber("Delay", 2000L, 0L, 5000L, 50L);
   public final Setting<Boolean> antiDecodeKickSetting = this.addBoolean("AntiDecodeKick", true);
   public final Setting<Boolean> decodeLogSetting = this.addBoolean("DecodeLog", true);
   private final StopwatchTimer stopwatch = new StopwatchTimer();
   private final StopwatchTimer delayTimer = new StopwatchTimer();
   private boolean flagValue;

   public NoPacketModule() {
      super("NoPacket", "Blocks selected server packet corrections.", Category.MISC);
      INSTANCE = this;
      this.applyYawSetting.setParent(this.s2CRotateSetting);
      this.timeoutSetting.setParent(this.s2CInventorySetting);
      this.autoSyncSetting.setParent(this.s2CInventorySetting);
      this.delaySetting.setParent(this.autoSyncSetting);
      this.decodeLogSetting.setParent(this.antiDecodeKickSetting);
      this.antiDecodeKickSetting
         .setDescription(
            "\u8de8\u7248\u672c(ViaFabricPlus)\u65f6\u4e22\u5f03\u65e0\u6cd5\u89e3\u6790\u7684\u670d\u52a1\u7aef\u6570\u636e\u5305\uff0c\u9632\u6b62 DecoderException \u5bfc\u81f4\u65ad\u5f00\u8fde\u63a5\u3002"
         );
      this.decodeLogSetting.setDescription("\u4e22\u5f03\u6570\u636e\u5305\u65f6\u5728\u63a7\u5236\u53f0\u8f93\u51fa\u539f\u56e0\u3002");
   }

   @Subscribe
   public void onPacketSendEvent(PacketSendEvent event) {
      if (event.getPacket() instanceof ClickSlotC2SPacket && !this.flagValue) {
         this.stopwatch.reset();
         this.delayTimer.reset();
      }
   }

   @Subscribe
   public void onPacketReceiveEvent(PacketInboundEvent event) {
      if (!isNotInGame()) {
         if ((Boolean)this.s2CCloseScreenSetting.getValue() && event.getPacket() instanceof CloseScreenS2CPacket && this.isGuiSafeToClose()) {
            event.cancel();
         } else if ((Boolean)this.s2CInventorySetting.getValue() && !mc.player.isCreative()) {
            PlayerScreenHandler playerScreenHandler = mc.player.playerScreenHandler;
            if (event.getPacket() instanceof InventoryS2CPacket inventoryS2CPacket) {
               if (inventoryS2CPacket.syncId() != playerScreenHandler.syncId) {
                  return;
               }

               this.syncInventory(playerScreenHandler, inventoryS2CPacket);
               event.cancel();
            } else if (event.getPacket() instanceof ScreenHandlerSlotUpdateS2CPacket screenHandlerSlotUpdateS2CPacket && screenHandlerSlotUpdateS2CPacket.getSyncId() == playerScreenHandler.syncId) {
               event.cancel();
            }
         }
      }
   }

   @Subscribe
   public void onTickEvent(ClientTickEvent event) {
      if (!isNotInGame() && (Boolean)this.s2CInventorySetting.getValue() && (Boolean)this.autoSyncSetting.getValue() && !mc.player.isCreative()) {
         if (this.stopwatch.hasElapsed((Long)this.timeoutSetting.getValue()) && this.delayTimer.hasElapsed((Long)this.delaySetting.getValue())) {
            this.flagValue = true;

            try {
               mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, -1, 0, SlotActionType.PICKUP, mc.player);
            } finally {
               this.flagValue = false;
            }

            this.delayTimer.reset();
         }
      }
   }

   private void syncInventory(ScreenHandler handler, InventoryS2CPacket inventoryS2CPacket) {
      boolean flag = this.stopwatch.hasElapsed((Long)this.timeoutSetting.getValue());
      List list = inventoryS2CPacket.contents();

      for (int i = 0; i < list.size() && i < handler.slots.size(); i++) {
         Slot slot = handler.getSlot(i);
         ItemStack stack = (ItemStack)list.get(i);
         ItemStack stack2 = slot.getStack();
         if (flag || stack2.getItem() == stack.getItem() || stack.isEmpty() && stack2.isStackable()) {
            slot.setStackNoCallbacks(stack);
         }
      }

      if (flag) {
         handler.setCursorStack(inventoryS2CPacket.cursorStack());
         ((AccessorAbstractContainerMenu)handler).lalahack$setStateId(inventoryS2CPacket.revision());
         this.stopwatch.reset();
      }
   }

   private boolean isGuiSafeToClose() {
      return mc.currentScreen == null
         || mc.currentScreen instanceof OptionsScreen
         || mc.currentScreen instanceof ChatScreen
         || mc.currentScreen instanceof InventoryScreen
         || mc.currentScreen instanceof GameMenuScreen;
   }

   public static boolean isS2CRotateEnabled() {
      NoPacketModule noPacketModule = lalahack.LaLaHack.moduleManager == null ? null : (NoPacketModule)lalahack.LaLaHack.moduleManager.getModule(NoPacketModule.class);
      return noPacketModule != null && noPacketModule.isEnabled() && (Boolean)noPacketModule.s2CRotateSetting.getValue();
   }

   public static boolean isApplyYawEnabled() {
      NoPacketModule noPacketModule = lalahack.LaLaHack.moduleManager == null ? null : (NoPacketModule)lalahack.LaLaHack.moduleManager.getModule(NoPacketModule.class);
      return noPacketModule != null && noPacketModule.isEnabled() && (Boolean)noPacketModule.applyYawSetting.getValue();
   }

   public static boolean isAntiDecodeKickEnabled() {
      NoPacketModule noPacketModule = INSTANCE;
      return noPacketModule != null && noPacketModule.isEnabled() && (Boolean)noPacketModule.antiDecodeKickSetting.getValue();
   }

   public static boolean isDecodeLogEnabled() {
      NoPacketModule noPacketModule = INSTANCE;
      return noPacketModule != null && (Boolean)noPacketModule.decodeLogSetting.getValue();
   }
}
