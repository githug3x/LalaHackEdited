package lalahack.mod.modules.render;

import bichi.event.system.Subscribe;
import java.awt.Color;
import java.text.DecimalFormat;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import lalahack.api.events.render.Render2DEvent;
import lalahack.mod.gui.clickgui.ScreenBoxProjector;
import lalahack.mod.gui.hud.HealthDisplay;
import lalahack.mod.gui.text.CustomFontRenderer;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.render.ColorMode4;
import lalahack.mod.settings.enums.render.EspShape;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.gui.ScreenProjectionUtil;
import lalahack.util.render.cache.ColorMode;
import lalahack.util.render.cache.LineStyle;
import lalahack.util.render.effects.Render2DUtil;
import lalahack.util.types.settings.Setting;
public class ESP2DModule extends Module {
   public static ESP2DModule INSTANCE;
   public final Setting<EspShape> boxModeSetting = this.addEnum("BoxMode", EspShape.Corners);
   public final Setting<ColorMode4> colorModeSetting = this.addEnum("ColorMode", ColorMode4.Custom);
   public final Setting<Color> boxColorSetting = this.addColor("BoxColor", 255, 255, 255, 255);
   public final Setting<Double> widthScaleSetting = this.addNumber("WidthScale", 1.85, 0.8, 2.0, 0.05);
   public final Setting<Boolean> healthBarSetting = this.addBoolean("HealthBar", true);
   public final Setting<LineStyle> hpBarModeSetting = this.addEnum("HpBarMode", LineStyle.Line);
   public final Setting<Boolean> healthNumberSetting = this.addBoolean("HealthNumber", true);
   public final Setting<HealthDisplay> hpModeSetting = this.addEnum("HpMode", HealthDisplay.Health);
   public final Setting<Boolean> tagsSetting = this.addBoolean("Tags", false);
   public final Setting<Boolean> tagsBackgroundSetting = this.addBoolean("TagsBackground", true);
   public final Setting<Boolean> friendColorSetting = this.addBoolean("FriendColor", true);
   public final Setting<Boolean> armorItemsSetting = this.addBoolean("ArmorItems", true);
   public final Setting<Boolean> armorDurabilitySetting = this.addBoolean("ArmorDurability", true);
   public final Setting<Boolean> itemTagsSetting = this.addBoolean("ItemTags", false);
   public final Setting<Boolean> selfSetting = this.addBoolean("Self", false);
   public final Setting<Boolean> playersSetting = this.addBoolean("Players", true);
   public final Setting<Boolean> monstersSetting = this.addBoolean("Monsters", false);
   public final Setting<Boolean> animalsSetting = this.addBoolean("Animals", false);
   public final Setting<Boolean> itemsSetting = this.addBoolean("Items", false);
   private static final DecimalFormat constantValue = new DecimalFormat("0.0");
   private static final EquipmentSlot[] equipmentSlotArray = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
   private static final String[] stringArray = new String[101];
   private final ScreenBoxProjector screenBoxProjector = new ScreenBoxProjector();
   private final Vector4f vector4f = new Vector4f();
   private int countValue;
   private static final long e = 4000L;

   public ESP2DModule() {
      super("ESP2D", "High-performance 2D ESP with screen projection.", Category.RENDER);
      INSTANCE = this;
      this.configureVisibility();
   }

   private void configureVisibility() {
      this.boxColorSetting.setVisibility(this::boxColorVisibility);
      this.hpBarModeSetting.setVisibility(this::hpBarModeVisibility);
      this.healthNumberSetting.setVisibility(this::healthNumberVisibility);
      this.hpModeSetting.setVisibility(this::hpModeVisibility);
      this.tagsBackgroundSetting.setVisibility(this::tagsBackgroundVisibility);
      this.armorDurabilitySetting.setVisibility(this::armorDurabilityVisibility);
   }

   @Subscribe
   @Override
   public void onRender2D(Render2DEvent event) {
      if (!isNotInGame() && mc.world != null) {
         DrawContext context = event.getContext();
         if (context != null) {
            float value = event.getAmount();
            Matrix4f matrix = ScreenProjectionUtil.buildProjectionMatrix();
            Vec3d vec = mc.gameRenderer.getCamera().getCameraPos();
            float value2 = (float)(mc.getWindow().getFramebufferWidth() / mc.getWindow().getScaleFactor());
            float value3 = (float)(mc.getWindow().getFramebufferHeight() / mc.getWindow().getScaleFactor());
            float value4 = ((Double)this.widthScaleSetting.getValue()).floatValue();
            this.countValue = this.colorModeSetting.getValue() == ColorMode4.Rainbow
               ? Color.HSBtoRGB((float)(System.currentTimeMillis() % e) / 4000.0F, 0.8F, 1.0F)
               : ((Color)this.boxColorSetting.getValue()).getRGB();
            boolean flag = !(Boolean)this.monstersSetting.getValue() && !(Boolean)this.animalsSetting.getValue() && !(Boolean)this.itemsSetting.getValue();
            if (!flag || (Boolean)this.playersSetting.getValue() || (Boolean)this.selfSetting.getValue()) {
               for (Entity entity2 : flag ? mc.world.getPlayers() : mc.world.getEntities()) {
                  if (this.shouldRenderEntity(entity2)
                     && this.screenBoxProjector
                        .projectBox(
                           matrix,
                           MathHelper.lerp((double)value, entity2.lastX, entity2.getX()) - vec.x,
                           MathHelper.lerp((double)value, entity2.lastY, entity2.getY()) - vec.y,
                           MathHelper.lerp((double)value, entity2.lastZ, entity2.getZ()) - vec.z,
                           entity2.getWidth(),
                           entity2.getHeight(),
                           value4,
                           value2,
                           value3,
                           this.vector4f
                        )) {
                     Vector4f vector4f2 = this.vector4f;
                     if ((Boolean)this.tagsSetting.getValue()
                        || (Boolean)this.itemTagsSetting.getValue()
                        || ScreenBoxProjector.isInsideScreen(vector4f2, value2, value3, 96.0F)) {
                        float value5 = vector4f2.x;
                        float value6 = vector4f2.y;
                        float value7 = vector4f2.z;
                        float value8 = vector4f2.w;
                        float value9 = value8 - value6;
                        if (!(value9 < 6.0F)) {
                           int index = this.getEntityColor(entity2);
                           this.drawTargetBox(context, value5, value6, value7, value8, index);
                           if (entity2 instanceof LivingEntity) {
                              LivingEntity entity = (LivingEntity)entity2;
                              float value10 = entity.getHealth();
                              float value11 = entity.getMaxHealth();
                              if ((Boolean)this.healthBarSetting.getValue()) {
                                 this.drawHealthBar(context, value5, value6, value8, value10, value11);
                              }

                              if ((Boolean)this.tagsSetting.getValue()) {
                                 this.drawNameTag(context, entity, value5, value6, value7);
                              }

                              if ((Boolean)this.armorItemsSetting.getValue() && entity instanceof PlayerEntity player) {
                                 this.drawEquipment(context, player, value7, value6, value8);
                              }

                              if ((Boolean)this.itemTagsSetting.getValue()) {
                                 this.drawHeldItems(context, entity, value5, value8, value7);
                              }
                           } else if (entity2 instanceof ItemEntity) {
                              ItemEntity itemEntity = (ItemEntity)entity2;
                              if ((Boolean)this.tagsSetting.getValue()) {
                                 String text = itemEntity.getStack().getName().getString() + " x" + itemEntity.getStack().getCount();
                                 float value12 = this.getStringWidth(text);
                                 float value13 = (value5 + value7) / 2.0F;
                                 this.drawNameText(context, text, value13 - value12 / 2.0F, value6 - 10.0F, -1);
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void drawTargetBox(DrawContext context, float value, float value2, float value3, float value4, int index) {
      float value5 = value4 - value2;
      int count = -1442840576;
      if (this.boxModeSetting.getValue() == EspShape.Box) {
         if (value5 > 40.0F) {
            this.drawRect(context, value - 1.0F, value2 - 1.0F, value3 + 1.0F, value2, count);
            this.drawRect(context, value - 1.0F, value4, value3 + 1.0F, value4 + 1.0F, count);
            this.drawRect(context, value - 1.0F, value2, value, value4, count);
            this.drawRect(context, value3, value2, value3 + 1.0F, value4, count);
         }

         this.drawRect(context, value, value2, value3, value2 + 1.0F, index);
         this.drawRect(context, value, value4 - 1.0F, value3, value4, index);
         this.drawRect(context, value, value2 + 1.0F, value + 1.0F, value4 - 1.0F, index);
         this.drawRect(context, value3 - 1.0F, value2 + 1.0F, value3, value4 - 1.0F, index);
      } else {
         float value6 = Math.max(3.0F, (value3 - value) / 4.0F);
         float value7 = Math.max(3.0F, (value4 - value2) / 4.0F);
         this.drawRect(context, value, value2, value + value6, value2 + 1.0F, index);
         this.drawRect(context, value, value2, value + 1.0F, value2 + value7, index);
         this.drawRect(context, value3 - value6, value2, value3, value2 + 1.0F, index);
         this.drawRect(context, value3 - 1.0F, value2, value3, value2 + value7, index);
         this.drawRect(context, value, value4 - 1.0F, value + value6, value4, index);
         this.drawRect(context, value, value4 - value7, value + 1.0F, value4, index);
         this.drawRect(context, value3 - value6, value4 - 1.0F, value3, value4, index);
         this.drawRect(context, value3 - 1.0F, value4 - value7, value3, value4, index);
      }
   }

   private void drawHealthBar(DrawContext context, float value, float value2, float value3, float value4, float value5) {
      float value6 = value3 - value2;
      float value7 = MathHelper.clamp(value4 / value5, 0.0F, 1.0F);
      float value8 = value6 * value7;
      int index = this.HSBtoRGB(value7);
      float value9 = value6 < 50.0F ? 1.0F : 1.5F;
      float value10 = value - 2.0F;
      float value11 = value10 - value9;
      this.drawRect(context, value11 - 0.5F, value2 - 0.5F, value10 + 0.5F, value3 + 0.5F, -2013265920);
      if (this.hpBarModeSetting.getValue() == LineStyle.Line) {
         this.drawRect(context, value11, value3 - value8, value10, value3, index);
      } else {
         float value12 = value6 / 10.0F;

         for (int i = 0; i < 10; i++) {
            float value13 = value3 - value12 * (float)i;
            float value14 = value13 - value12 + 0.5F;
            if (value4 / value5 >= (float)(i + 1) / 10.0F) {
               this.drawRect(context, value11, value14, value10, value13, index);
            }
         }
      }

      if ((Boolean)this.healthNumberSetting.getValue() && value6 > 25.0F) {
         String text = this.hpModeSetting.getValue() == HealthDisplay.Health ? constantValue.format((double)value4) : stringArray[(int)(value7 * 100.0F)];
         float value15 = this.getStringWidth(text);
         float value16 = value11 - 2.0F - value15;
         float value17 = value3 - value8 - 4.0F;
         this.drawNameText(context, text, value16, value17, -1);
      }
   }

   private void drawNameTag(DrawContext context, LivingEntity entity, float value, float value2, float value3) {
      String text = entity.getName().getString();
      if ((Boolean)this.friendColorSetting.getValue() && entity instanceof PlayerEntity player && lalahack.LaLaHack.friendManager != null && lalahack.LaLaHack.friendManager.isFriend(player)) {
         text = "\u00a7b" + text;
      }

      float value4 = this.getStringWidth(text);
      float value5 = value + (value3 - value) / 2.0F;
      float value6 = value5 - value4 / 2.0F;
      float value7 = value2 - 11.0F;
      if ((Boolean)this.tagsBackgroundSetting.getValue()) {
         this.drawRect(context, value6 - 2.0F, value7 - 2.0F, value6 + value4 + 2.0F, value7 + 9.0F, -2013265920);
      }

      this.drawNameText(context, text, value6, value7, -1);
   }

   private void drawEquipment(DrawContext context, PlayerEntity player, float value, float value2, float value3) {
      float value4 = value3 - value2;
      float value5 = MathHelper.clamp(value4 / 90.0F, 0.35F, 0.75F);
      float value6 = 16.0F * value5;
      float value7 = value2;

      for (EquipmentSlot slotType : equipmentSlotArray) {
         ItemStack stack = player.getEquippedStack(slotType);
         if (!stack.isEmpty()) {
            context.getMatrices().pushMatrix();
            context.getMatrices().translate(value + 2.0F, value7);
            context.getMatrices().scale(value5, value5);
            context.drawItem(stack, 0, 0);
            context.getMatrices().popMatrix();
            if ((Boolean)this.armorDurabilitySetting.getValue() && stack.isDamageable() && value4 > 40.0F) {
               int index = stack.getMaxDamage();
               int index2 = index - stack.getDamage();
               int index3 = (int)((float)index2 / (float)index * 100.0F);
               String text = stringArray[MathHelper.clamp(index3, 0, 100)];
               this.drawNameText(context, text, value + 4.0F + value6, value7 + value6 / 4.0F, this.HSBtoRGB((float)index3 / 100.0F));
            }

            value7 += value6 + 1.0F;
         }
      }
   }

   private void drawHeldItems(DrawContext context, LivingEntity entity, float value, float value2, float value3) {
      ItemStack stack = entity.getMainHandStack();
      ItemStack stack2 = entity.getOffHandStack();
      String text = stack.isEmpty() ? "" : stack.getName().getString();
      String text2 = stack2.isEmpty() ? "" : stack2.getName().getString();
      float value4 = value2 + 2.0F;
      float value5 = value + (value3 - value) / 2.0F;
      if (!text.isEmpty()) {
         float value6 = this.getStringWidth(text);
         this.drawNameText(context, text, value5 - value6 / 2.0F, value4, -1);
         value4 += 9.0F;
      }

      if (!text2.isEmpty()) {
         float value7 = this.getStringWidth(text2);
         this.drawNameText(context, text2, value5 - value7 / 2.0F, value4, -1);
      }
   }

   private void drawRect(DrawContext context, float value, float value2, float value3, float value4, int index) {
      Render2DUtil.drawRect(context, value, value2, value3, value4, index);
   }

   private void drawNameText(DrawContext context, String text, float value, float value2, int index) {
      if (text != null && !text.isEmpty()) {
         if (lalahack.LaLaHack.fontManager != null && !lalahack.LaLaHack.fontManager.isFontDisabled()) {
            CustomFontRenderer customFontRenderer = lalahack.LaLaHack.fontManager.createFontRenderer();
            customFontRenderer.drawString(context, text, (int)value, (int)(value2 + lalahack.LaLaHack.fontManager.getFontOffset()), index, true);
         } else {
            context.drawText(mc.textRenderer, text, (int)value, (int)value2, index, true);
         }
      }
   }

   private float getStringWidth(String text) {
      if (text == null || text.isEmpty()) {
         return 0.0F;
      } else {
         return lalahack.LaLaHack.fontManager != null && !lalahack.LaLaHack.fontManager.isFontDisabled()
            ? (float)lalahack.LaLaHack.fontManager.createFontRenderer().getStringWidth(text)
            : (float)mc.textRenderer.getWidth(text);
      }
   }

   private boolean shouldRenderEntity(Entity entity) {
      if (entity == null || !entity.isAlive()) {
         return false;
      } else if (entity == mc.player) {
         return (Boolean)this.selfSetting.getValue() && !mc.options.getPerspective().isFirstPerson();
      } else if (entity instanceof PlayerEntity) {
         return (Boolean)this.playersSetting.getValue();
      } else if (entity instanceof HostileEntity) {
         return (Boolean)this.monstersSetting.getValue();
      } else if (entity instanceof AnimalEntity) {
         return (Boolean)this.animalsSetting.getValue();
      } else {
         return entity instanceof ItemEntity ? (Boolean)this.itemsSetting.getValue() : false;
      }
   }

   private int getEntityColor(Entity entity) {
      if (entity instanceof PlayerEntity player2 && lalahack.LaLaHack.friendManager != null && lalahack.LaLaHack.friendManager.isFriend(player2)) {
         return -16718337;
      }

      return this.countValue;
   }

   private int HSBtoRGB(float value) {
      return Color.HSBtoRGB(Math.max(0.0F, value) * 0.33F, 0.9F, 1.0F);
   }

   private boolean armorDurabilityVisibility(Boolean value) {
      return (Boolean)this.armorItemsSetting.getValue();
   }

   private boolean tagsBackgroundVisibility(Boolean value) {
      return (Boolean)this.tagsSetting.getValue();
   }

   private boolean hpModeVisibility(HealthDisplay healthDisplay) {
      return (Boolean)this.healthBarSetting.getValue() && (Boolean)this.healthNumberSetting.getValue();
   }

   private boolean healthNumberVisibility(Boolean value) {
      return (Boolean)this.healthBarSetting.getValue();
   }

   private boolean hpBarModeVisibility(LineStyle lineStyle) {
      return (Boolean)this.healthBarSetting.getValue();
   }

   private boolean boxColorVisibility(Color color) {
      return this.colorModeSetting.getValue() == ColorMode4.Custom;
   }

   static {
      long time = 5032183850858128272L;
      long time2 = 5032183850858130480L;
      byte value = -1;

      for (int i = 0; i <= 100; i++) {
         stringArray[i] = i + "%";
      }
   }
}
