package lalahack.mod.modules.client;

import bichi.event.system.Subscribe;
import io.github.humbleui.skija.Font;
import io.github.humbleui.skija.FontMetrics;
import java.awt.Color;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.util.Window;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;
import org.joml.Vector2f;
import lalahack.api.events.lifecycle.ClientEvent;
import lalahack.api.events.lifecycle.PlayerDeathEvent;
import lalahack.api.events.lifecycle.TotemPopEvent;
import lalahack.api.events.render.Render2DEvent;
import lalahack.api.events.world.PacketInboundEvent;
import lalahack.api.network.HashedMessageKey;
import lalahack.mod.gui.hud.DraggableHudElement;
import lalahack.mod.gui.hud.HudEditorScreen;
import lalahack.mod.gui.render.RoundedBlurRenderer;
import lalahack.mod.gui.render.RoundedRectRenderer;
import lalahack.mod.gui.render.SkiaGlowRenderer;
import lalahack.mod.gui.text.CustomFontRenderer;
import lalahack.mod.gui.text.IconGlyphSet;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.domain.ui.ChatUtil;
import lalahack.util.gui.FontCache;
import lalahack.util.gui.FontRendererUtil;
import lalahack.util.gui.NotificationEntry;
import lalahack.util.gui.TextFormatter;
import lalahack.util.misc.render.SkiaAvailabilityChecker;
import lalahack.util.network.ClientEventType;
import lalahack.util.network.NotifyTarget;
import lalahack.util.types.settings.Setting;
public class NotificationsModule extends DraggableHudElement {
   public static NotificationsModule INSTANCE;
   public final Setting<NotifyTarget> modeSetting = this.addEnum("Mode", NotifyTarget.Both);
   public final Setting<Double> cardRadiusSetting = this.addNumber("CardRadius", 3.0, 0.0, 16.0, 0.5);
   public final Setting<Boolean> blurSetting = this.addBoolean("Blur", true);
   public final Setting<Integer> blurRadiusSetting = this.addNumber("BlurRadius", 6, 1, 20);
   public final Setting<Integer> blurStrength;
   public final Setting<Color> backgroundColor;
   public final Setting<Boolean> moduleToggle;
   public final Setting<Double> toggleDuration;
   public final Setting<Color> enableRect;
   public final Setting<Color> disableRect;
   public final Setting<Color> enableText;
   public final Setting<Color> disableText;
   public final Setting<Boolean> popCounter;
   public final Setting<Double> popDuration;
   public final Setting<Color> popRect;
   public final Setting<Color> popText;
   public final Setting<Boolean> lagBack;
   public final Setting<Double> lagDuration;
   public final Setting<Color> lagRect;
   public final Setting<Color> lagText;
   private final List<NotificationEntry> listValue;
   private long timeValue;

   public NotificationsModule() {
      super("Notifications", "Displays advanced visual notifications.", 130.0F, 25.0F);
      this.blurStrength = this.addNumber("BlurStrength", 100, 0, 100);
      this.backgroundColor = this.addColor("BackgroundColor", 16, 16, 20, 69);
      this.moduleToggle = this.addBoolean("ModuleToggle", true);
      this.toggleDuration = this.addNumber("ToggleDuration", 1.0, 0.5, 5.0, 0.1);
      this.enableRect = this.addColor("EnableRect", 67, 233, 221, 255);
      this.disableRect = this.addColor("DisableRect", 255, 60, 80, 255);
      this.enableText = this.addColor("EnableText", 148, 222, 216, 255);
      this.disableText = this.addColor("DisableText", 255, 136, 136, 255);
      this.popCounter = this.addBoolean("PopCounter", true);
      this.popDuration = this.addNumber("PopDuration", 3.0, 0.5, 10.0, 0.1);
      this.popRect = this.addColor("PopRect", 255, 170, 0, 255);
      this.popText = this.addColor("PopText", 255, 215, 0, 255);
      this.lagBack = this.addBoolean("LagBack", true);
      this.lagDuration = this.addNumber("LagDuration", 2.0, 0.5, 10.0, 0.1);
      this.lagRect = this.addColor("LagRect", 255, 30, 30, 255);
      this.lagText = this.addColor("LagText", 255, 100, 100, 255);
      this.listValue = new CopyOnWriteArrayList();
      this.timeValue = System.currentTimeMillis();
      super.positionSetting.setValueSilently(new Vector2f(1.0F, 0.7818519F));
      INSTANCE = this;
      this.blurRadiusSetting.setVisibility(this::blurRadiusVisibility);
      this.blurStrength.setVisibility(this::blurStrengthVisibility);
      this.cardRadiusSetting.setVisibility(this::cardRadiusVisibility);
      this.toggleDuration.setParent(this.moduleToggle);
      this.enableRect.setParent(this.moduleToggle);
      this.disableRect.setParent(this.moduleToggle);
      this.enableText.setParent(this.moduleToggle);
      this.disableText.setParent(this.moduleToggle);
      this.toggleDuration.setVisibility(this::toggleDurationVisibility);
      this.enableRect.setVisibility(this::enableRectVisibility);
      this.disableRect.setVisibility(this::disableRectVisibility);
      this.enableText.setVisibility(this::enableTextVisibility);
      this.disableText.setVisibility(this::disableTextVisibility);
      this.popDuration.setParent(this.popCounter);
      this.popRect.setParent(this.popCounter);
      this.popText.setParent(this.popCounter);
      this.popDuration.setVisibility(this::popDurationVisibility);
      this.popRect.setVisibility(this::popRectVisibility);
      this.popText.setVisibility(this::popTextVisibility);
      this.lagDuration.setParent(this.lagBack);
      this.lagRect.setParent(this.lagBack);
      this.lagText.setParent(this.lagBack);
      this.lagDuration.setVisibility(this::lagDurationVisibility);
      this.lagRect.setVisibility(this::lagRectVisibility);
      this.lagText.setVisibility(this::lagTextVisibility);
   }

   @Override
   public Category getCategory() {
      return Category.CLIENT;
   }

   @Override
   protected boolean isRightAligned() {
      return true;
   }

   @Subscribe
   public void onClientEvent(ClientEvent clientEvent) {
      if ((Boolean)this.moduleToggle.getValue()
         && clientEvent.getClientEventType() == ClientEventType.TOGGLE_MODULE
         && !(clientEvent.getConfigurable() instanceof ClickGuiModule)
         && clientEvent.getConfigurable() != this) {
         boolean flag = clientEvent.getConfigurable().isEnabled();
         String text = clientEvent.getConfigurable().getName();
         mc.execute(() -> this.notifyModuleToggle(text, flag));
      }
   }

   @Subscribe
   public void onTotemPopEvent(TotemPopEvent totemPopEvent) {
      if ((Boolean)this.popCounter.getValue() && !isNotInGame()) {
         PlayerEntity player = totemPopEvent.getPlayer2();
         if (player != null) {
            if (this.modeSetting.getValue() != NotifyTarget.Chat) {
               int index = lalahack.LaLaHack.combatStats == null ? 1 : lalahack.LaLaHack.combatStats.getKillCount(player);
               String text = player.getName().getString();
               String text2 = player.getUuid().toString();
               String text3 = "PopCounter";
               String text4 = index == 1 ? " totem!" : " totems!";
               String text5 = text + " has popped " + index + text4;
               long time = Math.round((Double)this.popDuration.getValue() * 1000.0);
               mc.execute(() -> this.notifyTotemPop(text2, text3, text5, index, time));
            }
         }
      }
   }

   @Subscribe
   public void onPlayerDeathEvent(PlayerDeathEvent playerDeathEvent) {
      if ((Boolean)this.popCounter.getValue() && !isNotInGame()) {
         if (playerDeathEvent.getLivingEntity() instanceof PlayerEntity player && this.modeSetting.getValue() != NotifyTarget.Chat) {
            int index = lalahack.LaLaHack.combatStats == null ? 0 : lalahack.LaLaHack.combatStats.getKillCount(player);
            String text = player.getName().getString();
            String text2 = player.getUuid().toString();
            String text3 = "DeathCounter";
            String text4;
            if (index == 0) {
               text4 = text + " died.";
            } else {
               String text5 = index == 1 ? " totem." : " totems.";
               text4 = text + " died after popping " + index + text5;
            }

            String text6 = text4;
            long time = Math.round((Double)this.popDuration.getValue() * 1000.0);
            mc.execute(() -> this.notifyPlayerDeath(text2, text3, text6, index, time));
         }
      }
   }

   @Subscribe
   public void onPacketInboundEvent(PacketInboundEvent event) {
      if ((Boolean)this.lagBack.getValue() && !isNotInGame()) {
         if (event.getPacket() instanceof PlayerPositionLookS2CPacket && this.modeSetting.getValue() != NotifyTarget.Chat) {
            long time = Math.round((Double)this.lagDuration.getValue() * 1000.0);
            mc.execute(() -> this.notifyLagBack("LagBack", "Server forcefully corrected your position.", time));
         }
      }
   }

   private void addNotification(String now, String now2, String now3, String now4, int now5, int now6, int now7, long now8, boolean now9) {
      long now10 = System.currentTimeMillis();

      for (NotificationEntry notificationEntry2 : this.listValue) {
         if (notificationEntry2.label.equals(now)) {
            if (now5 != -1 && notificationEntry2.counterValue != now5) {
               notificationEntry2.previousCounterValue = notificationEntry2.counterValue;
               notificationEntry2.counterValue = now5;
               notificationEntry2.amount = 0.0F;
               notificationEntry2.message = now4;
            } else {
               notificationEntry2.message = now4;
            }

            notificationEntry2.iconGlyph = now2;
            notificationEntry2.countValue = now6;
            notificationEntry2.messageColor = now7;
            notificationEntry2.expiresAt = now10 + now8;
            notificationEntry2.flagValue = now9;
            return;
         }
      }

      NotificationEntry notificationEntry = new NotificationEntry(now, now2, now3, now4, now6, now7, now10, now8);
      notificationEntry.flagValue = now9;
      if (now5 != -1) {
         notificationEntry.counterValue = now5;
         notificationEntry.previousCounterValue = now5;
      }

      this.listValue.add(0, notificationEntry);
      if (this.listValue.size() > 8) {
         this.listValue.remove(this.listValue.size() - 1);
      }
   }

   @Override
   protected void render(Render2DEvent event) {
      if (!isNotInGame()) {
         DrawContext context = event.getContext();
         if (context != null) {
            float amount = 27.0F;
            long now = System.currentTimeMillis();
            float value = Math.min(0.1F, Math.max(0.001F, (float)(now - this.timeValue) / 1000.0F));
            this.timeValue = now;
            if (this.listValue.isEmpty() && mc.currentScreen instanceof HudEditorScreen) {
               this.setAmount3(130.0F);
               this.setAmount4(amount);
               super.render(event);
               float value2 = this.getResolvedX() + this.getAmount3() - 130.0F;
               float value3 = this.getResolvedY();
               int index = ((Color)this.backgroundColor.getValue()).getRGB();
               if (this.modeSetting.getValue() == NotifyTarget.Modern) {
                  this.renderNotifications(
                     event,
                     context,
                     value2,
                     value3,
                     130.0F,
                     amount,
                     IconGlyphSet.previewGlyph,
                     "Notification",
                     "Preview",
                     ((Color)this.enableRect.getValue()).getRGB(),
                     -1,
                     1.0F
                  );
               } else {
                  context.fill((int)value2, (int)value3, (int)(value2 + 130.0F), (int)(value3 + amount), index);
                  context.fill((int)value2, (int)value3, (int)(value2 + 1.5F), (int)(value3 + amount), ((Color)this.enableRect.getValue()).getRGB());
                  this.drawNotificationText(context, "Notification [Preview]", value2 + 1.5F + 6.0F, value3 + 8.0F, -1);
               }
            } else if (!this.listValue.isEmpty()) {
               long now2 = System.currentTimeMillis();
               this.listValue.removeIf(entry -> NotificationsModule.isNotificationExpired(now2, entry));
               boolean flag = this.modeSetting.getValue() == NotifyTarget.Modern && SkiaAvailabilityChecker.isAvailable();
               float amount2 = 125.0F;

               for (NotificationEntry notificationEntry : this.listValue) {
                  float value4 = flag ? this.calcNotificationHeight(notificationEntry) : this.calcNotificationWidth(notificationEntry);
                  amount2 = Math.max(amount2, value4);
               }

               this.setAmount3(amount2);
               super.render(event);
               float value5 = this.getResolvedX() + this.getAmount3();
               float value6 = this.getResolvedY();
               float amount3 = 0.0F;

               for (NotificationEntry notificationEntry2 : this.listValue) {
                  long time = now2 - notificationEntry2.timeValue;
                  long time2 = notificationEntry2.expiresAt - now2;
                  long time3 = 200L;
                  float value7;
                  if (time < time3) {
                     float value8 = (float)time / 200.0F;
                     value7 = 1.0F - (float)Math.pow(1.0 - (double)value8, 3.0);
                  } else if (time2 < 0L) {
                     float value9 = (float)(-time2) / 220.0F;
                     value7 = 1.0F - MathHelper.clamp(value9, 0.0F, 1.0F);
                  } else {
                     value7 = 1.0F;
                  }

                  float value10 = flag ? this.calcNotificationHeight(notificationEntry2) : this.calcNotificationWidth(notificationEntry2);
                  float value11 = value5 + (1.0F - value7) * (value10 + 15.0F);
                  float value12 = value11 - value10;
                  float value13 = value6 - amount3;
                  if (flag) {
                     float value14 = MathHelper.clamp((float)time2 / (float)Math.max(1L, notificationEntry2.expiresAt - notificationEntry2.timeValue), 0.0F, 1.0F);
                     this.renderNotifications(
                        event, context, value12, value13, value10, amount, notificationEntry2.iconGlyph, notificationEntry2.title, notificationEntry2.message, notificationEntry2.countValue, notificationEntry2.messageColor, value14
                     );
                  } else {
                     int index2 = ((Color)this.backgroundColor.getValue()).getRGB();
                     if ((Boolean)this.blurSetting.getValue()) {
                        RoundedBlurRenderer.drawBlurredRect(
                           context,
                           (Integer)this.blurRadiusSetting.getValue(),
                           (int)value12,
                           (int)value13,
                           (int)value10,
                           27,
                           index2,
                           (float)((Integer)this.blurStrength.getValue()).intValue() / 100.0F
                        );
                     } else {
                        context.fill((int)value12, (int)value13, (int)(value12 + value10), (int)(value13 + amount), index2);
                     }

                     float value15 = notificationEntry2.flagValue ? 1.0F : 1.5F;
                     if (notificationEntry2.flagValue) {
                        int index3 = (int)value12;
                        int index4 = index3 + 1;
                        context.fill(index3, (int)value13, index4, (int)(value13 + amount), notificationEntry2.countValue);
                     } else {
                        context.fill((int)value12, (int)value13, (int)(value12 + 1.5F), (int)(value13 + amount), notificationEntry2.countValue);
                     }

                     float value16 = value12 + value15 + 5.0F;
                     this.drawNotificationText(context, notificationEntry2.title, value16, value13 + 3.0F, -1);
                     if (notificationEntry2.counterValue != -1 && notificationEntry2.message.contains(String.valueOf(notificationEntry2.counterValue))) {
                        if (notificationEntry2.amount < 1.0F) {
                           notificationEntry2.amount = Math.min(1.0F, notificationEntry2.amount + value * 6.0F);
                        }

                        String text = String.valueOf(notificationEntry2.counterValue);
                        int index5 = notificationEntry2.message.indexOf(text);
                        String text2 = notificationEntry2.message.substring(0, index5);
                        String text3 = notificationEntry2.message.substring(index5 + text.length());
                        this.drawNotificationText(context, text2, value16, value13 + 13.0F, notificationEntry2.messageColor);
                        float value17 = value16 + this.getTextWidth(text2);
                        if (notificationEntry2.amount < 1.0F && notificationEntry2.previousCounterValue > 0 && notificationEntry2.previousCounterValue != notificationEntry2.counterValue) {
                           float value18 = value13 + 13.0F + notificationEntry2.amount * 7.0F;
                           int index6 = Math.round(255.0F * (1.0F - notificationEntry2.amount));
                           this.drawNotificationText(context, String.valueOf(notificationEntry2.previousCounterValue), value17, value18, withAlpha(notificationEntry2.messageColor, index6));
                           float value19 = value13 + 13.0F - (1.0F - notificationEntry2.amount) * 7.0F;
                           int index7 = Math.round(255.0F * notificationEntry2.amount);
                           this.drawNotificationText(context, text, value17, value19, withAlpha(notificationEntry2.messageColor, index7));
                        } else {
                           this.drawNotificationText(context, text, value17, value13 + 13.0F, notificationEntry2.messageColor);
                        }

                        value17 += this.getTextWidth(text);
                        this.drawNotificationText(context, text3, value17, value13 + 13.0F, notificationEntry2.messageColor);
                     } else {
                        this.drawNotificationText(context, notificationEntry2.message, value16, value13 + 13.0F, notificationEntry2.messageColor);
                     }
                  }

                  amount3 += 31.0F * value7;
               }

               this.setAmount4(Math.max(amount, amount3));
            }
         }
      }
   }

   private float calcNotificationWidth(NotificationEntry notificationEntry) {
      float value = notificationEntry.flagValue ? 1.0F : 1.5F;
      return Math.max(125.0F, Math.max(this.getTextWidth(notificationEntry.title), this.getTextWidth(notificationEntry.message)) + 18.0F + value);
   }

   private void renderNotifications(
      Render2DEvent event,
      DrawContext context,
      float value,
      float value2,
      float value3,
      float value4,
      String text,
      String text2,
      String text3,
      int index,
      int index2,
      float value5
   ) {
      Window window = mc.getWindow();
      float value6 = (float)window.getFramebufferWidth() / (float)window.getScaledWidth();
      if (!(value6 <= 0.0F)) {
         float value7 = 1.0F / value6;
         Font font = FontCache.getFont(value6);
         float value8 = ((Double)this.cardRadiusSetting.getValue()).floatValue();
         int index3 = ((Color)this.backgroundColor.getValue()).getRGB();
         if ((Boolean)this.blurSetting.getValue()) {
            RoundedBlurRenderer.drawRoundedBlurPanel(context, (Integer)this.blurRadiusSetting.getValue(), value, value2, value3, value4, value8, value8, value8, value8, index3);
         } else {
            RoundedRectRenderer.drawRoundedRectCorners(context, value, value2, value3, value4, value8, value8, value8, value8, index3);
         }

         float value9 = (float)FontRendererUtil.getFontHeight();
         float value10 = value9 * 1.55F;
         float amount = 5.0F;
         float amount2 = 0.0F;
         Font font2 = null;
         float amount3 = 0.0F;
         if (text != null) {
            font2 = FontCache.getIconFont(Math.max(6, Math.round(value10 * value6)));
            FontMetrics fontMetrics = font2.getMetrics();
            amount2 = (fontMetrics.getDescent() - fontMetrics.getAscent()) * value7;
            amount3 = font2.measureTextWidth(text) * value7;
         }

         float value11 = font.measureTextWidth(text2) * value7;
         float value12 = font.measureTextWidth(text3) * value7;
         float value13 = value + 6.0F + (text != null ? amount3 + 5.0F : 0.0F);
         float value14 = value2 + 3.0F;
         float value15 = value2 + 3.0F + value9 + 1.5F;
         if (text != null) {
            float value16 = value2 + (value4 - 2.0F - amount2) * 0.5F;
            SkiaGlowRenderer.drawGlowText(context, font2, text, value + amount, value16, index, index, 2.5F, 0.9F, value6, "icon");
         }

         SkiaGlowRenderer.drawGlowText(context, text2, value13, value14, -1, -1, 2.0F, 0.7F, value6);
         SkiaGlowRenderer.drawGlowText(context, text3, value13, value15, index2, index2, 2.0F, 0.7F, value6);
         float value17 = Math.max(1.0F, (value3 - 8.0F) * value5);
         context.fill((int)(value + 4.0F), (int)(value2 + value4 - 2.0F), (int)(value + 4.0F + value17), (int)(value2 + value4 - 1.0F), withAlpha(index, 220));
      }
   }

   private float calcNotificationHeight(NotificationEntry notificationEntry) {
      Window window = mc.getWindow();
      float value = (float)window.getFramebufferWidth() / (float)window.getScaledWidth();
      if (value <= 0.0F) {
         return 125.0F;
      } else {
         Font font = FontCache.getFont(value);
         float value2 = 1.0F / value;
         float value3 = font.measureTextWidth(notificationEntry.title) * value2;
         float value4 = font.measureTextWidth(notificationEntry.message) * value2;
         float value5 = notificationEntry.iconGlyph == null
            ? 0.0F
            : FontCache.getIconFont(Math.max(6, Math.round((float)FontRendererUtil.getFontHeight() * 1.55F * value))).measureTextWidth(notificationEntry.iconGlyph) * value2;
         return Math.max(120.0F, 6.0F + value5 + (value5 > 0.0F ? 5.0F : 0.0F) + Math.max(value3, value4) + 8.0F);
      }
   }

   private void drawNotificationText(DrawContext context, String text, float value, float value2, int index) {
      if (lalahack.LaLaHack.fontManager != null && !lalahack.LaLaHack.fontManager.isFontDisabled()) {
         CustomFontRenderer customFontRenderer = lalahack.LaLaHack.fontManager.createFontRenderer();
         customFontRenderer.drawString(context, text, (int)value, (int)(value2 + lalahack.LaLaHack.fontManager.getFontOffset()), index, true);
      } else {
         context.drawText(mc.textRenderer, text, (int)value, (int)value2, index, true);
      }
   }

   private float getTextWidth(String text) {
      return lalahack.LaLaHack.fontManager != null && !lalahack.LaLaHack.fontManager.isFontDisabled()
         ? (float)lalahack.LaLaHack.fontManager.createFontRenderer().getStringWidth(text)
         : (float)mc.textRenderer.getWidth(text);
   }

   private static int withAlpha(int index, int index2) {
      return index & 16777215 | MathHelper.clamp(index2, 0, 255) << 24;
   }

   private static boolean isNotificationExpired(long time, NotificationEntry notificationEntry) {
      return time >= notificationEntry.expiresAt + 220L;
   }

   private void notifyLagBack(String text, String text2, long time) {
      this.addNotification(
         "lagback",
         IconGlyphSet.lagbackGlyph,
         text,
         text2,
         -1,
         ((Color)this.lagRect.getValue()).getRGB(),
         ((Color)this.lagText.getValue()).getRGB(),
         time,
         true
      );
   }

   private void notifyPlayerDeath(String text, String text2, String text3, int index, long time) {
      this.addNotification(
         "pop_" + text,
         IconGlyphSet.deathGlyph,
         text2,
         text3,
         index,
         ((Color)this.disableRect.getValue()).getRGB(),
         ((Color)this.disableText.getValue()).getRGB(),
         time,
         true
      );
   }

   private void notifyTotemPop(String text, String text2, String text3, int index, long time) {
      this.addNotification(
         "pop_" + text,
         IconGlyphSet.totemGlyph,
         text2,
         text3,
         index,
         ((Color)this.popRect.getValue()).getRGB(),
         ((Color)this.popText.getValue()).getRGB(),
         time,
         true
      );
   }

   private void notifyModuleToggle(String text, boolean flag) {
      if (this.modeSetting.getValue() != NotifyTarget.Hud) {
         ChatUtil.removeMessageText(
            TextFormatter.format("{gray} %s %s%s", new Object[]{text, flag ? "{green}" : "{red}", flag ? "on" : "off"}), HashedMessageKey.ofString(text)
         );
      }

      if (this.modeSetting.getValue() == NotifyTarget.Hud
         || this.modeSetting.getValue() == NotifyTarget.Both
         || this.modeSetting.getValue() == NotifyTarget.Modern) {
         long time = Math.round((Double)this.toggleDuration.getValue() * 1000.0);
         int index = flag ? ((Color)this.enableRect.getValue()).getRGB() : ((Color)this.disableRect.getValue()).getRGB();
         int index2 = flag ? ((Color)this.enableText.getValue()).getRGB() : ((Color)this.disableText.getValue()).getRGB();
         String text2 = flag ? "Module is now enabled" : "Module is now disabled";
         String text3 = flag ? IconGlyphSet.enabledGlyph : IconGlyphSet.disabledGlyph;
         this.addNotification("mod_" + text, text3, text, text2, -1, index, index2, time, false);
      }
   }

   private boolean lagTextVisibility(Color color) {
      return (Boolean)this.lagBack.getValue();
   }

   private boolean lagRectVisibility(Color color) {
      return (Boolean)this.lagBack.getValue();
   }

   private boolean lagDurationVisibility(Double value) {
      return (Boolean)this.lagBack.getValue();
   }

   private boolean popTextVisibility(Color color) {
      return (Boolean)this.popCounter.getValue();
   }

   private boolean popRectVisibility(Color color) {
      return (Boolean)this.popCounter.getValue();
   }

   private boolean popDurationVisibility(Double value) {
      return (Boolean)this.popCounter.getValue();
   }

   private boolean disableTextVisibility(Color color) {
      return (Boolean)this.moduleToggle.getValue();
   }

   private boolean enableTextVisibility(Color color) {
      return (Boolean)this.moduleToggle.getValue();
   }

   private boolean disableRectVisibility(Color color) {
      return (Boolean)this.moduleToggle.getValue();
   }

   private boolean enableRectVisibility(Color color) {
      return (Boolean)this.moduleToggle.getValue();
   }

   private boolean toggleDurationVisibility(Double value) {
      return (Boolean)this.moduleToggle.getValue();
   }

   private boolean cardRadiusVisibility(Double value) {
      return this.modeSetting.getValue() == NotifyTarget.Modern;
   }

   private boolean blurStrengthVisibility(Integer integer) {
      return (Boolean)this.blurSetting.getValue();
   }

   private boolean blurRadiusVisibility(Integer integer) {
      return (Boolean)this.blurSetting.getValue();
   }
}
