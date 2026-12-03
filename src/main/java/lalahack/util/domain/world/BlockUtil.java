package lalahack.util.domain.world;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import mixin.render.AccessorClientLevel;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult.Success;
import net.minecraft.util.ActionResult.SwingSource;
import net.minecraft.entity.effect.StatusEffectUtil;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.thrown.ExperienceBottleEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.block.AnvilBlock;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.BeaconBlock;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;
import net.minecraft.block.BrewingStandBlock;
import net.minecraft.block.ButtonBlock;
import net.minecraft.block.CraftingTableBlock;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.EnchantingTableBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.util.math.Direction;
import net.minecraft.block.AbstractFurnaceBlock;
import net.minecraft.block.HopperBlock;
import net.minecraft.util.math.Box;
import net.minecraft.block.LeverBlock;
import net.minecraft.block.LoomBlock;
import net.minecraft.block.NoteBlock;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.block.BlockState;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.block.BarrelBlock;
import net.minecraft.block.CartographyTableBlock;
import net.minecraft.block.GrindstoneBlock;
import net.minecraft.block.LecternBlock;
import net.minecraft.block.SmithingTableBlock;
import net.minecraft.block.StonecutterBlock;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.block.AbstractChestBlock;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.PendingUpdateManager;
import net.minecraft.block.ChiseledBookshelfBlock;
import net.minecraft.block.CrafterBlock;
import lalahack.api.platform.ZkmNameDecryptor;
import lalahack.api.runtime.Globals;
import lalahack.mod.modules.client.AntiCheatModule;
import lalahack.mod.modules.render.PlaceRenderModule;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.combat.rotation.swing.SwingMode7;
import lalahack.util.entity.combat.PlacementTarget;
import lalahack.util.entity.inventory.EnchantmentUtil;
import lalahack.util.misc.support.SwingDirectionSwitchMap;
import lalahack.util.types.settings.Setting;
public class BlockUtil implements Globals {
   public static boolean hasInteractionOutline(BlockPos pos, BlockState state) {
      return !mc.player.isCreative() && state.getHardness(mc.world, pos) < 0.0F
         ? false
         : state.getOutlineShape(mc.world, pos) != VoxelShapes.empty();
   }

   public static boolean isPlaceable(BlockPos pos, boolean flag) {
      if (!mc.world.getBlockState(pos).isReplaceable()) {
         return false;
      } else {
         Iterator iterator = mc.world.getEntitiesByClass(Entity.class, new Box(pos), BlockUtil::isBlockingEntity).iterator();
         if (iterator.hasNext()) {
            Entity entity = (Entity)iterator.next();
            return entity instanceof PlayerEntity ? false : !flag;
         } else {
            return true;
         }
      }
   }

   public static boolean breakBlock(BlockPos pos) {
      if (!hasInteractionOutline(pos, mc.world.getBlockState(pos))) {
         return false;
      } else {
         BlockPos pos2 = pos instanceof net.minecraft.util.math.BlockPos.Mutable ? new BlockPos(pos) : pos;
         mc.getNetworkHandler().sendPacket(new PlayerActionC2SPacket(net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action.START_DESTROY_BLOCK, pos2, Direction.UP));
         mc.getNetworkHandler().sendPacket(new PlayerActionC2SPacket(net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action.STOP_DESTROY_BLOCK, pos2, Direction.UP));
         swingHandWithMode(Hand.MAIN_HAND);
         return true;
      }
   }

   public static void interactBlockMainHand(BlockPos pos) {
      interactBlockWithHand(pos, Hand.MAIN_HAND);
   }

   public static void interactBlockWithHand(BlockPos pos, Hand hand) {
      if (mc.world != null && mc.player != null && mc.interactionManager != null) {
         Direction dir = mc.crosshairTarget != null ? ((BlockHitResult)mc.crosshairTarget).getSide() : Direction.DOWN;
         if (mc.interactionManager.interactBlock(mc.player, hand, new BlockHitResult(Vec3d.ofCenter(pos), dir, pos, false)) instanceof net.minecraft.util.ActionResult.Success success
            && success.swingSource() != net.minecraft.util.ActionResult.SwingSource.NONE) {
            swingHandWithMode(hand);
         }
      }
   }

   public static boolean tryPlaceBlockMainHand(BlockPos pos, boolean flag) {
      return tryPlaceBlockInternal(pos, flag, Hand.MAIN_HAND);
   }

   public static boolean tryPlaceBlockInternal(BlockPos pos, boolean flag, Hand hand) {
      return tryPlaceBlock(pos, flag, hand, false);
   }

   public static boolean tryPlaceBlock(BlockPos pos, boolean flag, Hand hand, boolean flag2) {
      return tryPlaceBlock(pos, flag, hand, flag2, null);
   }

   public static boolean tryPlaceBlock(BlockPos pos, boolean flag, Hand hand, boolean flag2, Direction dir) {
      if (mc.world == null || mc.player == null || mc.interactionManager == null) {
         return false;
      } else {
         return !isPlaceable(pos, false) ? false : tryPlaceBlockAdvanced(pos, flag, hand, flag2, dir, false, false);
      }
   }

   public static boolean tryPlaceBlockFacingAuto(BlockPos pos, Hand hand, boolean flag, Direction dir) {
      if (mc.world == null || mc.player == null || mc.interactionManager == null) {
         return false;
      } else {
         return !isPlacementFreeOfPlayers(pos) ? false : tryPlaceBlockAdvanced(pos, false, hand, flag, dir, true, false);
      }
   }

   public static boolean tryPlaceBlockFacingSimple(BlockPos pos, Hand hand, boolean flag, Direction dir) {
      return tryPlaceBlockFacingCobweb(pos, hand, flag, dir, false);
   }

   public static boolean tryPlaceBlockFacingCobweb(BlockPos pos, Hand hand, boolean flag, Direction dir, boolean flag2) {
      if (mc.world != null && mc.player != null && mc.interactionManager != null) {
         BlockState state = mc.world.getBlockState(pos);
         return state.isReplaceable() || flag2 && state.isOf(Blocks.COBWEB) ? tryPlaceBlockFull(pos, false, hand, flag, dir, false, true, flag2) : false;
      } else {
         return false;
      }
   }

   private static boolean tryPlaceBlockAdvanced(BlockPos pos, boolean flag, Hand hand, boolean flag2, Direction dir, boolean flag3, boolean flag4) {
      return tryPlaceBlockFull(pos, flag, hand, flag2, dir, flag3, flag4, false);
   }

   private static boolean tryPlaceBlockFull(BlockPos pos, boolean flag, Hand hand, boolean flag2, Direction dir, boolean flag3, boolean flag4, boolean flag5) {
      if (mc.world != null && mc.player != null && mc.interactionManager != null) {
         if (!flag5) {
            boolean flag6 = flag4 ? mc.world.getBlockState(pos).isReplaceable() : (flag3 ? isPlacementFreeOfPlayers(pos) : isPlaceable(pos, false));
            if (!flag6) {
               return false;
            }
         }

         Direction dir2 = dir == null ? findDirection(pos) : resolvePlaceDirection(pos, dir, 6.0);
         if (dir != null && dir2 == null) {
            return false;
         } else {
            if (dir2 == null) {
               if (!flag) {
                  return false;
               }

               dir2 = mc.crosshairTarget != null ? ((BlockHitResult)mc.crosshairTarget).getSide() : Direction.DOWN;
            }

            BlockPos pos2 = flag ? pos : pos.offset(dir2);
            BlockHitResult hit = new BlockHitResult(
               flag ? Vec3d.ofCenter(pos) : Vec3d.ofCenter(pos2).offset(dir2.getOpposite(), 0.5),
               flag ? dir2 : dir2.getOpposite(),
               pos2,
               false
            );
            boolean flag7 = !flag && isInteractiveContainerBlock(mc.world.getBlockState(pos2)) && !mc.player.isSneaking();
            PlayerInput playerInput = flag7 ? mc.player.input.playerInput : null;
            if (flag7) {
               sendSneakInputPacket(playerInput);
            }

            try {
               if (flag2) {
                  ClientWorld world = mc.world;
                  if (world instanceof ClientWorld) {
                     PendingUpdateManager pendingUpdateManager = ((AccessorClientLevel)world).lalahack$getBlockStatePredictionHandler();
                     PendingUpdateManager pendingUpdateManager2 = pendingUpdateManager.incrementSequence();

                     try {
                        mc.player.networkHandler.sendPacket(new PlayerInteractBlockC2SPacket(hand, hit, pendingUpdateManager.getSequence()));
                     } catch (Throwable cause) {
                        if (pendingUpdateManager2 != null) {
                           try {
                              pendingUpdateManager2.close();
                           } catch (Throwable caught) {
                              cause.addSuppressed(caught);
                           }
                        }

                        throw cause;
                     }

                     if (pendingUpdateManager2 != null) {
                        pendingUpdateManager2.close();
                     }

                     swingHandWithMode(hand);
                     PlaceRenderModule.markBlockForRender(pos);
                     return true;
                  }
               }

               if (mc.interactionManager.interactBlock(mc.player, hand, hit) instanceof net.minecraft.util.ActionResult.Success success2
                  && success2.swingSource() != net.minecraft.util.ActionResult.SwingSource.NONE) {
                  swingHandWithMode(hand);
               }

               PlaceRenderModule.markBlockForRender(pos);
               return true;
            } finally {
               if (flag7) {
                  sendPlayerInputPacket(playerInput);
               }
            }
         }
      } else {
         return false;
      }
   }

   private static boolean isPlacementFreeOfPlayers(BlockPos pos) {
      if (!mc.world.getBlockState(pos).isReplaceable()) {
         return false;
      } else {
         for (Entity entity : mc.world.getEntitiesByClass(Entity.class, new Box(pos), BlockUtil::isBlockingEntityAtSelf)) {
            if (entity instanceof PlayerEntity && entity != mc.player) {
               return false;
            }
         }

         return true;
      }
   }

   public static BlockPos findFirstPlacementPos(BlockPos pos) {
      List list = collectPlacementPositions(pos);
      return list.size() < 2 ? null : (BlockPos)list.get(0);
   }

   public static List<BlockPos> collectPlacementPositions(BlockPos pos) {
      if (pos == null) {
         return List.of();
      } else {
         ArrayList<PlacementTarget> list = new ArrayList<>();
         return collectPlacementRecursive(pos.toImmutable(), 4, new HashSet(), list) && !list.isEmpty()
            ? list.stream().map(PlacementTarget::getBlockPos).toList()
            : List.of();
      }
   }

   private static boolean collectPlacementRecursive(BlockPos pos, int index, Set<BlockPos> set, List<PlacementTarget> set2) {
      if (isPlaceable(pos, true) && set.add(pos)) {
         Direction dir = findDirection(pos, 6.0);
         if (dir != null) {
            set2.add(new PlacementTarget(pos, dir));
            return true;
         } else if (index <= 0) {
            set.remove(pos);
            return false;
         } else {
            Direction[] value = new Direction[]{
               Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP
            };

            for (Direction dir2 : value) {
               BlockPos pos2 = pos.offset(dir2);
               if (isPlaceable(pos2, true) && !set.contains(pos2)) {
                  ArrayList<PlacementTarget> list = new ArrayList<>();
                  if (collectPlacementRecursive(pos2, index - 1, new HashSet(set), list)) {
                     set2.addAll(list);
                     set2.add(new PlacementTarget(pos, dir2));
                     return true;
                  }
               }
            }

            set.remove(pos);
            return false;
         }
      } else {
         return false;
      }
   }

   private static boolean isSolidSupportBlock(BlockPos pos) {
      BlockState state = mc.world.getBlockState(pos);
      return !state.isAir() && !state.isReplaceable() && state.getFluidState().isEmpty() && !state.getCollisionShape(mc.world, pos).isEmpty();
   }

   public static Direction findDirection(BlockPos pos, double value) {
      if (mc.world != null && mc.player != null) {
         Direction dir = findClosestValidDirection(pos, value, false);
         return dir != null ? dir : findClosestValidDirection(pos, value, true);
      } else {
         return null;
      }
   }

   public static Direction resolvePlaceDirection(BlockPos pos, Direction dir, double value) {
      if (dir == null) {
         return findDirection(pos, value);
      } else if (!isFaceWithinReach(pos, dir, value)) {
         return null;
      } else if (!isInteractiveContainerBlock(mc.world.getBlockState(pos.offset(dir)))) {
         return dir;
      } else {
         Direction dir2 = findClosestValidDirection(pos, value, false);
         return dir2 != null ? dir2 : dir;
      }
   }

   private static Direction findClosestValidDirection(BlockPos pos, double value, boolean flag) {
      Direction dir = null;
      double value2 = 1.7976931348623157E308;
      Direction[] value3 = Direction.values();

      for (Direction dir2 : value3) {
         if (isFaceWithinReach(pos, dir2, value) && isInteractiveContainerBlock(mc.world.getBlockState(pos.offset(dir2))) == flag) {
            Vec3d vec = getPlacementVec(pos, dir2);
            double value4 = mc.player.getEyePos().squaredDistanceTo(vec);
            if (value4 < value2) {
               value2 = value4;
               dir = dir2;
            }
         }
      }

      return dir;
   }

   private static boolean isFaceWithinReach(BlockPos pos, Direction dir, double value) {
      if (mc.world != null && mc.player != null && isSolidSupportBlock(pos.offset(dir))) {
         Vec3d vec = getPlacementVec(pos, dir);
         return mc.player.getEyePos().squaredDistanceTo(vec) <= value * value;
      } else {
         return false;
      }
   }

   public static Direction findDirection(BlockPos pos) {
      return findDirection(pos, 6.0);
   }

   public static Vec3d getPlacementVec(BlockPos pos, Direction dir) {
      return Vec3d.ofCenter(pos.offset(dir))
         .add((double)(-dir.getOffsetX()) * 0.5, (double)(-dir.getOffsetY()) * 0.5, (double)(-dir.getOffsetZ()) * 0.5);
   }

   public static boolean isInteractiveContainerBlock(BlockState state) {
      Block block = state.getBlock();
      return block instanceof AbstractChestBlock
         || block instanceof ShulkerBoxBlock
         || block instanceof BarrelBlock
         || block instanceof CraftingTableBlock
         || block instanceof AbstractFurnaceBlock
         || block instanceof AnvilBlock
         || block instanceof EnchantingTableBlock
         || block instanceof BrewingStandBlock
         || block instanceof BeaconBlock
         || block instanceof HopperBlock
         || block instanceof DispenserBlock
         || block instanceof CrafterBlock
         || block instanceof GrindstoneBlock
         || block instanceof CartographyTableBlock
         || block instanceof LoomBlock
         || block instanceof SmithingTableBlock
         || block instanceof StonecutterBlock
         || block instanceof LecternBlock
         || block instanceof NoteBlock
         || block instanceof BedBlock
         || block instanceof ButtonBlock
         || block instanceof LeverBlock
         || block instanceof DoorBlock
         || block instanceof TrapdoorBlock
         || block instanceof FenceGateBlock
         || block instanceof ChiseledBookshelfBlock
         || block instanceof BlockWithEntity;
   }

   private static void sendSneakInputPacket(PlayerInput playerInput) {
      PlayerInput playerInput2 = new PlayerInput(playerInput.forward(), playerInput.backward(), playerInput.left(), playerInput.right(), playerInput.jump(), true, playerInput.sprint());
      mc.player.networkHandler.sendPacket(new PlayerInputC2SPacket(playerInput2));
      mc.player.input.playerInput = playerInput2;
   }

   private static void sendPlayerInputPacket(PlayerInput playerInput) {
      mc.player.networkHandler.sendPacket(new PlayerInputC2SPacket(playerInput));
      mc.player.input.playerInput = playerInput;
   }

   public static double calcMiningSpeedAt(int index, BlockPos pos) {
      return calcMiningSpeedForState(index, mc.world.getBlockState(pos));
   }

   public static double calcMiningSpeedForState(int index, BlockState state) {
      double value = (double)((ItemStack)mc.player.getInventory().getMainStacks().get(index)).getMiningSpeedMultiplier(state);
      if (value > 1.0) {
         ItemStack stack = mc.player.getInventory().getStack(index);
         int index2 = EnchantmentUtil.getEnchantLevel(Enchantments.EFFICIENCY, stack);
         if (index2 > 0 && !stack.isEmpty()) {
            value += (double)(index2 * index2 + 1);
         }
      }

      if (StatusEffectUtil.hasHaste(mc.player)) {
         value *= (double)(1.0F + (float)(StatusEffectUtil.getHasteAmplifier(mc.player) + 1) * 0.2F);
      }

      if (mc.player.hasStatusEffect(StatusEffects.MINING_FATIGUE)) {
         float value2 = switch (mc.player.getStatusEffect(StatusEffects.MINING_FATIGUE).getAmplifier()) {
            case 0 -> 0.3F;
            case 1 -> 0.09F;
            case 2 -> 0.0027F;
            default -> 8.1E-4F;
         };
         value *= (double)value2;
      }

      if (mc.player.isSubmergedIn(FluidTags.WATER) && EnchantmentUtil.hasEquippedEnchantment(Enchantments.AQUA_AFFINITY, EquipmentSlot.HEAD)) {
         value /= 5.0;
      }

      if (!mc.player.isOnGround()) {
         value /= 5.0;
      }

      float value3 = state.getHardness(null, null);
      if (value3 == -1.0F) {
         return 0.0;
      } else {
         value /= (double)(
            value3 / (float)(state.isToolRequired() && !((ItemStack)mc.player.getInventory().getMainStacks().get(index)).isSuitableFor(state) ? 100 : 30)
         );
         float value4 = (float)(Math.floor(1.0 / value) + 1.0);
         return (double)((long)(value4 / 20.0F * 1000.0F));
      }
   }

   public static Direction rotateDirectionLeft(Direction dir) {
      return switch (SwingDirectionSwitchMap.intArray[dir.ordinal()]) {
         case 1 -> Direction.SOUTH;
         case 2 -> Direction.WEST;
         case 3 -> Direction.NORTH;
         case 4 -> Direction.EAST;
         default -> throw new IllegalStateException("Unexpected value: " + dir);
      };
   }

   public static Direction rotateDirectionRight(Direction dir) {
      return switch (SwingDirectionSwitchMap.intArray[dir.ordinal()]) {
         case 1 -> Direction.NORTH;
         case 2 -> Direction.EAST;
         case 3 -> Direction.SOUTH;
         case 4 -> Direction.WEST;
         default -> throw new IllegalStateException("Unexpected value: " + dir);
      };
   }

   private static void swingHandWithMode(Hand hand) {
      if (mc.player != null) {
         SwingMode7 swingMode7 = resolveSwingMode();
         switch (SwingDirectionSwitchMap.swingModeOrdinalMap[swingMode7.ordinal()]) {
            case 1:
            default:
               break;
            case 2:
               mc.player.swingHand(Hand.MAIN_HAND);
               break;
            case 3:
               mc.player.swingHand(Hand.OFF_HAND);
               break;
            case 4:
               if (mc.player.networkHandler != null) {
                  mc.player.networkHandler.sendPacket(new HandSwingC2SPacket(hand));
               }
               break;
            case 5:
               mc.player.swingHand(hand);
         }
      }
   }

   private static SwingMode7 resolveSwingMode() {
      if (mc.player == null) {
         return SwingMode7.AUTO;
      } else {
         try {
            StackTraceElement[] value = Thread.currentThread().getStackTrace();

            for (StackTraceElement stackTraceElement : value) {
               String text = stackTraceElement.getClassName();
               if (text.indexOf(46) >= 0) {
                  Class type;
                  try {
                     ClassLoader classLoader = BlockUtil.class.getClassLoader();
                     boolean flag = false;
                     type = Class.forName(ZkmNameDecryptor.a(text), false, classLoader);
                  } catch (Throwable cause) {
                     continue;
                  }

                  if (Module.class.isAssignableFrom(type)) {
                     Module module = lalahack.LaLaHack.moduleManager.getModule(type);
                     if (module != null && module.isEnabled()) {
                        for (Field field : type.getDeclaredFields()) {
                           field.setAccessible(true);
                           if (field.get(module) instanceof Setting setting && setting.getValue() instanceof Enum) {
                              String text2 = ((Enum)setting.getValue()).name();

                              for (SwingMode7 swingMode7 : SwingMode7.values()) {
                                 if (swingMode7.name().equalsIgnoreCase(text2)) {
                                    return swingMode7;
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         } catch (Throwable caught) {
         }

         return AntiCheatModule.getSwingMode();
      }
   }

   private static boolean isBlockingEntityAtSelf(Entity entity) {
      return !(entity instanceof ExperienceBottleEntity) && !(entity instanceof ItemEntity) && !(entity instanceof ExperienceOrbEntity);
   }

   private static boolean isBlockingEntity(Entity entity) {
      return !(entity instanceof ExperienceBottleEntity) && !(entity instanceof ItemEntity) && !(entity instanceof ExperienceOrbEntity);
   }
}
