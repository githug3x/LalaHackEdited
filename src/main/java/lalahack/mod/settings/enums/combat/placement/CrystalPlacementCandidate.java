package lalahack.mod.settings.enums.combat.placement;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.util.math.BlockPos;
public class CrystalPlacementCandidate {
   private final BlockPos blockPos;
   private final LivingEntity livingEntity;
   private final float amount;
   private final float placementScore;
   private final boolean flagValue;
   private final boolean faceplaceTarget;
   private final boolean predictedCollision;
   private final boolean collidingPlacement;
   private final boolean withinPlaceRange;
   private final EndCrystalEntity endCrystalEntity;
   private final boolean reusesExistingCrystal;

   public CrystalPlacementCandidate(
      BlockPos IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlll,
      LivingEntity IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIllI,
      float IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIII1,
      float IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIIIl,
      boolean IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll11II,
      boolean IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll11Il,
      boolean IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll11I1,
      boolean IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll11lI,
      boolean IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll11l1,
      EndCrystalEntity IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll111,
      boolean IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll111l
   ) {
      this.blockPos = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlll;
      this.livingEntity = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIllI;
      this.amount = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIII1;
      this.placementScore = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIIIl;
      this.flagValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll11II;
      this.faceplaceTarget = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll11Il;
      this.predictedCollision = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll11I1;
      this.collidingPlacement = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll11lI;
      this.withinPlaceRange = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll11l1;
      this.endCrystalEntity = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll111;
      this.reusesExistingCrystal = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll111l;
   }

   public BlockPos getBlockPos() {
      return this.blockPos;
   }

   public LivingEntity getLivingEntity() {
      return this.livingEntity;
   }

   public float getAmount() {
      return this.amount;
   }

   public float getAmount2() {
      return this.placementScore;
   }

   public boolean isFlagValue() {
      return this.flagValue;
   }

   public boolean isFlagValue2() {
      return this.faceplaceTarget;
   }

   public boolean isFlagValue3() {
      return this.predictedCollision;
   }

   public boolean isFlagValue4() {
      return this.collidingPlacement;
   }

   public boolean isFlagValue5() {
      return this.withinPlaceRange;
   }

   public EndCrystalEntity getEndCrystalEntity() {
      return this.endCrystalEntity;
   }

   public boolean isFlagValue6() {
      return this.reusesExistingCrystal;
   }
}
