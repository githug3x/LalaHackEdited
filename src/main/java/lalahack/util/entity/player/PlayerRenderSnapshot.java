package lalahack.util.entity.player;

import com.mojang.authlib.GameProfile;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.EntityPose;
public class PlayerRenderSnapshot {
   public final GameProfile gameProfile;
   public final double ratio;
   public final double posY;
   public final double posZ;
   public final float amount;
   public final float pitch;
   public final float headYaw;
   public final float bodyYawDegrees;
   public final EntityPose entityPose;
   public final boolean flagValue;
   public final boolean sprinting;
   public final boolean onGround;
   public final ItemStack stack;
   public final ItemStack offHandStack;

   private PlayerRenderSnapshot(
      GameProfile IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllI1I,
      double IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllllIl,
      double IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllllI1,
      double IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllllII,
      float IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1lII,
      float IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1l1I,
      float IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1lI1,
      float IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1ll1,
      EntityPose IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1lIl,
      boolean IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIIl1,
      boolean IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllI1l,
      boolean IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIIll,
      ItemStack IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1l1l,
      ItemStack IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1lll
   ) {
      this.gameProfile = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllI1I;
      this.ratio = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllllIl;
      this.posY = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllllI1;
      this.posZ = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllllII;
      this.amount = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1lII;
      this.pitch = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1l1I;
      this.headYaw = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1lI1;
      this.bodyYawDegrees = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1ll1;
      this.entityPose = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1lIl;
      this.flagValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIIl1;
      this.sprinting = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllI1l;
      this.onGround = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIIll;
      this.stack = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1l1l;
      this.offHandStack = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1lll;
   }

   public static PlayerRenderSnapshot createPlayerRenderSnapshot(PlayerEntity player) {
      return new PlayerRenderSnapshot(
         player.getGameProfile(),
         player.getX(),
         player.getY(),
         player.getZ(),
         player.getYaw(),
         player.getPitch(),
         player.getHeadYaw(),
         player.bodyYaw,
         player.getPose(),
         player.isSneaking(),
         player.isSprinting(),
         player.isOnGround(),
         player.getMainHandStack().copy(),
         player.getOffHandStack().copy()
      );
   }

   public GameProfile getGameProfile() {
      return this.gameProfile;
   }

   public double getRatio() {
      return this.ratio;
   }

   public double getRatio2() {
      return this.posY;
   }

   public double getRatio3() {
      return this.posZ;
   }

   public float getAmount() {
      return this.amount;
   }

   public float getAmount2() {
      return this.pitch;
   }

   public float getAmount3() {
      return this.headYaw;
   }

   public float getAmount4() {
      return this.bodyYawDegrees;
   }

   public EntityPose getEntityPose() {
      return this.entityPose;
   }

   public boolean isFlagValue() {
      return this.flagValue;
   }

   public boolean isFlagValue2() {
      return this.sprinting;
   }

   public boolean isFlagValue3() {
      return this.onGround;
   }

   public ItemStack getStack() {
      return this.stack;
   }

   public ItemStack getStack2() {
      return this.offHandStack;
   }
}
