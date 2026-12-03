package lalahack.core.game;

import bichi.event.system.Subscribe;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction.Type;
import org.jetbrains.annotations.Nullable;
import lalahack.api.events.lifecycle.ClientTickEvent;
import lalahack.api.runtime.Globals;
import lalahack.mod.modules.movement.HoleSnapModule;
import lalahack.mod.modules.movement.TeleportModule;
import lalahack.mod.modules.render.HoleESPModule;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.combat.placement.HoleKind;
import lalahack.mod.settings.enums.ui.Configurable;
import lalahack.util.entity.world.HoleInfo;
public class HoleManager extends Configurable {
   private final List<HoleInfo> listValue = new ArrayList<>();
   private final net.minecraft.util.math.BlockPos.Mutable mutable = new net.minecraft.util.math.BlockPos.Mutable();

   public HoleManager() {
      Globals.eventBus.register(this);
   }

   @Subscribe
   private void onClientTickScan(ClientTickEvent event) {
      this.listValue.clear();
      if (mc.player != null && mc.world != null) {
         if (this.isAnyConsumerActive()) {
            double value = mc.player.getX();
            double value2 = mc.player.getY();
            double value3 = mc.player.getZ();

            for (int i = -15; i <= 15; i++) {
               for (int j = -15; j < 15; j++) {
                  for (int k = -15; k <= 15; k++) {
                     this.mutable.set(value + (double)i, value2 + (double)j, value3 + (double)k);
                     HoleInfo holeInfo = this.detectHole(this.mutable);
                     if (holeInfo != null) {
                        this.listValue.add(holeInfo);
                     }
                  }
               }
            }
         }
      }
   }

   private boolean isAnyConsumerActive() {
      return lalahack.LaLaHack.moduleManager == null
         ? true
         : this.isModuleEnabled(HoleESPModule.class) || this.isModuleEnabled(HoleSnapModule.class) || this.isModuleEnabled(TeleportModule.class);
   }

   private boolean isModuleEnabled(Class type) {
      Module module = lalahack.LaLaHack.moduleManager.getModule(type);
      return module != null && module.isEnabled();
   }

   public boolean isSuitableHoleArea(BlockPos pos) {
      if (mc.player == null || mc.world == null) {
         return false;
      } else if (!mc.world.getBlockState(pos).isAir()) {
         return false;
      } else {
         for (int i = 1; i <= 3; i++) {
            if (!mc.world.getBlockState(pos.up(i)).isAir()) {
               return false;
            }
         }

         int index = mc.player.getBlockPos().getY();
         return index - 1 > pos.getY() && !mc.world.getBlockState(pos.up(4)).isAir()
            ? false
            : index - 2 <= pos.getY() || mc.world.getBlockState(pos.up(5)).isAir();
      }
   }

   @Nullable
   public HoleInfo detectHole(BlockPos pos) {
      if (mc.world.getBlockState(pos).getBlock() != Blocks.AIR) {
         return null;
      } else {
         HoleKind holeKind = this.classifyHole(pos, 1, 1);
         if (holeKind != null) {
            return new HoleInfo(pos.toImmutable(), holeKind, 1, 1);
         } else {
            for (Direction dir : new Direction[]{Direction.EAST, Direction.SOUTH}) {
               if (mc.world.getBlockState(pos.offset(dir)).getBlock() == Blocks.AIR) {
                  holeKind = this.classifyHole(pos, dir.getOffsetX() == 0 ? 1 : 2, dir.getOffsetZ() == 0 ? 1 : 2);
                  if (holeKind != null) {
                     return new HoleInfo(pos.toImmutable(), holeKind, dir.getOffsetX() == 0 ? 1 : 2, dir.getOffsetZ() == 0 ? 1 : 2);
                  }
               }
            }

            return null;
         }
      }
   }

   private HoleKind classifyHole(BlockPos pos, int index, int index2) {
      boolean flag = true;

      for (int i = 0; i < index; i++) {
         for (int j = 0; j < index2; j++) {
            BlockPos pos2 = pos.add(i, 0, j);
            Block block = mc.world.getBlockState(pos2.down()).getBlock();
            if (block != Blocks.OBSIDIAN && block != Blocks.BEDROCK) {
               return null;
            }

            if (!mc.world.getBlockState(pos2.up()).isAir()) {
               return null;
            }

            if (mc.world.getBlockState(pos2).getBlock() != Blocks.AIR) {
               return null;
            }

            if (block == Blocks.OBSIDIAN) {
               flag = false;
            }

            for (Direction dir : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
               BlockPos pos3 = pos2.offset(dir);
               if (pos3.getX() < pos.getX()
                  || pos3.getX() >= pos.getX() + index
                  || pos3.getZ() < pos.getZ()
                  || pos3.getZ() >= pos.getZ() + index2) {
                  Block block2 = mc.world.getBlockState(pos3).getBlock();
                  if (block2 == Blocks.OBSIDIAN) {
                     flag = false;
                  } else if (block2 != Blocks.BEDROCK) {
                     return null;
                  }
               }
            }
         }
      }

      if (index == 2 && index2 == 2) {
         return flag ? HoleKind.WIDE_SAFE : HoleKind.WIDE_UNSAFE;
      } else if (index != 2 && index2 != 2) {
         return flag ? HoleKind.SAFE : HoleKind.UNSAFE;
      } else {
         return flag ? HoleKind.LONG_SAFE : HoleKind.LONG_UNSAFE;
      }
   }

   public List<HoleInfo> getListValue() {
      return this.listValue;
   }

   public boolean isKnownHole(BlockPos pos) {
      return this.listValue.stream().anyMatch(hole -> isHoleAt(pos, hole));
   }

   private static boolean isHoleAt(BlockPos pos, HoleInfo holeInfo) {
      return holeInfo.getBlockPos().equals(pos);
   }
}
