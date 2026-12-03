package lalahack.mod.modules.render;

import bichi.event.system.Subscribe;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.awt.Color;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.DonkeyEntity;
import net.minecraft.entity.passive.MuleEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack.Entry;
import lalahack.api.events.render.Render3DEvent;
import lalahack.core.render.RenderLayerRegistry;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.types.settings.Setting;
public class TracersModule extends Module {
   public final Setting<Boolean> itemSetting = this.addBoolean("Item", false);
   public final Setting<Color> itemColorSetting = this.addColor("ItemColor", 255, 255, 255, 100);
   public final Setting<Boolean> playerSetting = this.addBoolean("Player", true);
   public final Setting<Color> playerColorSetting = this.addColor("PlayerColor", 255, 255, 255, 100);
   public final Setting<Boolean> chestSetting = this.addBoolean("Chest", false);
   public final Setting<Color> chestColorSetting = this.addColor("ChestColor", 255, 255, 255, 100);
   public final Setting<Boolean> enderChestSetting = this.addBoolean("EnderChest", false);
   public final Setting<Color> enderChestColorSetting = this.addColor("EnderChestColor", 255, 100, 255, 100);
   public final Setting<Boolean> shulkerBoxSetting = this.addBoolean("ShulkerBox", false);
   public final Setting<Color> shulkerBoxColorSetting = this.addColor("ShulkerBoxColor", 15, 255, 255, 100);
   public final Setting<Boolean> donkeySetting = this.addBoolean("Donkey", true);
   public final Setting<Color> donkeyColorSetting = this.addColor("DonkeyColor", 139, 90, 43, 100);
   public final Setting<Boolean> netherPortalSetting = this.addBoolean("NetherPortal", true);
   public final Setting<Color> netherPortalColorSetting = this.addColor("NetherPortalColor", 150, 50, 250, 100);
   private final Set<BlockPos> trackedPositions = new HashSet();
   private int countValue = -1;

   public TracersModule() {
      super("Tracers", "Draws lines to nearby items, players and storage", Category.RENDER);
      this.itemColorSetting.setParent(this.itemSetting);
      this.itemColorSetting.setVisibility(this::itemColorVisible);
      this.playerColorSetting.setParent(this.playerSetting);
      this.playerColorSetting.setVisibility(this::playerColorVisible);
      this.chestColorSetting.setParent(this.chestSetting);
      this.chestColorSetting.setVisibility(this::chestColorVisible);
      this.enderChestColorSetting.setParent(this.enderChestSetting);
      this.enderChestColorSetting.setVisibility(this::enderChestColorVisible);
      this.shulkerBoxColorSetting.setParent(this.shulkerBoxSetting);
      this.shulkerBoxColorSetting.setVisibility(this::shulkerBoxColorVisible);
      this.donkeyColorSetting.setParent(this.donkeySetting);
      this.donkeyColorSetting.setVisibility(this::donkeyColorVisible);
      this.netherPortalColorSetting.setParent(this.netherPortalSetting);
      this.netherPortalColorSetting.setVisibility(this::netherPortalColorVisible);
   }

   @Subscribe
   @Override
   public void onRender3D(Render3DEvent event) {
      if (!isNotInGame()) {
         mc.options.getBobView().setValue(false);
         if ((Boolean)this.itemSetting.getValue() || (Boolean)this.playerSetting.getValue() || (Boolean)this.donkeySetting.getValue()) {
            for (Entity entity : mc.world.getEntities()) {
               if (entity instanceof ItemEntity && (Boolean)this.itemSetting.getValue()) {
                  this.drawTracer(event, entity.getEntityPos(), (Color)this.itemColorSetting.getValue());
               } else if (entity instanceof PlayerEntity && (Boolean)this.playerSetting.getValue() && entity != mc.player) {
                  this.drawTracer(event, entity.getEntityPos(), (Color)this.playerColorSetting.getValue());
               } else if ((entity instanceof DonkeyEntity || entity instanceof MuleEntity) && (Boolean)this.donkeySetting.getValue()) {
                  this.drawTracer(event, entity.getEntityPos(), (Color)this.donkeyColorSetting.getValue());
               }
            }
         }

         for (BlockEntity blockEntity : this.collectTrackedBlockEntities()) {
            if (blockEntity instanceof ChestBlockEntity && (Boolean)this.chestSetting.getValue()) {
               this.drawTracer(event, Vec3d.ofCenter(blockEntity.getPos()), (Color)this.chestColorSetting.getValue());
            } else if (blockEntity instanceof EnderChestBlockEntity && (Boolean)this.enderChestSetting.getValue()) {
               this.drawTracer(event, Vec3d.ofCenter(blockEntity.getPos()), (Color)this.enderChestColorSetting.getValue());
            } else if (blockEntity instanceof ShulkerBoxBlockEntity && (Boolean)this.shulkerBoxSetting.getValue()) {
               this.drawTracer(event, Vec3d.ofCenter(blockEntity.getPos()), (Color)this.shulkerBoxColorSetting.getValue());
            }
         }

         if ((Boolean)this.netherPortalSetting.getValue()) {
            if (mc.player.age % 40 == 0 && mc.player.age != this.countValue) {
               this.countValue = mc.player.age;
               this.trackedPositions.clear();
               BlockPos pos = mc.player.getBlockPos();
               byte value = 32;

               for (int i = -32; i <= value; i++) {
                  for (int j = -32; j <= value; j++) {
                     for (int k = -32; k <= value; k++) {
                        BlockPos pos2 = pos.add(i, j, k);
                        if (mc.world.getBlockState(pos2).isOf(Blocks.NETHER_PORTAL)) {
                           this.trackedPositions.add(pos2.toImmutable());
                        }
                     }
                  }
               }
            }

            for (BlockPos pos3 : this.trackedPositions) {
               this.drawTracer(event, Vec3d.ofCenter(pos3), (Color)this.netherPortalColorSetting.getValue());
            }
         }
      }
   }

   private Set<BlockEntity> collectTrackedBlockEntities() {
      HashSet<BlockEntity> set = new HashSet<>();
      int index = Math.max(2, Math.min(mc.options.getClampedViewDistance(), 32));
      ChunkPos chunkPos = mc.player.getChunkPos();

      for (int i = -index; i <= index; i++) {
         for (int j = -index; j <= index; j++) {
            WorldChunk worldChunk = mc.world.getChunkManager().getChunk(chunkPos.x + i, chunkPos.z + j, ChunkStatus.FULL, false);
            if (worldChunk != null && !worldChunk.isEmpty()) {
               set.addAll(worldChunk.getBlockEntities().values());
            }
         }
      }

      return set;
   }

   private void drawTracer(Render3DEvent event, Vec3d vec, Color color) {
      float value = event.getAmount();
      Vec3d vec2 = mc.getEntityRenderDispatcher().camera.getCameraPos();
      Vec3d vec3 = vec2.add(
         Vec3d.fromPolar(mc.player.getLerpedPitch(value), mc.player.getLerpedYaw(value)).multiply(0.2)
      );
      BufferBuilder buffer = Tessellator.getInstance().begin(com.mojang.blaze3d.vertex.VertexFormat.DrawMode.LINES, VertexFormats.POSITION_COLOR_NORMAL_LINE_WIDTH);
      net.minecraft.client.util.math.MatrixStack.Entry entry = event.getMatrices().peek();
      int index = color.getRGB();
      float value2 = (float)(vec3.x - vec.x);
      float value3 = (float)(vec3.y - vec.y);
      float value4 = (float)(vec3.z - vec.z);
      buffer.vertex(
            entry, (float)(vec.x - vec2.x), (float)(vec.y - vec2.y), (float)(vec.z - vec2.z)
         )
         .color(index)
         .normal(entry, value2, value3, value4)
         .lineWidth(1.0F);
      buffer.vertex(
            entry, (float)(vec3.x - vec2.x), (float)(vec3.y - vec2.y), (float)(vec3.z - vec2.z)
         )
         .color(index)
         .normal(entry, value2, value3, value4)
         .lineWidth(1.0F);
      RenderLayerRegistry.getRenderLayer3().draw(buffer.end());
   }

   private boolean netherPortalColorVisible(Color color) {
      return (Boolean)this.netherPortalSetting.getValue() && this.netherPortalSetting.isAvailable();
   }

   private boolean donkeyColorVisible(Color color) {
      return (Boolean)this.donkeySetting.getValue() && this.donkeySetting.isAvailable();
   }

   private boolean shulkerBoxColorVisible(Color color) {
      return (Boolean)this.shulkerBoxSetting.getValue() && this.shulkerBoxSetting.isAvailable();
   }

   private boolean enderChestColorVisible(Color color) {
      return (Boolean)this.enderChestSetting.getValue() && this.enderChestSetting.isAvailable();
   }

   private boolean chestColorVisible(Color color) {
      return (Boolean)this.chestSetting.getValue() && this.chestSetting.isAvailable();
   }

   private boolean playerColorVisible(Color color) {
      return (Boolean)this.playerSetting.getValue() && this.playerSetting.isAvailable();
   }

   private boolean itemColorVisible(Color color) {
      return (Boolean)this.itemSetting.getValue() && this.itemSetting.isAvailable();
   }
}
