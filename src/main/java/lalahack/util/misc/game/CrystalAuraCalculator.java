package lalahack.util.misc.game;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import lalahack.mod.modules.combat.CrystalAuraModule;
import lalahack.mod.render.particles.LhTrailParticle;
import lalahack.util.entity.player.EntityInventorySnapshot;
public class CrystalAuraCalculator {
   private final CrystalAuraModule crystalAuraModule;
   private final List<LhTrailParticle> listValue = new CopyOnWriteArrayList<>();
   private boolean flagValue = false;

   public CrystalAuraCalculator(CrystalAuraModule crystalAuraModule2) {
      this.crystalAuraModule = crystalAuraModule2;
   }

   public void updateTrails() {
      if (!this.flagValue) {
         this.flagValue = true;
         ArrayList<PlayerEntity> list = new ArrayList<>();
         MinecraftClient client = MinecraftClient.getInstance();
         if (client.world != null && client.player != null) {
            for (PlayerEntity player : client.world.getPlayers()) {
               if (player != client.player
                  && player.isAlive()
                  && client.player.squaredDistanceTo(player) <= (Double)this.crystalAuraModule.targetRangeSetting.getValue() * (Double)this.crystalAuraModule.targetRangeSetting.getValue()) {
                  list.add(player);
               }
            }

            if (list.isEmpty()) {
               this.listValue.clear();
               this.flagValue = false;
            } else {
               CompletableFuture.runAsync(() -> this.runTargetCalculation(client, list));
            }
         } else {
            this.flagValue = false;
         }
      }
   }

   public List<LhTrailParticle> getEntityTrails() {
      ArrayList<LhTrailParticle> list = new ArrayList<>();

      for (LhTrailParticle lhTrailParticle : this.listValue) {
         if (lhTrailParticle.getObjectValue() instanceof Entity) {
            list.add(lhTrailParticle);
         }
      }

      return list;
   }

   public List<LhTrailParticle> getBlockTrails() {
      ArrayList<LhTrailParticle> list = new ArrayList<>();

      for (LhTrailParticle lhTrailParticle : this.listValue) {
         if (lhTrailParticle.getObjectValue() instanceof BlockPos) {
            list.add(lhTrailParticle);
         }
      }

      return list;
   }

   public List<LhTrailParticle> getPlaceableTrails() {
      ArrayList<LhTrailParticle> list = new ArrayList<>();

      for (LhTrailParticle lhTrailParticle : this.getBlockTrails()) {
         if (this.crystalAuraModule.canPlaceAt((BlockPos)lhTrailParticle.getObjectValue())) {
            list.add(lhTrailParticle);
         }
      }

      return list;
   }

   private void runTargetCalculation(MinecraftClient list, List<PlayerEntity> list2) {
      ArrayList<LhTrailParticle> list3 = new ArrayList<>();

      for (Entity entity : list.world
         .getEntitiesByClass(EndCrystalEntity.class, list.player.getBoundingBox().expand((Double)this.crystalAuraModule.breakRangeSetting.getValue()), Entity::isAlive)) {
         if (!this.crystalAuraModule.ignoredEntitySet.containsEntity(entity.getId())) {
            float value = EntityInventorySnapshot.calcExplosionDamageFor(list.world, list.player, entity.getEntityPos(), Set.of(), false);
            if (!((double)value > (Double)this.crystalAuraModule.maxSelfDamageSetting.getValue())) {
               for (PlayerEntity player : list2) {
                  float value2 = EntityInventorySnapshot.calcExplosionDamageFor(list.world, player, entity.getEntityPos(), Set.of(), false);
                  if ((double)value2 >= (Double)this.crystalAuraModule.minDamageSetting.getValue()) {
                     list3.add(new LhTrailParticle(entity, entity.getEntityPos(), player, (double)value2, (double)value));
                  }
               }
            }
         }
      }

      BlockPos pos = list.player.getBlockPos();
      int index = (int)Math.ceil((Double)this.crystalAuraModule.placeRangeSetting.getValue());

      for (int i = -index; i <= index; i++) {
         for (int j = -index; j <= index; j++) {
            for (int k = -index; k <= index; k++) {
               BlockPos pos2 = pos.add(i, j, k);
               if (!(
                     list.player.getEyePos().squaredDistanceTo(Vec3d.ofCenter(pos2))
                        > (Double)this.crystalAuraModule.placeRangeSetting.getValue() * (Double)this.crystalAuraModule.placeRangeSetting.getValue()
                  )
                  && this.crystalAuraModule.canPlaceAt(pos2)) {
                  Vec3d vec = new Vec3d((double)pos2.getX() + 0.5, (double)pos2.getY() + 1.0, (double)pos2.getZ() + 0.5);
                  float value3 = EntityInventorySnapshot.calcExplosionDamageFor(list.world, list.player, vec, Set.of(), false);
                  if (!((double)value3 > (Double)this.crystalAuraModule.maxSelfDamageSetting.getValue())) {
                     for (PlayerEntity player2 : list2) {
                        float value4 = EntityInventorySnapshot.calcExplosionDamageFor(list.world, player2, vec, Set.of(), false);
                        if ((double)value4 >= (Double)this.crystalAuraModule.minDamageSetting.getValue()) {
                           list3.add(new LhTrailParticle(pos2, vec, player2, (double)value4, (double)value3));
                        }
                     }
                  }
               }
            }
         }
      }

      this.listValue.clear();
      this.listValue.addAll(list3);
      this.flagValue = false;
   }
}
