package lalahack.mod.commands.game;

import bichi.event.system.Subscribe;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.Registry;
import net.minecraft.util.math.Vec3d;
import net.minecraft.text.Text;
import net.minecraft.text.Style;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.Registries;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import lalahack.api.events.lifecycle.ClientTickPostEvent;
import lalahack.api.events.render.Render3DEvent;
import lalahack.api.runtime.Globals;
import lalahack.core.render.RenderLayerRegistry;
import lalahack.mod.commands.base.Command;
import lalahack.mod.render.particles.LhBillboardParticle;
import lalahack.mod.settings.enums.general.HoprcStatusEffect;

public final class HoPrcCommand extends Command {
   private static final Identifier identifier = Identifier.of("lalahack", "textures/particles/heart.png");
   private static final Identifier hoprcStatusEffectId = Identifier.of("lalahack", "hoprc");
   private static RegistryEntry registryEntry;
   private static final Random constantValue = new Random();
   private final List<LhBillboardParticle> listValue = new ArrayList<>();
   private boolean flagValue;
   private boolean autoCheckEnabled = true;
   private boolean autoCheckTriggered;
   private int countValue;

   public static void ensureStatusEffectRegistered() {
      if (registryEntry == null) {
         registryEntry = Registry.registerReference(Registries.STATUS_EFFECT, hoprcStatusEffectId, new HoprcStatusEffect());
      }
   }

   public HoPrcCommand() {
      super(new String[]{"hoprc"});
      this.setLabel("Enables or disables the HoPRC effect");
      ensureStatusEffectRegistered();
      Globals.eventBus.register(this);
   }

   @Override
   public void createArgumentBuilder(LiteralArgumentBuilder literalArgumentBuilder) {
      literalArgumentBuilder.then(Command.argument("enabled", BoolArgumentType.bool()).executes(this::executeSetHoprc));
      literalArgumentBuilder.then(Command.literal("check").then(Command.argument("enabled", BoolArgumentType.bool()).executes(this::executeSetAutoCheck)));
   }

   private int setHoprcEnabled(boolean flag) {
      this.applyEnabledState(flag);
      this.saveConfig();
      return this.showError("HoPRC is now %s", new Object[]{flag ? "{green}enabled" : "{red}disabled"});
   }

   private int setAutoCheckEnabled(boolean flag) {
      this.autoCheckEnabled = flag;
      if (!flag) {
         this.autoCheckTriggered = false;
      }

      this.saveConfig();
      return this.showError("HoPRC auto check is now %s", new Object[]{flag ? "{green}enabled" : "{red}disabled"});
   }

   private void applyEnabledState(boolean flag) {
      if (flag && !this.flagValue) {
         this.flagValue = true;
         this.countValue = 0;
         this.listValue.clear();
      } else if (!flag) {
         this.flagValue = false;
         this.autoCheckTriggered = false;
         this.listValue.clear();
         if (!isNotInGame()) {
            mc.player.removeStatusEffect(registryEntry);
         }
      }
   }

   private void saveConfig() {
      if (lalahack.LaLaHack.configManager != null) {
         lalahack.LaLaHack.configManager.saveAllConfigs();
      }
   }

   public void applyRuntimeFlags(boolean flag, boolean flag2) {
      this.autoCheckEnabled = flag2;
      this.applyEnabledState(flag);
   }

   public boolean isFlagValue() {
      return this.flagValue;
   }

   public boolean isFlagValue2() {
      return this.autoCheckEnabled;
   }

   @Subscribe
   public void onTickEvent(ClientTickPostEvent event) {
      if (isNotInGame()) {
         this.listValue.clear();
         this.autoCheckTriggered = false;
      } else {
         if (!this.flagValue && this.autoCheckEnabled) {
            PlayerEntity player = mc.world
               .getEntitiesByClass(PlayerEntity.class, mc.player.getBoundingBox().expand(64.0), HoPrcCommand::isHoprcTargetPlayer)
               .stream()
               .filter(HoPrcCommand::isWithinTriggerRadius)
               .findFirst()
               .orElse(null);
            if (player == null) {
               this.autoCheckTriggered = false;
            } else if (!this.autoCheckTriggered) {
               this.autoCheckTriggered = true;
               this.applyEnabledState(true);
               this.saveConfig();
               mc.player
                  .sendMessage(
                     Text.literal("\u53d1\u73b0\u5c0f\u6da9\u732b\u5a18 Ho\uff0c\u54c7\u54c7\u54c7\uff0c\u53d1\u60c5\u4e86...")
                        .styled(HoPrcCommand::applyMessageStyle),
                     false
                  );
            }
         }

         if (!this.flagValue) {
            this.listValue.clear();
         } else {
            this.countValue++;
            this.applyStatusEffect();
            Iterator iterator = this.listValue.iterator();

            while (iterator.hasNext()) {
               if (((LhBillboardParticle)iterator.next()).tickParticle()) {
                  iterator.remove();
               }
            }

            int index = this.getParticleLifetime();
            int index2 = Math.min(36, 8 + index * 5);
            if (this.countValue % 2 == 0) {
               while (this.listValue.size() < index2) {
                  this.spawnParticle(index);
               }
            }
         }
      }
   }

   @Subscribe
   public void renderParticles(Render3DEvent event) {
      if (this.flagValue && !isNotInGame() && !this.listValue.isEmpty()) {
         Vec3d vec = mc.getEntityRenderDispatcher().camera.getCameraPos();
         BufferBuilder buffer = Tessellator.getInstance().begin(com.mojang.blaze3d.vertex.VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
         Matrix4f matrix = event.getMatrices().peek().getPositionMatrix();
         Vector3f vec2 = this.createVector3f(1.0F, 0.0F);
         Vector3f vec3 = this.createVector3f(0.0F, 1.0F);
         int count = 0;

         for (LhBillboardParticle lhBillboardParticle : this.listValue) {
            if (!(vec.squaredDistanceTo(lhBillboardParticle.ratio, lhBillboardParticle.y, lhBillboardParticle.z) > 4096.0)) {
               Vec3d vec4 = lhBillboardParticle.createVec3d(event.getAmount());
               float value = lhBillboardParticle.amount * (0.85F + 0.15F * MathHelper.sin((double)(((float)this.countValue + event.getAmount()) * 0.15F)));
               int index = Math.round(255.0F * lhBillboardParticle.max(event.getAmount()));
               writeQuadVertex(buffer, matrix, vec4, vec2, vec3, vec, -value, value, 0.0F, 0.0F, index);
               writeQuadVertex(buffer, matrix, vec4, vec2, vec3, vec, value, value, 1.0F, 0.0F, index);
               writeQuadVertex(buffer, matrix, vec4, vec2, vec3, vec, value, -value, 1.0F, 1.0F, index);
               writeQuadVertex(buffer, matrix, vec4, vec2, vec3, vec, -value, -value, 0.0F, 1.0F, index);
               count++;
            }
         }

         if (count > 0) {
            RenderLayerRegistry.getParticleRenderLayer(identifier).draw(buffer.end());
         }
      }
   }

   private void applyStatusEffect() {
      StatusEffectInstance statusEffectInstance = mc.player.getStatusEffect(registryEntry);
      if (statusEffectInstance == null || statusEffectInstance.getAmplifier() != 2 || !statusEffectInstance.isInfinite()) {
         mc.player.addStatusEffect(new StatusEffectInstance(registryEntry, -1, 2, false, true, true));
      }
   }

   private void spawnParticle(int index) {
      double value = constantValue.nextDouble() * 3.141592653589793 * 2.0;
      double value2 = 0.2 + constantValue.nextDouble() * 0.55;
      this.listValue
         .add(
            new LhBillboardParticle(
               mc.player.getX() + Math.cos(value) * value2,
               mc.player.getY() + 0.15 + constantValue.nextDouble() * 1.15,
               mc.player.getZ() + Math.sin(value) * value2,
               (constantValue.nextDouble() - 0.5) * 0.008,
               0.018 + (double)index * 0.004 + constantValue.nextDouble() * 0.018,
               (constantValue.nextDouble() - 0.5) * 0.008,
               28 + constantValue.nextInt(22),
               0.075F + (float)index * 0.012F
            )
         );
   }

   private int getParticleLifetime() {
      return 3;
   }

   private Vector3f createVector3f(float value, float value2) {
      return new Vector3f(value, value2, 0.0F).rotate(new Quaternionf(mc.gameRenderer.getCamera().getRotation()));
   }

   private static void writeQuadVertex(
      BufferBuilder buffer, Matrix4f matrix, Vec3d vec, Vector3f vec2, Vector3f vec3, Vec3d vec4, float value, float value2, float value3, float value4, int index
   ) {
      float value5 = (float)(vec.x - vec4.x) + vec2.x() * value + vec3.x() * value2;
      float value6 = (float)(vec.y - vec4.y) + vec2.y() * value + vec3.y() * value2;
      float value7 = (float)(vec.z - vec4.z) + vec2.z() * value + vec3.z() * value2;
      buffer.vertex(matrix, value5, value6, value7).texture(value3, value4).color(255, 110, 170, index);
   }

   private static Style applyMessageStyle(Style style) {
      return style.withColor(16738740);
   }

   private static boolean isWithinTriggerRadius(PlayerEntity player) {
      return mc.player.squaredDistanceTo(player) <= 4096.0;
   }

   private static boolean isHoprcTargetPlayer(PlayerEntity player) {
      return player != mc.player && player.isAlive() && "HoPRCandCHI".equals(player.getGameProfile().name());
   }

   private int executeSetAutoCheck(CommandContext context) throws CommandSyntaxException {
      return this.setAutoCheckEnabled(BoolArgumentType.getBool(context, "enabled"));
   }

   private int executeSetHoprc(CommandContext context) throws CommandSyntaxException {
      return this.setHoprcEnabled(BoolArgumentType.getBool(context, "enabled"));
   }
}
