package lalahack.mod.modules.client;

import bichi.event.system.Subscribe;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.Hand;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.text.Text;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.math.MatrixStack.Entry;
import lalahack.api.events.lifecycle.ClientTickEvent;
import lalahack.api.events.render.Render3DEvent;
import lalahack.core.render.RenderLayerRegistry;
import lalahack.mod.gui.render.MapArtImage;
import lalahack.mod.gui.render.MapPixel;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.combat.rotation.rotation_mode.RotateMode7;
import lalahack.mod.settings.enums.combat.rotation.switching.general.SwitchMode13;
import lalahack.mod.settings.enums.combat.rotation.switching.rotation.RotateModeSwitchMap42;
import lalahack.mod.settings.enums.render.WhiteOrangeKind2;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.domain.common.game_state.RotateMode;
import lalahack.util.domain.common.visual_state.LhDyeColor;
import lalahack.util.domain.movement.AimRotation;
import lalahack.util.domain.world.BlockUtil;
import lalahack.util.misc.game.BlockPalette;
import lalahack.util.types.enums.SwitchMode;
import lalahack.util.types.enums.SwitchResult;
import lalahack.util.types.settings.Setting;
public final class MapDrawerModule extends Module {
   public static MapDrawerModule mapDrawerModule;
   private static final Path constantValue = FabricLoader.getInstance().getGameDir().resolve("lalahack").resolve("maps");
   public final Setting<String> mapNameSetting = this.addString("MapName", "");
   public final Setting<BlockPalette> buildModeSetting = this.addEnum("BuildMode", BlockPalette.WOOL);
   public final Setting<Boolean> colorPumpSetting = this.addBoolean("ColorPump", true);
   public final Setting<SwitchMode13> switchModeSetting = this.addEnum("SwitchMode", SwitchMode13.INVENTORY);
   public final Setting<RotateMode7> rotateModeSetting = this.addEnum("RotateMode", RotateMode7.NONE);
   public final Setting<Integer> placeDelaySetting = this.addNumber("PlaceDelay", 49, 0, 2000);
   public final Setting<Integer> previewRangeSetting = this.addNumber("PreviewRange", 256, 16, 256);
   public final Setting<Boolean> packetPlaceSetting = this.addBoolean("PacketPlace", true);
   public final Setting<Integer> blocksPerTickSetting = this.addNumber("BlocksPerTick", 6, 1, 20);
   public final Setting<Boolean> chatNoticeSetting = this.addBoolean("ChatNotice", true);
   public final Setting<Boolean> crosshairScannerSetting = this.addBoolean("CrosshairScanner", true);
   private MapArtImage mapArtImage;
   private String label = "";
   private boolean flagValue = true;
   private BlockPos blockPos;
   private Direction direction;
   private boolean painting;
   private long timeValue;
   private boolean missingMapReported;
   private String missingBlockName = "";
   private long lastTooFarWarningTime = 0L;
   private int countValue = 0;
   private int placedBlockCount = 0;
   private int missingCheckTicker = 0;
   private static final long e = 3000L;

   public MapDrawerModule() {
      super("MapDrawer", "Previews and places image maps on a horizontal ground plane.", Category.CLIENT);
      mapDrawerModule = this;
   }

   private BlockPalette getPalette() {
      if (this.buildModeSetting != null && this.buildModeSetting.getValue() != null) {
         return (BlockPalette)this.buildModeSetting.getValue();
      } else {
         try {
            this.buildModeSetting.setValue(BlockPalette.WOOL);
         } catch (Exception cause) {
         }

         return BlockPalette.WOOL;
      }
   }

   private void notifyChat(String text) {
      if ((Boolean)this.chatNoticeSetting.getValue() && mc.player != null && mc.inGameHud != null) {
         mc.inGameHud.getChatHud().addMessage(Text.literal("\u00a78[\u00a7bMapDrawer\u00a78] \u00a7r" + text));
      }
   }

   private void notifyStatus(String text) {
      if ((Boolean)this.chatNoticeSetting.getValue() && mc.player != null && mc.inGameHud != null) {
         mc.inGameHud.getChatHud().addMessage(Text.literal("\u00a78[\u00a7bMapDrawer\u00a78] \u00a7c" + text));
      }
   }

   @Override
   public void onEnable() {
      this.painting = false;
      this.timeValue = 0L;
      this.mapArtImage = null;
      this.label = "";
      this.flagValue = (Boolean)this.colorPumpSetting.getValue();
      this.missingMapReported = false;
      this.missingBlockName = "";
      this.lastTooFarWarningTime = 0L;
      this.countValue = 0;
      this.placedBlockCount = 0;
      this.missingCheckTicker = 0;
      this.getPalette();

      try {
         Files.createDirectories(constantValue);
      } catch (IOException iOException) {
         lalahack.LaLaHack.LOGGER.debug("Failed to create MapDrawer directory {}", constantValue, iOException);
      }
   }

   @Override
   public void onDisable() {
      this.painting = false;
      this.mapArtImage = null;
      this.label = "";
      this.blockPos = null;
      this.direction = null;
      if (lalahack.LaLaHack.rotationManager != null) {
         lalahack.LaLaHack.rotationManager.cancel(this);
      }

      if (lalahack.LaLaHack.itemSwitchManager != null) {
         lalahack.LaLaHack.itemSwitchManager.revertOwned(this);
      }
   }

   @Override
   public String getDisplayInfo() {
      if (this.painting) {
         return "Paint " + this.placedBlockCount + "/" + this.countValue;
      } else {
         return this.mapArtImage == null ? null : (this.blockPos == null ? "Preview" : "Locked");
      }
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (!isNotInGame()) {
         this.loadImage();
         if (this.painting && this.mapArtImage != null && this.blockPos != null) {
            this.missingCheckTicker++;
            if (this.missingCheckTicker >= 20) {
               this.missingCheckTicker = 0;
               this.countMissingBlocks();
            }

            if (System.currentTimeMillis() >= this.timeValue) {
               int index = this.getRotateMode() == RotateMode.NONE ? (Integer)this.blocksPerTickSetting.getValue() : 1;
               int count = 0;
               ArrayList list = new ArrayList();

               for (int i = 0; i < index; i++) {
                  BlockPos pos = this.findBlockingPos(list);
                  if (pos == null) {
                     break;
                  }

                  Block block = this.findBlockFor(pos);
                  if (block != null) {
                     if (!this.isBlockVisibleFromPlayers(block)) {
                        String text = block.getName().getString();
                        if (!text.equals(this.missingBlockName)) {
                           this.missingBlockName = text;
                           this.notifyStatus(
                              "\u80cc\u5305\u7f3a\u5c11\u65b9\u5757: \u00a7e" + text + " \u00a7c! \u5efa\u9020\u6682\u505c\u7b49\u5f85\u8865\u8d27..."
                           );
                        }
                        break;
                     }

                     this.missingBlockName = "";
                     Direction dir = this.resolveDirection(pos);
                     if (dir != null) {
                        list.add(pos);
                        Vec3d vec = BlockUtil.getPlacementVec(pos, dir);
                        Runnable action = () -> this.placeBlockAt(pos, dir, block);
                        RotateMode rotateMode = this.getRotateMode();
                        switch (RotateModeSwitchMap42.intArray[rotateMode.ordinal()]) {
                           case 1:
                              lalahack.LaLaHack.rotationManager.rotateOnTick(AimRotation.fromVec(vec), 20, action);
                              break;
                           case 2:
                           case 3:
                              lalahack.LaLaHack.rotationManager.rotate(AimRotation.fromVec(vec), 20, action, rotateMode, this, () -> this.canPlaceAt(pos));
                              break;
                           case 4:
                              action.run();
                        }

                        count++;
                     }
                  }
               }

               if (count > 0) {
                  this.timeValue = System.currentTimeMillis() + (long)((Integer)this.placeDelaySetting.getValue()).intValue();
               }
            }
         }
      }
   }

   private boolean isBlockVisibleFromPlayers(Block block) {
      if (block != null && mc.player != null) {
         for (int i = 0; i < mc.player.getInventory().size(); i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack != null && stack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() == block) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private BlockPos findBlockingPos(List list) {
      if (mc.player != null && this.mapArtImage != null && this.blockPos != null) {
         Vec3d vec = mc.player.getEyePos();
         BlockPos pos = null;
         double value = 1.7976931348623157E308;
         BlockPos pos2 = null;
         double value2 = 1.7976931348623157E308;

         for (MapPixel mapPixel : this.mapArtImage.getListValue2()) {
            BlockPos pos3 = this.pixelToPos(this.blockPos, this.direction, mapPixel.getCountValue(), mapPixel.getCountValue2());
            if (!list.contains(pos3)) {
               Block block = this.resolvePixelBlock(mapPixel);
               if (mc.world.getBlockState(pos3).getBlock() != block && mc.world.getBlockState(pos3).isReplaceable()) {
                  double value3 = vec.squaredDistanceTo(Vec3d.ofCenter(pos3));
                  if (value3 < value2) {
                     value2 = value3;
                     pos2 = pos3;
                  }

                  if (value3 <= 25.0 && value3 < value) {
                     value = value3;
                     pos = pos3;
                  }
               }
            }
         }

         if (pos != null) {
            return pos;
         } else if (pos2 != null) {
            long now = System.currentTimeMillis();
            if (now - this.lastTooFarWarningTime > e) {
               this.lastTooFarWarningTime = now;
               double value4 = Math.sqrt(value2);
               this.notifyChat(
                  "\u00a7e\u7b49\u5f85\u4e2d... \u8ddd\u79bb\u4e0b\u4e00\u4e2a\u672a\u5efa\u65b9\u5757\u592a\u8fdc (\u7ea6 "
                     + String.format("%.1f", value4)
                     + "\u683c)\u3002\u8bf7\u671d\u7740\u672a\u94fa\u8bbe\u7684\u5730\u65b9\u8d70\uff01"
               );
            }

            return null;
         } else {
            if (this.painting) {
               this.painting = false;
               this.notifyChat(
                  "\u00a7a\ud83c\udf89 \u606d\u559c\uff01\u6574\u5e45\u5730\u56fe\u753b\u5df2 100% \u5b8c\u7f8e\u5efa\u9020\u5b8c\u6bd5\uff01\u5171\u5b8c\u6210 \u00a7e"
                     + this.countValue
                     + "\u00a7a \u4e2a\u65b9\u5757\u3002"
               );
            }

            return null;
         }
      } else {
         return null;
      }
   }

   private Block findBlockFor(BlockPos pos) {
      if (this.mapArtImage != null && this.blockPos != null) {
         Direction dir = this.direction.rotateYClockwise();
         int index = (pos.getX() - this.blockPos.getX()) * dir.getOffsetX()
            + (pos.getZ() - this.blockPos.getZ()) * dir.getOffsetZ();
         int index2 = (pos.getX() - this.blockPos.getX()) * this.direction.getOffsetX()
            + (pos.getZ() - this.blockPos.getZ()) * this.direction.getOffsetZ();
         int index3 = index + this.mapArtImage.getCountValue() / 2;
         if (index3 >= 0 && index3 < this.mapArtImage.getCountValue() && index2 >= 0 && index2 < this.mapArtImage.getCountValue2()) {
            MapPixel mapPixel = (MapPixel)this.mapArtImage.getListValue().get(index2 * this.mapArtImage.getCountValue() + index3);
            return this.resolvePixelBlock(mapPixel);
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private void countMissingBlocks() {
      if (this.mapArtImage != null && this.blockPos != null) {
         int count = 0;

         for (MapPixel mapPixel : this.mapArtImage.getListValue2()) {
            BlockPos pos = this.pixelToPos(this.blockPos, this.direction, mapPixel.getCountValue(), mapPixel.getCountValue2());
            Block block = this.resolvePixelBlock(mapPixel);
            if (mc.world.getBlockState(pos).getBlock() == block) {
               count++;
            }
         }

         this.placedBlockCount = count;
         this.countValue = this.mapArtImage.getListValue2().size();
      }
   }

   @Override
   public void onRender3D(Render3DEvent event) {
      if (!isNotInGame()) {
         this.loadImage();
         if (this.mapArtImage != null) {
            BlockPos pos = this.blockPos;
            Direction dir = this.direction;
            if (pos == null || dir == null) {
               pos = this.findBasePos();
               dir = this.getFacing();
            }

            if (pos != null && dir != null) {
               this.renderImage(event.getMatrices(), pos, dir);
               if ((Boolean)this.crosshairScannerSetting.getValue() && mc.player != null) {
                  BlockPos pos2 = this.findStartPos();
                  if (pos2 != null) {
                     Block block = this.findBlockFor(pos2);
                     if (block != null) {
                        String text = this.getBlockName(block);
                        mc.player
                           .sendMessage(Text.literal("\u00a7b[\u7784\u51c6\u5730\u56fe\u753b] \u00a7f\u9700\u8981\u653e\u7f6e: " + text), true);
                        this.renderPreview(event.getMatrices(), pos2);
                     }
                  }
               }
            }
         }
      }
   }

   private BlockPos findStartPos() {
      if (mc.player != null && this.mapArtImage != null && this.blockPos != null) {
         Vec3d vec = mc.player.getEyePos();
         Vec3d vec2 = mc.player.getRotationVec(1.0F).normalize();
         if (Math.abs(vec2.y) < 0.01) {
            return null;
         } else {
            double value = (double)this.blockPos.getY();
            double value2 = (value + 0.5 - vec.y) / vec2.y;
            if (!(value2 < 0.0) && !(value2 > 10.0)) {
               Vec3d vec3 = vec.add(vec2.multiply(value2));
               BlockPos pos = BlockPos.ofFloored(vec3.x, value, vec3.z);
               if (this.needsPlacementAt(pos)) {
                  Block block = this.findBlockFor(pos);
                  if (block != null && mc.world.getBlockState(pos).getBlock() != block) {
                     return pos;
                  }
               }

               return null;
            } else {
               return null;
            }
         }
      } else {
         return null;
      }
   }

   private boolean needsPlacementAt(BlockPos pos) {
      if (this.mapArtImage != null && this.blockPos != null) {
         Direction dir = this.direction.rotateYClockwise();
         int index = pos.getX() - this.blockPos.getX();
         int index2 = pos.getZ() - this.blockPos.getZ();
         int index3 = index * dir.getOffsetX() + index2 * dir.getOffsetZ();
         int index4 = index * this.direction.getOffsetX() + index2 * this.direction.getOffsetZ();
         int index5 = index3 + this.mapArtImage.getCountValue() / 2;
         if (index5 >= 0 && index5 < this.mapArtImage.getCountValue() && index4 >= 0 && index4 < this.mapArtImage.getCountValue2()) {
            MapPixel mapPixel = (MapPixel)this.mapArtImage.getListValue().get(index4 * this.mapArtImage.getCountValue() + index5);
            return mapPixel.isFlagValue();
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private void renderPreview(MatrixStack matrices, BlockPos pos) {
      Vec3d vec = mc.gameRenderer.getCamera().getCameraPos();
      double value = (double)pos.getX() - vec.x;
      double value2 = (double)pos.getY() - vec.y;
      double value3 = (double)pos.getZ() - vec.z;
      net.minecraft.client.util.math.MatrixStack.Entry entry = matrices.peek();
      BufferBuilder buffer = Tessellator.getInstance().begin(com.mojang.blaze3d.vertex.VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
      float value4 = (float)value - 0.005F;
      float value5 = (float)(value + 1.0) + 0.005F;
      float value6 = (float)value2 - 0.005F;
      float value7 = (float)(value2 + 1.0) + 0.005F;
      float value8 = (float)value3 - 0.005F;
      float value9 = (float)(value3 + 1.0) + 0.005F;
      buffer.vertex(entry.getPositionMatrix(), value4, value6, value8).color(1526689280);
      buffer.vertex(entry.getPositionMatrix(), value5, value6, value8).color(1526689280);
      buffer.vertex(entry.getPositionMatrix(), value5, value6, value9).color(1526689280);
      buffer.vertex(entry.getPositionMatrix(), value4, value6, value9).color(1526689280);
      buffer.vertex(entry.getPositionMatrix(), value4, value7, value8).color(1526689280);
      buffer.vertex(entry.getPositionMatrix(), value4, value7, value9).color(1526689280);
      buffer.vertex(entry.getPositionMatrix(), value5, value7, value9).color(1526689280);
      buffer.vertex(entry.getPositionMatrix(), value5, value7, value8).color(1526689280);
      buffer.vertex(entry.getPositionMatrix(), value4, value6, value8).color(1526689280);
      buffer.vertex(entry.getPositionMatrix(), value4, value7, value8).color(1526689280);
      buffer.vertex(entry.getPositionMatrix(), value5, value7, value8).color(1526689280);
      buffer.vertex(entry.getPositionMatrix(), value5, value6, value8).color(1526689280);
      buffer.vertex(entry.getPositionMatrix(), value4, value6, value9).color(1526689280);
      buffer.vertex(entry.getPositionMatrix(), value5, value6, value9).color(1526689280);
      buffer.vertex(entry.getPositionMatrix(), value5, value7, value9).color(1526689280);
      buffer.vertex(entry.getPositionMatrix(), value4, value7, value9).color(1526689280);
      buffer.vertex(entry.getPositionMatrix(), value4, value6, value8).color(1526689280);
      buffer.vertex(entry.getPositionMatrix(), value4, value6, value9).color(1526689280);
      buffer.vertex(entry.getPositionMatrix(), value4, value7, value9).color(1526689280);
      buffer.vertex(entry.getPositionMatrix(), value4, value7, value8).color(1526689280);
      buffer.vertex(entry.getPositionMatrix(), value5, value6, value8).color(1526689280);
      buffer.vertex(entry.getPositionMatrix(), value5, value7, value8).color(1526689280);
      buffer.vertex(entry.getPositionMatrix(), value5, value7, value9).color(1526689280);
      buffer.vertex(entry.getPositionMatrix(), value5, value6, value9).color(1526689280);
      RenderLayerRegistry.getFillRenderLayer(true).draw(buffer.end());
   }

   private String getBlockName(Block block) {
      if (block == null) {
         return "\u672a\u77e5\u65b9\u5757";
      } else if (block == Blocks.WHITE_WOOL) {
         return "\u00a7f\u767d\u8272\u7f8a\u6bdb";
      } else if (block == Blocks.ORANGE_WOOL) {
         return "\u00a76\u6a59\u8272\u7f8a\u6bdb";
      } else if (block == Blocks.MAGENTA_WOOL) {
         return "\u00a7d\u54c1\u7ea2\u8272\u7f8a\u6bdb";
      } else if (block == Blocks.LIGHT_BLUE_WOOL) {
         return "\u00a7b\u6de1\u84dd\u8272\u7f8a\u6bdb";
      } else if (block == Blocks.YELLOW_WOOL) {
         return "\u00a7e\u9ec4\u8272\u7f8a\u6bdb";
      } else if (block == Blocks.LIME_WOOL) {
         return "\u00a7a\u9ec4\u7eff\u8272\u7f8a\u6bdb";
      } else if (block == Blocks.PINK_WOOL) {
         return "\u00a7d\u7c89\u7ea2\u8272\u7f8a\u6bdb";
      } else if (block == Blocks.GRAY_WOOL) {
         return "\u00a78\u7070\u8272\u7f8a\u6bdb";
      } else if (block == Blocks.LIGHT_GRAY_WOOL) {
         return "\u00a77\u6de1\u7070\u8272\u7f8a\u6bdb";
      } else if (block == Blocks.CYAN_WOOL) {
         return "\u00a73\u9752\u8272\u7f8a\u6bdb";
      } else if (block == Blocks.PURPLE_WOOL) {
         return "\u00a75\u7d2b\u8272\u7f8a\u6bdb";
      } else if (block == Blocks.BLUE_WOOL) {
         return "\u00a79\u84dd\u8272\u7f8a\u6bdb";
      } else if (block == Blocks.BROWN_WOOL) {
         return "\u00a76\u68d5\u8272\u7f8a\u6bdb";
      } else if (block == Blocks.GREEN_WOOL) {
         return "\u00a72\u7eff\u8272\u7f8a\u6bdb";
      } else if (block == Blocks.RED_WOOL) {
         return "\u00a7c\u7ea2\u8272\u7f8a\u6bdb";
      } else if (block == Blocks.BLACK_WOOL) {
         return "\u00a70\u9ed1\u8272\u7f8a\u6bdb";
      } else if (block == Blocks.WHITE_TERRACOTTA) {
         return "\u00a7f\u767d\u8272\u9676\u74e6";
      } else if (block == Blocks.ORANGE_TERRACOTTA) {
         return "\u00a76\u6a59\u8272\u9676\u74e6";
      } else if (block == Blocks.MAGENTA_TERRACOTTA) {
         return "\u00a7d\u54c1\u7ea2\u8272\u9676\u74e6";
      } else if (block == Blocks.LIGHT_BLUE_TERRACOTTA) {
         return "\u00a7b\u6de1\u84dd\u8272\u9676\u74e6";
      } else if (block == Blocks.YELLOW_TERRACOTTA) {
         return "\u00a7e\u9ec4\u8272\u9676\u74e6";
      } else if (block == Blocks.LIME_TERRACOTTA) {
         return "\u00a7a\u9ec4\u7eff\u8272\u9676\u74e6";
      } else if (block == Blocks.PINK_TERRACOTTA) {
         return "\u00a7d\u7c89\u7ea2\u8272\u9676\u74e6";
      } else if (block == Blocks.GRAY_TERRACOTTA) {
         return "\u00a78\u7070\u8272\u9676\u74e6";
      } else if (block == Blocks.LIGHT_GRAY_TERRACOTTA) {
         return "\u00a77\u6de1\u7070\u8272\u9676\u74e6";
      } else if (block == Blocks.CYAN_TERRACOTTA) {
         return "\u00a73\u9752\u8272\u9676\u74e6";
      } else if (block == Blocks.PURPLE_TERRACOTTA) {
         return "\u00a75\u7d2b\u8272\u9676\u74e6";
      } else if (block == Blocks.BLUE_TERRACOTTA) {
         return "\u00a79\u84dd\u8272\u9676\u74e6";
      } else if (block == Blocks.BROWN_TERRACOTTA) {
         return "\u00a76\u68d5\u8272\u9676\u74e6";
      } else if (block == Blocks.GREEN_TERRACOTTA) {
         return "\u00a72\u7eff\u8272\u9676\u74e6";
      } else if (block == Blocks.RED_TERRACOTTA) {
         return "\u00a7c\u7ea2\u8272\u9676\u74e6";
      } else {
         return block == Blocks.BLACK_TERRACOTTA ? "\u00a70\u9ed1\u8272\u9676\u74e6" : block.getName().getString();
      }
   }

   private void renderImage(MatrixStack matrices, BlockPos pos, Direction dir) {
      Vec3d vec = mc.gameRenderer.getCamera().getCameraPos();
      Direction dir2 = dir.rotateYClockwise();
      int index = (Integer)this.previewRangeSetting.getValue();
      double value = (vec.x - (double)pos.getX()) * (double)dir2.getOffsetX()
         + (vec.z - (double)pos.getZ()) * (double)dir2.getOffsetZ();
      double value2 = (vec.x - (double)pos.getX()) * (double)dir.getOffsetX()
         + (vec.z - (double)pos.getZ()) * (double)dir.getOffsetZ();
      int index2 = this.mapArtImage.getCountValue() / 2;
      int index3 = Math.max(0, (int)Math.floor(value - (double)index) + index2);
      int index4 = Math.min(this.mapArtImage.getCountValue() - 1, (int)Math.ceil(value + (double)index) + index2);
      int index5 = Math.max(0, (int)Math.floor(value2 - (double)index));
      int index6 = Math.min(this.mapArtImage.getCountValue2() - 1, (int)Math.ceil(value2 + (double)index));
      if (index3 <= index4 && index5 <= index6) {
         net.minecraft.client.util.math.MatrixStack.Entry entry = matrices.peek();
         BufferBuilder buffer = Tessellator.getInstance().begin(com.mojang.blaze3d.vertex.VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
         boolean flag = false;
         double value3 = vec.x;
         double value4 = vec.y;
         double value5 = vec.z;
         double value6 = (double)pos.getY() + 0.999 - value4;
         int index7 = this.mapArtImage.getCountValue();

         for (int i = index5; i <= index6; i++) {
            int index8 = i * index7;

            for (int j = index3; j <= index4; j++) {
               MapPixel mapPixel = (MapPixel)this.mapArtImage.getListValue().get(index8 + j);
               if (mapPixel.isFlagValue()) {
                  int index9 = j - index2;
                  double value7 = (double)(pos.getX() + dir2.getOffsetX() * index9 + dir.getOffsetX() * i);
                  double value8 = (double)(pos.getZ() + dir2.getOffsetZ() * index9 + dir.getOffsetZ() * i);
                  double value9 = value7 + 0.5 - value3;
                  double value10 = value8 + 0.5 - value5;
                  if (!(value9 * value9 + value10 * value10 > (double)index * (double)index)) {
                     int index10 = 1207959552 | mapPixel.getCountValue3() << 16 | mapPixel.getCountValue4() << 8 | mapPixel.getCountValue5();
                     float value11 = (float)(value7 - value3);
                     float value12 = value11 + 1.0F;
                     float value13 = (float)(value8 - value5);
                     float value14 = value13 + 1.0F;
                     buffer.vertex(entry.getPositionMatrix(), value11, (float)value6, value13).color(index10);
                     buffer.vertex(entry.getPositionMatrix(), value11, (float)value6, value14).color(index10);
                     buffer.vertex(entry.getPositionMatrix(), value12, (float)value6, value14).color(index10);
                     buffer.vertex(entry.getPositionMatrix(), value12, (float)value6, value13).color(index10);
                     flag = true;
                  }
               }
            }
         }

         if (flag) {
            RenderLayerRegistry.getFillRenderLayer(true).draw(buffer.end());
         }
      }
   }

   private Block resolvePixelBlock(MapPixel mapPixel) {
      return this.getPalette() == BlockPalette.WOOL ? mapPixel.getBlock2() : mapPixel.getBlock3();
   }

   public boolean tickBuild() {
      this.loadImage();
      if (this.mapArtImage != null && !isNotInGame()) {
         this.blockPos = this.findBasePos();
         this.direction = this.getFacing();
         this.notifyChat(
            "\u00a77\u5df2\u9501\u5b9a\u5efa\u9020\u539f\u70b9: \u00a7f" + this.blockPos.toShortString() + " \u00a77\u671d\u5411: \u00a7f" + this.direction
         );
         this.countMissingBlocks();
         return this.blockPos != null && this.direction != null;
      } else {
         return false;
      }
   }

   public void resetState() {
      this.blockPos = null;
      this.direction = null;
      this.painting = false;
      if (lalahack.LaLaHack.rotationManager != null) {
         lalahack.LaLaHack.rotationManager.cancel(this);
      }

      this.notifyChat("\u00a77\u5df2\u89e3\u9501\u539f\u70b9\uff0c\u9884\u89c8\u6846\u8ddf\u968f\u89c6\u89d2\u3002");
   }

   public boolean tickPreview() {
      this.loadImage();
      if (this.mapArtImage == null || isNotInGame()) {
         this.notifyStatus("\u672a\u52a0\u8f7d\u4efb\u4f55\u5730\u56fe\u6587\u4ef6\uff0c\u8bf7\u68c0\u67e5 MapName \u8bbe\u7f6e\uff01");
         return false;
      } else if (this.blockPos == null && !this.tickBuild()) {
         return false;
      } else {
         this.painting = true;
         this.timeValue = 0L;
         this.missingBlockName = "";
         this.countMissingBlocks();
         String text = String.valueOf(this.getPalette());
         int index = this.countValue;
         int index2 = this.placedBlockCount;
         String text2 = text;
         this.notifyChat("\u00a7a\u5f00\u59cb\u5237\u6f06! \u6a21\u5f0f: \u00a7e" + text2 + "\u00a7a, \u5f53\u524d\u8fdb\u5ea6: \u00a7e" + index2 + "/" + index);
         return true;
      }
   }

   public void stopBuild() {
      this.painting = false;
      if (lalahack.LaLaHack.rotationManager != null) {
         lalahack.LaLaHack.rotationManager.cancel(this);
      }

      if (lalahack.LaLaHack.itemSwitchManager != null) {
         lalahack.LaLaHack.itemSwitchManager.revertOwned(this);
      }

      this.notifyChat("\u00a7c\u5efa\u9020\u5df2\u624b\u52a8\u7ec8\u6b62\u3002");
   }

   public boolean isFlagValue2() {
      return this.painting;
   }

   private void loadImage() {
      String text = this.mapNameSetting.getValue() == null ? "" : ((String)this.mapNameSetting.getValue()).trim();
      boolean flag = (Boolean)this.colorPumpSetting.getValue();
      if (!text.equals(this.label) || flag != this.flagValue) {
         this.mapArtImage = null;
         this.label = text;
         this.flagValue = flag;
         this.blockPos = null;
         this.direction = null;
         this.painting = false;
         this.missingMapReported = false;
         if (!text.isEmpty()) {
            Path path = constantValue.resolve(text + ".map").normalize();
            if (path.startsWith(constantValue) && Files.isRegularFile(path)) {
               try {
                  this.mapArtImage = MapArtImage.loadFromPath(path, flag);
                  if (this.mapArtImage.getCountValue() * this.mapArtImage.getCountValue2() > 4194304) {
                     throw new IOException("map is too large");
                  }

                  this.countValue = this.mapArtImage.getListValue2().size();
                  int index = this.mapArtImage.getCountValue();
                  int index2 = this.mapArtImage.getCountValue2();
                  int index3 = this.countValue;
                  int index4 = index2;
                  int index5 = index;
                  this.notifyChat(
                     "\u00a7a\u6210\u529f\u8f7d\u5165\u5730\u56fe: \u00a7f"
                        + text
                        + " \u00a77("
                        + index5
                        + "x"
                        + index4
                        + ", \u6709\u6548\u65b9\u5757: "
                        + index3
                        + ")"
                  );
               } catch (Exception cause) {
                  lalahack.LaLaHack.LOGGER.debug("Failed to read MapDrawer map {}", path, cause);
                  this.reportStatus(text);
               }
            } else {
               this.reportStatus(text);
            }
         }
      }
   }

   private void reportStatus(String text) {
      if (!this.missingMapReported) {
         this.missingMapReported = true;
         this.notifyStatus("\u627e\u4e0d\u5230\u5730\u56fe\u6587\u4ef6: " + text + ".map (\u8def\u5f84: .minecraft/lalahack/maps/)");
      }
   }

   private BlockPos findBasePos() {
      if (mc.player == null) {
         return null;
      } else {
         Direction dir = this.getFacing();
         return mc.player.getBlockPos().offset(dir, 3);
      }
   }

   private Direction getFacing() {
      return mc.player == null ? Direction.NORTH : Direction.fromHorizontalDegrees((double)mc.player.getYaw());
   }

   private BlockPos pixelToPos(BlockPos pos, Direction dir, int index, int index2) {
      Direction dir2 = dir.rotateYClockwise();
      int index3 = index - this.mapArtImage.getCountValue() / 2;
      return pos.offset(dir2, index3).offset(dir, index2);
   }

   private void placeAt(BlockPos pos, Direction dir, Block block) {
      if (this.painting && this.isSamePos(pos)) {
         SwitchMode switchMode = this.getSwitchMode();
         if (lalahack.LaLaHack.itemSwitchManager != null) {
            SwitchResult switchResult = lalahack.LaLaHack.itemSwitchManager.switchItem(stack -> MapDrawerModule.isMatchingBlockItem(block, stack), switchMode, this);
            if (switchResult.isSuccess()) {
               try {
                  BlockUtil.tryPlaceBlock(pos, false, Hand.MAIN_HAND, (Boolean)this.packetPlaceSetting.getValue(), dir);
               } finally {
                  lalahack.LaLaHack.itemSwitchManager.revertSwitch(switchResult);
               }
            }
         }
      }
   }

   private boolean isSamePos(BlockPos pos) {
      return this.painting && this.blockPos != null && mc.world.getBlockState(pos).isReplaceable();
   }

   private Direction resolveDirection(BlockPos pos) {
      return BlockUtil.resolvePlaceDirection(pos, Direction.DOWN, 6.0) != null ? Direction.DOWN : BlockUtil.findDirection(pos, 6.0);
   }

   private RotateMode getRotateMode() {
      RotateMode7 rotateMode7 = (RotateMode7)this.rotateModeSetting.getValue();
      return rotateMode7 != RotateMode7.DEFAULT ? rotateMode7.toRotateMode() : AntiCheatModule.getRotateMode();
   }

   private SwitchMode getSwitchMode() {
      SwitchMode13 switchMode13 = (SwitchMode13)this.switchModeSetting.getValue();
      return switchMode13 != SwitchMode13.DEFAULT ? switchMode13.toSwitchMode() : AntiCheatModule.getSwitchMode();
   }

   public static double[] srgbToLinear(int index, int index2, int index3) {
      double value = (double)index / 255.0;
      double value2 = (double)index2 / 255.0;
      double value3 = (double)index3 / 255.0;
      value = value > 0.04045 ? Math.pow((value + 0.055) / 1.055, 2.4) : value / 12.92;
      value2 = value2 > 0.04045 ? Math.pow((value2 + 0.055) / 1.055, 2.4) : value2 / 12.92;
      value3 = value3 > 0.04045 ? Math.pow((value3 + 0.055) / 1.055, 2.4) : value3 / 12.92;
      value *= 100.0;
      value2 *= 100.0;
      value3 *= 100.0;
      double value4 = value * 0.4124 + value2 * 0.3576 + value3 * 0.1805;
      double value5 = value * 0.2126 + value2 * 0.7152 + value3 * 0.0722;
      double value6 = value * 0.0193 + value2 * 0.1192 + value3 * 0.9505;
      double value7 = value4 / 95.047;
      double value8 = value5 / 100.0;
      double value9 = value6 / 108.883;
      value7 = value7 > 0.008856 ? Math.pow(value7, 0.3333333333333333) : 7.787 * value7 + 0.13793103448275862;
      value8 = value8 > 0.008856 ? Math.pow(value8, 0.3333333333333333) : 7.787 * value8 + 0.13793103448275862;
      value9 = value9 > 0.008856 ? Math.pow(value9, 0.3333333333333333) : 7.787 * value9 + 0.13793103448275862;
      double value10 = 116.0 * value8 - 16.0;
      double value11 = 500.0 * (value7 - value8);
      double value12 = 200.0 * (value8 - value9);
      return new double[]{value10, value11, value12};
   }

   private static double colorDistance(double value, double value2, double value3, double value4, double value5, double value6) {
      double value7 = (value + value4) / 2.0;
      double value8 = Math.sqrt(value2 * value2 + value3 * value3);
      double value9 = Math.sqrt(value5 * value5 + value6 * value6);
      double value10 = (value8 + value9) / 2.0;
      double value11 = 0.5 * (1.0 - Math.sqrt(Math.pow(value10, 7.0) / (Math.pow(value10, 7.0) + Math.pow(25.0, 7.0))));
      double value12 = value2 * (1.0 + value11);
      double value13 = value5 * (1.0 + value11);
      double value14 = Math.sqrt(value12 * value12 + value3 * value3);
      double value15 = Math.sqrt(value13 * value13 + value6 * value6);
      double value16 = (value14 + value15) / 2.0;
      double value17 = Math.toDegrees(Math.atan2(value3, value12));
      if (value17 < 0.0) {
         value17 += 360.0;
      }

      double value18 = Math.toDegrees(Math.atan2(value6, value13));
      if (value18 < 0.0) {
         value18 += 360.0;
      }

      double value19;
      if (Math.abs(value17 - value18) > 180.0) {
         value19 = (value17 + value18 + 360.0) / 2.0;
      } else {
         value19 = (value17 + value18) / 2.0;
      }

      double value20 = 1.0
         - 0.17 * Math.cos(Math.toRadians(value19 - 30.0))
         + 0.24 * Math.cos(Math.toRadians(2.0 * value19))
         + 0.32 * Math.cos(Math.toRadians(3.0 * value19 + 6.0))
         - 0.2 * Math.cos(Math.toRadians(4.0 * value19 - 63.0));
      double value21 = value18 - value17;
      if (Math.abs(value21) > 180.0) {
         if (value18 <= value17) {
            value21 += 360.0;
         } else {
            value21 -= 360.0;
         }
      }

      double value22 = value4 - value;
      double value23 = value15 - value14;
      double value24 = 2.0 * Math.sqrt(value14 * value15) * Math.sin(Math.toRadians(value21 / 2.0));
      double value25 = 3.0;
      double value26 = 1.0;
      double value27 = 1.0;
      double value28 = 1.0 + 0.015 * Math.pow(value7 - 50.0, 2.0) / Math.sqrt(20.0 + Math.pow(value7 - 50.0, 2.0));
      double value29 = 1.0 + 0.045 * value16;
      double value30 = 1.0 + 0.015 * value16 * value20;
      double value31 = 30.0 * Math.exp(-Math.pow((value19 - 275.0) / 25.0, 2.0));
      double value32 = 2.0 * Math.sqrt(Math.pow(value16, 7.0) / (Math.pow(value16, 7.0) + Math.pow(25.0, 7.0)));
      double value33 = -Math.sin(Math.toRadians(2.0 * value31)) * value32;
      return Math.sqrt(
         Math.pow(value22 / (value25 * value28), 2.0)
            + Math.pow(value23 / (value26 * value29), 2.0)
            + Math.pow(value24 / (value27 * value30), 2.0)
            + value33 * (value23 / (value26 * value29)) * (value24 / (value27 * value30))
      );
   }

   public static WhiteOrangeKind2 matchWhiteOrange(double value, double value2, double value3) {
      double[] values = srgbToLinear((int)value, (int)value2, (int)value3);
      WhiteOrangeKind2 whiteOrangeKind2 = WhiteOrangeKind2.WHITE;
      double value4 = 1.7976931348623157E308;

      for (WhiteOrangeKind2 whiteOrangeKind22 : WhiteOrangeKind2.values()) {
         double value5 = colorDistance(values[0], values[1], values[2], whiteOrangeKind22.ratio, whiteOrangeKind22.linearGreen, whiteOrangeKind22.linearBlue);
         if (value5 < value4) {
            value4 = value5;
            whiteOrangeKind2 = whiteOrangeKind22;
         }
      }

      return whiteOrangeKind2;
   }

   public static LhDyeColor matchDyeColor(double value, double value2, double value3) {
      double[] values = srgbToLinear((int)value, (int)value2, (int)value3);
      LhDyeColor lhDyeColor = LhDyeColor.WHITE;
      double value4 = 1.7976931348623157E308;

      for (LhDyeColor lhDyeColor2 : LhDyeColor.values()) {
         double value5 = colorDistance(values[0], values[1], values[2], lhDyeColor2.ratio, lhDyeColor2.labA, lhDyeColor2.labB);
         if (value5 < value4) {
            value4 = value5;
            lhDyeColor = lhDyeColor2;
         }
      }

      return lhDyeColor;
   }

   public static int[] rgbToHsv(int index, int index2, int index3) {
      int index4 = Math.max(index, Math.max(index2, index3));
      int index5 = Math.min(index, Math.min(index2, index3));
      int index6 = index4 - index5;
      if (index6 < 8) {
         return new int[]{index, index2, index3};
      } else {
         double value = (double)index6 / (double)index4;
         double value2 = (double)index4 / 255.0;
         if (value2 > 0.6 && value < 0.35) {
            double value3 = 1.8;
            int index7 = (int)Math.max(0.0, Math.min(255.0, (double)index4 - (double)(index4 - index) * value3));
            int index8 = (int)Math.max(0.0, Math.min(255.0, (double)index4 - (double)(index4 - index2) * value3));
            int index9 = (int)Math.max(0.0, Math.min(255.0, (double)index4 - (double)(index4 - index3) * value3));
            return new int[]{index7, index8, index9};
         } else {
            return new int[]{index, index2, index3};
         }
      }
   }

   public static double[][] deepCopy(double[][] value) {
      double[][] value2 = new double[value.length][];

      for (int i = 0; i < value.length; i++) {
         value2[i] = (double[])value[i].clone();
      }

      return value2;
   }

   public static void drawCircle(
      double[][] value, double[][] value2, double[][] value3, int index, int index2, int index3, int index4, double value4, double value5, double value6
   ) {
      accumulatePixel(value, value2, value3, index + 1, index2, index3, index4, value4 * 7.0 / 16.0, value5 * 7.0 / 16.0, value6 * 7.0 / 16.0);
      accumulatePixel(value, value2, value3, index - 1, index2 + 1, index3, index4, value4 * 3.0 / 16.0, value5 * 3.0 / 16.0, value6 * 3.0 / 16.0);
      accumulatePixel(value, value2, value3, index, index2 + 1, index3, index4, value4 * 5.0 / 16.0, value5 * 5.0 / 16.0, value6 * 5.0 / 16.0);
      accumulatePixel(value, value2, value3, index + 1, index2 + 1, index3, index4, value4 * 1.0 / 16.0, value5 * 1.0 / 16.0, value6 * 1.0 / 16.0);
   }

   private static void accumulatePixel(
      double[][] value, double[][] value2, double[][] value3, int index, int index2, int index3, int index4, double value4, double value5, double value6
   ) {
      if (index >= 0 && index < index3 && index2 >= 0 && index2 < index4) {
         value[index2][index] = value[index2][index] + value4;
         value2[index2][index] = value2[index2][index] + value5;
         value3[index2][index] = value3[index2][index] + value6;
      }
   }

   private static boolean isMatchingBlockItem(Block block, ItemStack stack) {
      return stack != null && stack.getItem() instanceof BlockItem blockItem2 && blockItem2.getBlock() == block;
   }

   private boolean canPlaceAt(BlockPos pos) {
      return this.painting && this.isSamePos(pos);
   }

   private void placeBlockAt(BlockPos pos, Direction dir, Block block) {
      this.placeAt(pos, dir, block);
   }

   static {
      long time = 3352093832032878876L;
      long time2 = 3352093832032881316L;
      byte value = -1;
   }
}
