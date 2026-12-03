package lalahack.mod.gui.hud;

import bichi.event.system.Subscribe;
import net.minecraft.network.packet.s2c.common.CustomPayloadS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;
import net.minecraft.network.packet.BrandCustomPayload;
import lalahack.api.events.input.ChatSendEvent;
import lalahack.api.events.input.KeyPressEvent;
import lalahack.api.events.input.MouseButtonEvent;
import lalahack.api.events.lifecycle.ClientTickPostEvent;
import lalahack.api.events.render.Render2DEvent;
import lalahack.api.events.render.Render3DEvent;
import lalahack.api.events.world.PacketInboundEvent;
import lalahack.api.runtime.Globals;
import lalahack.mod.modules.render.AmbienceModule;
import lalahack.mod.settings.enums.ui.Configurable;
public class TpsTracker extends Configurable {
   public static float amount = 20.0F;
   private static long timeValue = 0L;
   private static final float[] floatArray = new float[]{
      0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F
   };
   private static int countValue = 0;

   private static void sampleTps() {
      long now = System.currentTimeMillis();
      if (timeValue != 0L) {
         float value = (float)(now - timeValue) / 1000.0F;
         if (value > 0.1F && value < 5.0F) {
            float value2 = Math.min(20.0F, 20.0F / value);
            floatArray[countValue] = value2;
            countValue = (countValue + 1) % floatArray.length;
            float amount2 = 0.0F;
            int count = 0;

            for (float value3 : floatArray) {
               if (value3 > 0.0F) {
                  amount2 += value3;
                  count++;
               }
            }

            if (count > 0) {
               amount = amount2 / (float)count;
            }
         }
      }

      timeValue = now;
   }

   public void registerListeners() {
      Globals.eventBus.register(this);
   }

   public void unregisterListeners() {
      Globals.eventBus.unregister(this);
   }

   @Subscribe
   public void onClientTickPostEvent(ClientTickPostEvent event) {
      if (!isNotInGame()) {
         lalahack.LaLaHack.moduleManager.tickModules();
      }
   }

   // $VF: Inserted dummy exception handlers to handle obfuscated exceptions
   @Subscribe
   public void onPacketInboundEvent(PacketInboundEvent event) {
      lalahack.LaLaHack.fpsTracker.resetCounter();
      if (event.getPacket() instanceof WorldTimeUpdateS2CPacket worldTimeUpdateS2CPacket) {
         lalahack.LaLaHack.fpsTracker.tickFps();
         sampleTps();
         if (AmbienceModule.INSTANCE != null) {
            AmbienceModule.INSTANCE.onWorldTimeUpdate(worldTimeUpdateS2CPacket);
            if (AmbienceModule.INSTANCE.isCustomTimeEnabled()) {
               event.cancel();
            }
         }
      }

      if (event.getPacket() instanceof CustomPayloadS2CPacket packet) {
         net.minecraft.network.packet.CustomPayload payload;
         try {
            payload = packet.payload();
         } catch (Throwable error) {
            throw new MatchException(error.toString(), error);
         }
         if (payload instanceof BrandCustomPayload brandPayload) {
            String brand;
            try {
               brand = brandPayload.brand();
            } catch (Throwable error) {
               throw new MatchException(error.toString(), error);
            }
            lalahack.LaLaHack.fpsTracker.setLabel(brand);
         }
      }
   }

   @Subscribe
   public void onRender3DEvent(Render3DEvent event) {
      lalahack.LaLaHack.moduleManager.renderModules3D(event);
   }

   @Subscribe
   public void onRender2DEvent(Render2DEvent event) {
      lalahack.LaLaHack.moduleManager.renderModules2D(event);
   }

   @Subscribe
   public void onKeyPressEvent(KeyPressEvent keyPressEvent) {
      lalahack.LaLaHack.moduleManager.handleHoldKeyEvent(keyPressEvent.getCountValue(), keyPressEvent.getCountValue2());
   }

   @Subscribe
   public void onMouseButtonEvent(MouseButtonEvent mouseButtonEvent) {
      lalahack.LaLaHack.moduleManager.handleMouseBindEvent(mouseButtonEvent.getCountValue(), mouseButtonEvent.getCountValue2());
   }

   @Subscribe
   public void onChatSendEvent(ChatSendEvent chatSendEvent) {
      String text = chatSendEvent.getLabel();
      if (text.startsWith(lalahack.LaLaHack.commandManager.getLabel())) {
         chatSendEvent.cancel();
         lalahack.LaLaHack.commandManager.executeCommand(text);
      }
   }
}
