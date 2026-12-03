package lalahack.mod.modules.misc;

import bichi.event.system.Subscribe;
import io.github.humbleui.skija.Font;
import java.awt.Color;
import java.text.DecimalFormat;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.util.Window;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.util.Formatting;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.text.Text;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.util.Identifier;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.MathHelper;
import net.minecraft.text.MutableText;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.component.DataComponentTypes;
import lalahack.api.events.lifecycle.EntityAddEvent;
import lalahack.api.events.lifecycle.PlayerDeathEvent;
import lalahack.api.events.lifecycle.TotemPopEvent;
import lalahack.api.events.render.Render2DEvent;
import lalahack.api.events.world.EntityRemoveEvent;
import lalahack.api.events.world.PacketInboundEvent;
import lalahack.api.network.HashedMessageKey;
import lalahack.mod.gui.render.RoundedBlurRenderer;
import lalahack.mod.gui.render.RoundedRectRenderer;
import lalahack.mod.gui.render.SkiaGlowRenderer;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.network.ProtocolStyle2;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.domain.ui.ChatUtil;
import lalahack.util.gui.FontCache;
import lalahack.util.gui.FontRendererUtil;
import lalahack.util.misc.render.SkiaAvailabilityChecker;
import lalahack.util.types.helpers.StopwatchTimer;
import lalahack.util.types.settings.Setting;
public class TipsModule extends Module {
   private static final Identifier identifier = Identifier.of("lalahack", "textures/healthwarn/warning.png");
   private static final int countValue = new Color(255, 30, 30).getRGB();
   private static final SoundEvent constantValue = SoundEvent.of(Identifier.of("lalahack", "armorwarn"));
   private static final EquipmentSlot[] equipmentSlotArray = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
   public static TipsModule INSTANCE;
   public final Setting<Boolean> animationSetting = this.addBoolean("Animation", true);
   public final Setting<Boolean> visualRangeSetting = this.addBoolean("VisualRange", false);
   public final Setting<Boolean> friendsSetting = this.addBoolean("Friends", false);
   public final Setting<Boolean> popCounterSetting = this.addBoolean("PopCounter", true);
   public final Setting<Boolean> deathCoordsSetting = this.addBoolean("DeathCoords", true);
   public final Setting<Boolean> serverLagSetting = this.addBoolean("ServerLag", true);
   public final Setting<Boolean> lagBackSetting = this.addBoolean("LagBack", true);
   public final Setting<Boolean> potionSetting = this.addBoolean("Potion", true);
   public final Setting<ProtocolStyle2> potionStyle;
   public final Setting<Boolean> potionBlur;
   public final Setting<Double> potionRadius;
   public final Setting<Integer> potionBgAlpha;
   public final Setting<Color> starColor;
   public final Setting<Double> fillTime;
   public final Setting<Boolean> resistanceLevelCheck;
   public final Setting<Double> yOffset;
   public final Setting<Boolean> healthWarn;
   public final Setting<Double> minHealth;
   public final Setting<Double> xPos;
   public final Setting<Double> yPos;
   public final Setting<Boolean> hWPlaySound;
   public final Setting<Boolean> blinkEffect;
   public final Setting<Boolean> showHealthText;
   public final Setting<Boolean> shadowText;
   public final Setting<Double> iconSize;
   public final Setting<Boolean> armorWarn;
   public final Setting<Double> armorThreshold;
   public final Setting<Boolean> armorSound;
   public final Setting<Double> soundStrength;
   public final Setting<Double> textOffset;
   public final Setting<Boolean> armorFade;
   public final Setting<Double> fadeSpeed;
   private final DecimalFormat decimalFormat;
   private final StopwatchTimer stopwatch;
   private final StopwatchTimer lagBackStopwatch;
   private final StopwatchTimer armorWarnStopwatch;
   private int resistanceLevel;
   private long timeValue;
   private boolean flagValue;
   private float amount;
   private float resistanceTextX;
   private int currentResistance;
   private int previousResistance;
   private float resistanceRollProgress;
   private float armorWarningFade;
   private long lastFrameTime;

   public TipsModule() {
      super("Tips", "Shows visual-range, combat, potion, and connection tips with smooth animations.", Category.MISC);
      this.potionStyle = this.addEnum("PotionStyle", ProtocolStyle2.MODERN);
      this.potionBlur = this.addBoolean("PotionBlur", true);
      this.potionRadius = this.addNumber("PotionRadius", 5.0, 0.0, 16.0, 0.5);
      this.potionBgAlpha = this.addNumber("PotionBgAlpha", 120, 0, 255);
      this.starColor = this.addColor("StarColor", 85, 255, 231, 255);
      this.fillTime = this.addNumber("FillTime", 20.0, 1.0, 60.0, 1.0);
      this.resistanceLevelCheck = this.addBoolean("ResistanceLevelCheck", true);
      this.yOffset = this.addNumber("YOffset", -113.0, -200.0, 200.0, 1.0);
      this.healthWarn = this.addBoolean("HealthWarn", true);
      this.minHealth = this.addNumber("MinHealth", 6.0, 0.0, 20.0, 1.0);
      this.xPos = this.addNumber("XPos", 469.0, 0.0, 1000.0, 1.0);
      this.yPos = this.addNumber("YPos", 378.0, 0.0, 1000.0, 1.0);
      this.hWPlaySound = this.addBoolean("HWPlaySound", false);
      this.blinkEffect = this.addBoolean("BlinkEffect", true);
      this.showHealthText = this.addBoolean("ShowHealthText", true);
      this.shadowText = this.addBoolean("ShadowText", true);
      this.iconSize = this.addNumber("IconSize", 32.0, 16.0, 64.0, 1.0);
      this.armorWarn = this.addBoolean("ArmorWarn", true);
      this.armorThreshold = this.addNumber("ArmorThreshold", 20.0, 1.0, 100.0, 1.0);
      this.armorSound = this.addBoolean("ArmorSound", false);
      this.soundStrength = this.addNumber("SoundStrength", 1.0, 0.1, 2.0, 0.1);
      this.textOffset = this.addNumber("TextOffset", -122.0, -200.0, 200.0, 1.0);
      this.armorFade = this.addBoolean("ArmorFade", true);
      this.fadeSpeed = this.addNumber("FadeSpeed", 8.0, 1.0, 20.0, 0.5);
      this.decimalFormat = new DecimalFormat("0.0");
      this.stopwatch = new StopwatchTimer();
      this.lagBackStopwatch = new StopwatchTimer();
      this.armorWarnStopwatch = new StopwatchTimer();
      this.amount = -1.0F;
      this.resistanceTextX = -1.0F;
      this.currentResistance = -1;
      this.previousResistance = -1;
      this.resistanceRollProgress = 1.0F;
      this.armorWarningFade = 0.0F;
      this.lastFrameTime = System.currentTimeMillis();
      INSTANCE = this;
      this.friendsSetting.setParent(this.visualRangeSetting);
      this.resistanceLevelCheck.setParent(this.potionSetting);
      this.yOffset.setParent(this.potionSetting);
      this.potionStyle.setVisibility(this::potionStyleVisibility);
      this.potionBlur.setVisibility(this::potionBlurVisibility);
      this.potionRadius.setVisibility(this::potionRadiusVisibility);
      this.potionBgAlpha.setVisibility(this::potionBackgroundVisibility);
      this.starColor.setVisibility(this::starColorVisibility);
      this.fillTime.setVisibility(this::fillTimeVisibility);
      this.minHealth.setParent(this.healthWarn);
      this.xPos.setParent(this.healthWarn);
      this.yPos.setParent(this.healthWarn);
      this.hWPlaySound.setParent(this.healthWarn);
      this.blinkEffect.setParent(this.healthWarn);
      this.showHealthText.setParent(this.healthWarn);
      this.shadowText.setParent(this.healthWarn);
      this.iconSize.setParent(this.healthWarn);
      this.armorThreshold.setParent(this.armorWarn);
      this.armorSound.setParent(this.armorWarn);
      this.soundStrength.setParent(this.armorSound);
      this.textOffset.setParent(this.armorWarn);
      this.armorFade.setParent(this.armorWarn);
      this.fadeSpeed.setParent(this.armorFade);
      this.stopwatch.reset();
      this.lagBackStopwatch.reset();
      this.armorWarnStopwatch.reset();
   }

   @Override
   public void onDisable() {
      this.flagValue = false;
      this.resistanceTextX = -1.0F;
      this.resistanceRollProgress = 1.0F;
      this.armorWarningFade = 0.0F;
      this.amount = -1.0F;
   }

   @Override
   public void onTick() {
      if (!isNotInGame()) {
         if ((Boolean)this.potionSetting.getValue()) {
            int index = this.countSplashPotionsOf(StatusEffects.RESISTANCE);
            if (this.currentResistance == -1) {
               this.currentResistance = index;
               this.previousResistance = index;
            } else if (index != this.currentResistance) {
               if (index < this.currentResistance) {
                  this.previousResistance = this.currentResistance;
                  this.resistanceRollProgress = 0.0F;
               } else {
                  this.previousResistance = index;
                  this.resistanceRollProgress = 1.0F;
               }

               this.currentResistance = index;
            }

            this.resistanceLevel = index;
         }

         boolean flag = this.hasLowDurabilityArmor();
         if ((Boolean)this.armorWarn.getValue() && (Boolean)this.armorSound.getValue() && flag && (!this.flagValue || this.armorWarnStopwatch.hasElapsed(12000L))) {
            this.playAlertSound();
            this.armorWarnStopwatch.reset();
         }

         this.flagValue = flag;
         if ((Boolean)this.healthWarn.getValue()) {
            float value = mc.player.getHealth() + mc.player.getAbsorptionAmount();
            if (value <= ((Double)this.minHealth.getValue()).floatValue() && (Boolean)this.hWPlaySound.getValue()) {
               long now = System.currentTimeMillis();
               if (now - this.timeValue > 1000L) {
                  mc.world.playSoundFromEntityClient(mc.player, SoundEvents.ENTITY_PLAYER_HURT, SoundCategory.PLAYERS, 1.0F, 1.0F);
                  this.timeValue = now;
               }
            }
         }
      }
   }

   @Subscribe
   public void onPacketInboundEvent(PacketInboundEvent event) {
      this.stopwatch.reset();
      if (event.getPacket() instanceof PlayerPositionLookS2CPacket) {
         this.lagBackStopwatch.reset();
      }
   }

   @Subscribe
   public void onEntityAddEvent(EntityAddEvent entityAddEvent) {
      if ((Boolean)this.visualRangeSetting.getValue() && entityAddEvent.getEntity2() instanceof PlayerEntity player2 && player2 != mc.player && player2.getDisplayName() != null) {
         boolean flag = lalahack.LaLaHack.friendManager != null && lalahack.LaLaHack.friendManager.isFriendByName(player2.getDisplayName().getString());
         if (!flag || (Boolean)this.friendsSetting.getValue()) {
            this.sendMessage(
               Text.empty()
                  .append(Text.literal(player2.getDisplayName().getString()).formatted(flag ? Formatting.AQUA : Formatting.WHITE))
                  .append(Text.literal(" entered your visual range.").formatted(Formatting.WHITE)),
               player2.getId() + 777
            );
            this.playPopSound();
         }
      }
   }

   @Subscribe
   public void onEntityRemoveEvent(EntityRemoveEvent event) {
      if ((Boolean)this.visualRangeSetting.getValue() && event.getEntity2() instanceof PlayerEntity player3 && player3 != mc.player && player3.getDisplayName() != null) {
         boolean flag = lalahack.LaLaHack.friendManager != null && lalahack.LaLaHack.friendManager.isFriendByName(player3.getDisplayName().getString());
         if (!flag || (Boolean)this.friendsSetting.getValue()) {
            this.sendMessage(
               Text.empty()
                  .append(Text.literal(player3.getDisplayName().getString()).formatted(flag ? Formatting.AQUA : Formatting.WHITE))
                  .append(Text.literal(" left your visual range.").formatted(Formatting.WHITE)),
               player3.getId() + 777
            );
            this.playPopSound();
         }
      }
   }

   @Subscribe
   public void onPlayerDeathEvent(PlayerDeathEvent playerDeathEvent) {
      if (playerDeathEvent.getLivingEntity() instanceof PlayerEntity player) {
         if ((Boolean)this.popCounterSetting.getValue()) {
            int index = lalahack.LaLaHack.combatStats == null ? 0 : lalahack.LaLaHack.combatStats.getKillCount(player);
            this.sendMessage(this.formatDeathMessage(player, index), player.getId());
         }

         if ((Boolean)this.deathCoordsSetting.getValue() && player == mc.player) {
            int index2 = player.getBlockX();
            int index3 = player.getBlockZ();
            int index4 = player.getBlockY();
            int index5 = index2;
            this.sendMessage(
               Text.literal("You died at " + index5 + ", " + index4 + ", " + index3).formatted(Formatting.DARK_RED),
               ThreadLocalRandom.current().nextInt()
            );
         }
      }
   }

   @Subscribe
   public void onTotemPopEvent(TotemPopEvent totemPopEvent) {
      if ((Boolean)this.popCounterSetting.getValue()) {
         PlayerEntity player = totemPopEvent.getPlayer2();
         int index = lalahack.LaLaHack.combatStats == null ? 1 : lalahack.LaLaHack.combatStats.getKillCount(player);
         this.sendMessage(this.formatPopMessage(player, index), player.getId());
      }
   }

   @Override
   public void onRender2D(Render2DEvent now) {
      if (!isNotInGame()) {
         long now2 = System.currentTimeMillis();
         float value = Math.min(0.1F, Math.max(0.001F, (float)(now2 - this.lastFrameTime) / 1000.0F));
         this.lastFrameTime = now2;
         DrawContext context = now.getContext();
         int index = mc.getWindow().getScaledWidth();
         int index2 = mc.getWindow().getScaledHeight();
         if ((Boolean)this.serverLagSetting.getValue() && this.stopwatch.hasElapsed(1000L)) {
            String text = "Server not responding (" + this.decimalFormat.format((double)this.stopwatch.toMillis() / 1000.0) + "s)";
            context.drawText(mc.textRenderer, text, index / 2 - mc.textRenderer.getWidth(text) / 2, 19, countValue, true);
         }

         if ((Boolean)this.lagBackSetting.getValue() && !this.lagBackStopwatch.hasElapsed(1000L)) {
            String text2 = "Lagback (" + this.decimalFormat.format((double)(1500L - this.lagBackStopwatch.toMillis()) / 1000.0) + "s)";
            context.drawText(mc.textRenderer, text2, index / 2 - mc.textRenderer.getWidth(text2) / 2, 28, countValue, true);
         }

         if ((Boolean)this.potionSetting.getValue()) {
            this.renderPotionStatus(context, index, index2, value);
         }

         this.renderArmorWarning(context, index, index2, value);
         if ((Boolean)this.healthWarn.getValue()) {
            float value2 = mc.player.getHealth() + mc.player.getAbsorptionAmount();
            if (value2 <= ((Double)this.minHealth.getValue()).floatValue()) {
               this.drawEffectIcon(context, ((Double)this.xPos.getValue()).intValue(), ((Double)this.yPos.getValue()).intValue(), value2);
            }
         }
      }
   }

   private void renderPotionStatus(DrawContext context, int index, int index2, float value) {
      int index3 = index2 / 2 + 9 - ((Double)this.yOffset.getValue()).intValue();
      if (this.potionStyle.getValue() == ProtocolStyle2.MODERN && SkiaAvailabilityChecker.isAvailable()) {
         this.drawPotionStatusSkia(context, index, (float)index3, value);
      } else if (!(Boolean)this.animationSetting.getValue()) {
         MutableText message = this.buildPotionStatusText();
         context.drawText(mc.textRenderer, message, index / 2 - mc.textRenderer.getWidth(message) / 2, index3, -1, true);
      } else {
         if (this.resistanceRollProgress < 1.0F) {
            this.resistanceRollProgress = Math.min(1.0F, this.resistanceRollProgress + value * 6.0F);
         }

         String text = Integer.toString(this.resistanceLevel);
         int index4 = this.resistanceLevel > 0 ? mc.textRenderer.getWidth(text) : 0;
         MutableText message2 = this.buildResistanceText(this.resistanceLevel > 0);
         int index5 = message2 != null ? mc.textRenderer.getWidth(message2) : 0;
         if (index4 != 0 || index5 != 0) {
            float value2;
            if (index4 > 0 && index5 > 0) {
               value2 = (float)index / 2.0F - (float)(index4 + index5) / 2.0F;
            } else if (index4 > 0) {
               value2 = (float)index / 2.0F - (float)index4 / 2.0F;
            } else {
               value2 = (float)index / 2.0F - (float)index5 / 2.0F;
            }

            if (this.resistanceTextX < 0.0F) {
               this.resistanceTextX = value2;
            } else {
               this.resistanceTextX = lerpFloat(this.resistanceTextX, value2, Math.min(1.0F, value * 12.0F));
            }

            if (this.resistanceLevel > 0) {
               int count = 16777045;
               if (this.resistanceRollProgress < 1.0F && this.previousResistance > 0) {
                  float value3 = (float)index3 + this.resistanceRollProgress * 7.0F;
                  int index6 = Math.round(255.0F * (1.0F - this.resistanceRollProgress));
                  context.drawText(mc.textRenderer, Integer.toString(this.previousResistance), (int)this.resistanceTextX, (int)value3, applyAlpha(count, index6), true);
                  float value4 = (float)index3 - (1.0F - this.resistanceRollProgress) * 7.0F;
                  int index7 = Math.round(255.0F * this.resistanceRollProgress);
                  context.drawText(mc.textRenderer, text, (int)this.resistanceTextX, (int)value4, applyAlpha(count, index7), true);
               } else {
                  context.drawText(mc.textRenderer, text, (int)this.resistanceTextX, index3, applyAlpha(count, 255), true);
               }
            }

            if (message2 != null) {
               float value5 = index4 > 0 ? this.resistanceTextX + (float)index4 : this.resistanceTextX;
               context.drawText(mc.textRenderer, message2, (int)value5, index3, -1, true);
            }
         }
      }
   }

   private void renderArmorWarning(DrawContext context, int index, int index2, float value) {
      boolean flag = (Boolean)this.armorWarn.getValue() && this.hasLowDurabilityArmor();
      if ((Boolean)this.animationSetting.getValue() && (Boolean)this.armorFade.getValue()) {
         float value2 = ((Double)this.fadeSpeed.getValue()).floatValue();
         if (flag) {
            this.armorWarningFade = Math.min(1.0F, this.armorWarningFade + value * value2);
         } else {
            this.armorWarningFade = Math.max(0.0F, this.armorWarningFade - value * value2);
         }
      } else {
         this.armorWarningFade = flag ? 1.0F : 0.0F;
      }

      if (this.armorWarningFade > 0.001F) {
         String text = "Warning: Armor Durability Low!";
         float value3 = (float)FontRendererUtil.getWidth(text);
         float value4 = ((float)index - value3) / 2.0F;
         float value5 = (float)index2 - 55.0F + ((Double)this.textOffset.getValue()).floatValue();
         float value6 = this.animationSetting.getValue() ? (1.0F - this.armorWarningFade) * -24.0F : 0.0F;
         float value7 = value4 + value6;
         int index3 = Math.round(255.0F * this.armorWarningFade);
         int index4 = applyAlpha(countValue, index3);
         FontRendererUtil.drawText(context, text, (double)value7, (double)value5, index4, true);
      }
   }

   private void drawPotionStatusSkia(DrawContext context, int index, float value, float value2) {

      try {
         Window window = mc.getWindow();
         float value3 = (float)window.getFramebufferWidth() / (float)window.getScaledWidth();
         if (value3 <= 0.0F) {
            return;
         }

         float value4 = 1.0F / value3;
         Font font = FontCache.getFont(value3);
         int index2 = this.resistanceLevel;
         StatusEffectInstance statusEffectInstance = mc.player.getStatusEffect(StatusEffects.RESISTANCE);
         int index3 = statusEffectInstance == null || this.resistanceLevelCheck.getValue() && statusEffectInstance.getAmplifier() <= 0 ? -1 : statusEffectInstance.getDuration() / 20 + 1;
         if (index2 <= 0 && index3 < 0) {
            this.amount = -1.0F;
            return;
         }

         float amount5 = 0.0F;
         if (statusEffectInstance != null) {
            amount5 = Math.min(1.0F, (float)statusEffectInstance.getDuration() / 20.0F / ((Double)this.fillTime.getValue()).floatValue());
         }

         this.amount = this.amount < 0.0F ? 0.0F : this.amount + (amount5 - this.amount) * Math.min(1.0F, value2 * 8.0F);
         String text = Integer.toString(index2);
         String text2 = index3 >= 0 ? index3 + "s" : "--";
         float value5 = (float)FontRendererUtil.getFontHeight();
         float amount6 = 3.0F;
         float value6 = value5 * 2.0F + 6.0F;
         float value7 = value5 * 1.05F;
         float amount7 = 4.0F;
         float amount8 = 4.0F;
         float value8 = font.measureTextWidth(text) * value4;
         float value9 = font.measureTextWidth(text2) * value4;
         float value10 = amount7 + value7 * 2.0F + amount8 + Math.max(value8, value9) + 8.0F;
         float value11 = (float)index / 2.0F - value10 / 2.0F;
         float value12 = value - value6 / 2.0F;
         int index4 = ((Color)this.starColor.getValue()).getRGB();
         int index5 = applyAlpha(index4, 70);
         int count = -11184641;
         int index6 = MathHelper.clamp((Integer)this.potionBgAlpha.getValue(), 0, 255) << 24;
         float value13 = ((Double)this.potionRadius.getValue()).floatValue();
         if ((Boolean)this.potionBlur.getValue()) {
            RoundedBlurRenderer.drawRoundedBlurPanel(context, 6, value11, value12, value10, value6, value13, value13, value13, value13, index6);
         } else {
            RoundedRectRenderer.drawRoundedRectCorners(context, value11, value12, value10, value6, value13, value13, value13, value13, index6);
         }

         float value14 = value11 + amount7 + value7;
         float value15 = value12 + value6 / 2.0F;
         SkiaGlowRenderer.drawGlowStar(context, value14, value15, value7, this.amount, index4, index5, index4, 2.5F, 0.8F, value3);
         float value16 = value11 + amount7 + value7 * 2.0F + amount8;
         float value17 = (value6 - 6.0F) / 2.0F;
         float value18 = value12 + amount6;
         float value19 = value18 + value17;
         float value20 = lalahack.LaLaHack.fontManager != null ? lalahack.LaLaHack.fontManager.getFontOffset() : 0.0F;
         SkiaGlowRenderer.drawGlowText(
            context, text, value16, SkiaGlowRenderer.calcCenteredBaseline(font, value3, value18, value17, value20), this.getBrighterStarColor(), this.getBrighterStarColor(), 2.5F, 0.9F, value3
         );
         SkiaGlowRenderer.drawGlowText(context, text2, value16, SkiaGlowRenderer.calcCenteredBaseline(font, value3, value19, value17, value20), count, count, 2.5F, 0.7F, value3);
      } catch (Throwable cause) {
         if (lalahack.LaLaHack.LOGGER != null) {
            lalahack.LaLaHack.LOGGER.debug("Tips modern potion render failed", cause);
         }
      }
   }

   private int getBrighterStarColor() {
      Color color = (Color)this.starColor.getValue();
      int index = Math.min(255, color.getRed() + 64);
      int index2 = Math.min(255, color.getGreen() + 64);
      int index3 = Math.min(255, color.getBlue() + 64);
      return color.getAlpha() << 24 | index << 16 | index2 << 8 | index3;
   }

   private MutableText buildResistanceText(boolean flag) {
      MutableText message = Text.empty();
      boolean flag2 = false;
      StatusEffectInstance statusEffectInstance = mc.player.getStatusEffect(StatusEffects.RESISTANCE);
      if (statusEffectInstance != null && (!(Boolean)this.resistanceLevelCheck.getValue() || statusEffectInstance.getAmplifier() > 0)) {
         if (flag) {
            message.append(" ");
         }

         message.append(Text.literal(Integer.toString(statusEffectInstance.getDuration() / 20 + 1)).formatted(Formatting.BLUE));
         flag2 = true;
      }

      StatusEffectInstance statusEffectInstance2 = mc.player.getStatusEffect(StatusEffects.STRENGTH);
      if (statusEffectInstance2 != null) {
         if (flag || flag2) {
            message.append(" ");
         }

         message.append(Text.literal(Integer.toString(statusEffectInstance2.getDuration() / 20 + 1)).formatted(Formatting.DARK_RED));
         flag2 = true;
      }

      StatusEffectInstance statusEffectInstance3 = mc.player.getStatusEffect(StatusEffects.SPEED);
      if (statusEffectInstance3 != null) {
         if (flag || flag2) {
            message.append(" ");
         }

         message.append(Text.literal(Integer.toString(statusEffectInstance3.getDuration() / 20 + 1)).formatted(Formatting.AQUA));
         flag2 = true;
      }

      return flag2 ? message : null;
   }

   private boolean hasLowDurabilityArmor() {
      if (mc.player == null) {
         return false;
      } else {
         for (EquipmentSlot slotType : equipmentSlotArray) {
            ItemStack stack = mc.player.getEquippedStack(slotType);
            if (!stack.isEmpty() && stack.isDamageable()) {
               int index = stack.getMaxDamage();
               int index2 = stack.getDamage();
               int index3 = Math.round((float)(index - index2) * 100.0F / (float)index);
               if (index3 <= ((Double)this.armorThreshold.getValue()).intValue()) {
                  return true;
               }
            }
         }

         return false;
      }
   }

   private void playAlertSound() {
      try {
         float value = ((Double)this.soundStrength.getValue()).floatValue();
         mc.getSoundManager().play(PositionedSoundInstance.ui(constantValue, 1.0F, value));
      } catch (Exception cause) {
      }
   }

   private MutableText buildPotionStatusText() {
      MutableText message = Text.empty();
      boolean flag = false;
      if (this.resistanceLevel > 0) {
         message.append(Text.literal(Integer.toString(this.resistanceLevel)).formatted(Formatting.YELLOW));
         flag = true;
      }

      StatusEffectInstance statusEffectInstance = mc.player.getStatusEffect(StatusEffects.RESISTANCE);
      if (statusEffectInstance != null && (!(Boolean)this.resistanceLevelCheck.getValue() || statusEffectInstance.getAmplifier() > 0)) {
         if (flag) {
            message.append(" ");
         }

         message.append(Text.literal(Integer.toString(statusEffectInstance.getDuration() / 20 + 1)).formatted(Formatting.BLUE));
         flag = true;
      }

      StatusEffectInstance statusEffectInstance2 = mc.player.getStatusEffect(StatusEffects.STRENGTH);
      if (statusEffectInstance2 != null) {
         if (flag) {
            message.append(" ");
         }

         message.append(Text.literal(Integer.toString(statusEffectInstance2.getDuration() / 20 + 1)).formatted(Formatting.DARK_RED));
         flag = true;
      }

      StatusEffectInstance statusEffectInstance3 = mc.player.getStatusEffect(StatusEffects.SPEED);
      if (statusEffectInstance3 != null) {
         if (flag) {
            message.append(" ");
         }

         message.append(Text.literal(Integer.toString(statusEffectInstance3.getDuration() / 20 + 1)).formatted(Formatting.AQUA));
      }

      return message;
   }

   private int countSplashPotionsOf(RegistryEntry registryEntry) {
      int count = 0;

      for (int i = 35; i >= 0; i--) {
         ItemStack stack = mc.player.getInventory().getStack(i);
         if (stack.isOf(Items.SPLASH_POTION)) {
            PotionContentsComponent potionContentsComponent = (PotionContentsComponent)stack.getOrDefault(DataComponentTypes.POTION_CONTENTS, PotionContentsComponent.DEFAULT);

            for (StatusEffectInstance statusEffectInstance : potionContentsComponent.getEffects()) {
               if (statusEffectInstance.getEffectType() == registryEntry) {
                  count += stack.getCount();
               }
            }
         }
      }

      return count;
   }

   private void drawEffectIcon(DrawContext context, int index, int index2, float value) {
      int index3 = ((Double)this.iconSize.getValue()).intValue();

      try {
         context.drawTexture(RenderPipelines.GUI_TEXTURED, identifier, index, index2, 0.0F, 0.0F, index3, index3, 32, 32, 32, 32);
         if ((Boolean)this.blinkEffect.getValue() && System.currentTimeMillis() % 1000L < 500L) {
            context.drawStrokedRectangle(index, index2, index3, index3, 1090453504);
         }

         if ((Boolean)this.showHealthText.getValue()) {
            String text = String.format("%.1f", value);
            int index4 = index + index3 / 2 - mc.textRenderer.getWidth(text) / 2;
            context.drawText(
               mc.textRenderer,
               text,
               index4,
               index2 + index3 + 3,
               getHealthColor(value, ((Double)this.minHealth.getValue()).floatValue()),
               (Boolean)this.shadowText.getValue()
            );
         }
      } catch (Exception cause) {
         context.fill(index, index2, index + index3, index2 + index3, -2130771968);
         context.drawStrokedRectangle(index, index2, index3, index3, -65536);
         context.drawText(mc.textRenderer, "!", index + index3 / 2 - 3, index2 + index3 / 2 - 4, -65536, true);
      }
   }

   private void playPopSound() {
      if (!isNotInGame()) {
         mc.world.playSoundFromEntityClient(mc.player, SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 100.0F, 1.9F);
      }
   }

   private MutableText formatDeathMessage(PlayerEntity player, int index) {
      MutableText message = whiteText(player == mc.player ? "You" : player.getName().getString());
      if (index == 0) {
         return appendWhite(message, " died.");
      } else {
         appendWhite(message, " died after popping ");
         message.append(whiteText(Integer.toString(index)));
         return appendWhite(message, index == 1 ? " totem." : " totems.");
      }
   }

   private MutableText formatPopMessage(PlayerEntity player, int index) {
      boolean flag = player == mc.player;
      MutableText message = whiteText(flag ? "You" : player.getName().getString());
      appendWhite(message, !flag && index != 1 ? " has popped " : " popped ");
      message.append(whiteText(Integer.toString(index)));
      return flag ? appendWhite(message, " totem.") : appendWhite(message, " totems.");
   }

   private static MutableText whiteText(String text) {
      return Text.literal(text).formatted(Formatting.WHITE);
   }

   private static MutableText appendWhite(MutableText message, String text) {
      message.append(Text.literal(text).formatted(Formatting.WHITE));
      return message;
   }

   private void sendColoredMessage(String text, int index) {
      this.sendMessage(Text.literal(text), index);
   }

   private void sendMessage(Text text, int index) {
      mc.execute(() -> TipsModule.removeMessageAsync(text, index));
   }

   private static int getHealthColor(float value, float value2) {
      if (value2 <= 0.0F || value / value2 <= 0.5F) {
         return -65536;
      } else if (value / value2 <= 0.75F) {
         return -23296;
      } else {
         return value / value2 <= 1.0F ? -256 : -16711936;
      }
   }

   private static float lerpFloat(float value, float value2, float value3) {
      return value + (value2 - value) * value3;
   }

   private static int applyAlpha(int index, int index2) {
      return index & 16777215 | MathHelper.clamp(index2, 0, 255) << 24;
   }

   private static void removeMessageAsync(Text text, int index) {
      if (!isNotInGame()) {
         ChatUtil.removeMessageText(text, HashedMessageKey.ofInt(index));
      }
   }

   private boolean fillTimeVisibility(Double value) {
      return (Boolean)this.potionSetting.getValue() && this.potionStyle.getValue() == ProtocolStyle2.MODERN;
   }

   private boolean starColorVisibility(Color color) {
      return (Boolean)this.potionSetting.getValue() && this.potionStyle.getValue() == ProtocolStyle2.MODERN;
   }

   private boolean potionBackgroundVisibility(Integer integer) {
      return (Boolean)this.potionSetting.getValue() && this.potionStyle.getValue() == ProtocolStyle2.MODERN;
   }

   private boolean potionRadiusVisibility(Double value) {
      return (Boolean)this.potionSetting.getValue() && this.potionStyle.getValue() == ProtocolStyle2.MODERN;
   }

   private boolean potionBlurVisibility(Boolean value) {
      return (Boolean)this.potionSetting.getValue() && this.potionStyle.getValue() == ProtocolStyle2.MODERN;
   }

   private boolean potionStyleVisibility(ProtocolStyle2 protocolStyle2) {
      return (Boolean)this.potionSetting.getValue();
   }
}
