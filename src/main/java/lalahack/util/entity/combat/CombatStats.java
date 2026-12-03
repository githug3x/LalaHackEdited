package lalahack.util.entity.combat;

import bichi.event.system.Subscribe;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import lalahack.api.events.lifecycle.ClientTickPostEvent;
import lalahack.api.events.lifecycle.PlayerDeathEvent;
import lalahack.api.events.lifecycle.TotemPopEvent;
import lalahack.api.events.world.PacketInboundEvent;
import lalahack.api.runtime.Globals;
public class CombatStats implements Globals {
   private final Map<String, Integer> mapValue = new ConcurrentHashMap<>();
   private final Map<String, Long> totemTimestampMap = new ConcurrentHashMap<>();
   private final Set<UUID> setValue = ConcurrentHashMap.newKeySet();

   public void registerListeners() {
      Globals.eventBus.register(this);
   }

   public int getKillCount(PlayerEntity player) {
      return this.mapValue.getOrDefault(player.getName().getString(), 0);
   }

   public long getTotemCount(PlayerEntity player) {
      return player == null ? 0L : this.totemTimestampMap.getOrDefault(player.getName().getString(), 0L);
   }

   @Subscribe
   public void onPacketReceiveEvent(PacketInboundEvent event) {
      if (mc.player != null && mc.world != null && event.getPacket() instanceof EntityStatusS2CPacket entityStatusS2CPacket && entityStatusS2CPacket.getStatus() == 35) {
         if (entityStatusS2CPacket.getEntity(mc.world) instanceof PlayerEntity player) {
            this.mapValue.merge(player.getName().getString(), 1, Integer::sum);
            this.totemTimestampMap.put(player.getName().getString(), System.nanoTime() / 1000000L);
            Globals.eventBus.post(new TotemPopEvent(player));
            return;
         }
      }
   }

   @Subscribe
   public void onTickEvent(ClientTickPostEvent event) {
      if (mc.player != null && mc.world != null) {
         HashSet<UUID> set = new HashSet<>();

         for (PlayerEntity player : mc.world.getPlayers()) {
            UUID uuid = player.getUuid();
            set.add(uuid);
            if (!player.isDead()) {
               this.setValue.remove(uuid);
            } else if (this.setValue.add(uuid)) {
               Globals.eventBus.post(new PlayerDeathEvent(player));
               this.mapValue.remove(player.getName().getString());
               this.totemTimestampMap.remove(player.getName().getString());
            }
         }

         this.setValue.retainAll(set);
      } else {
         this.setValue.clear();
      }
   }
}
