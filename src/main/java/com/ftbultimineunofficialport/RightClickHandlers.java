package com.ftbultimineunofficialport;

import com.ftbultimineunofficialport.config.FTBUltimineServerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

import java.util.List;

public class RightClickHandlers {
    static int axeStripping(ServerPlayer player, InteractionHand hand, BlockPos clickPos, FTBUltiminePlayerData data) {
        // 26.3 moved axe stripping / copper scraping / wax removal to data-driven block
        // transformers on the item (DataComponents.BLOCK_TRANSFORMER). Reuse vanilla's
        // transformBlock() so predicate, sound, particles, loot and durability all behave
        // exactly like a normal right-click, just for every cached block.
        ItemStack stack = player.getItemInHand(hand);
        Holder<BlockTransformer> transformerHolder = stack.get(DataComponents.BLOCK_TRANSFORMER);
        if (transformerHolder == null) {
            return 0;
        }

        BlockTransformer transformer = transformerHolder.value();
        Level level = player.level();
        int didWork = 0;

        for (BlockPos pos : data.cachedPositions()) {
            if (stack.isEmpty()) {
                break;
            }

            BlockState before = level.getBlockState(pos);
            UseOnContext context = new UseOnContext(player, hand,
                    new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
            InteractionResult result = transformer.transformBlock(context);

            if (result.consumesAction() && level.getBlockState(pos) != before) {
                didWork++;
            }
        }

        return didWork;
    }

    static int shovelFlattening(ServerPlayer player, InteractionHand hand, BlockPos clickPos, FTBUltiminePlayerData data) {
        int didWork = 0;

        for (BlockPos pos : data.cachedPositions()) {
            if (!player.level().getBlockState(pos.above()).isAir()) {
                continue;
            }
            BlockState state = player.level().getBlockState(pos);

            BlockState newState = state.is(FTBUltimine.FLATTENABLE_TAG) ? Blocks.DIRT_PATH.defaultBlockState() : null;
            if (newState != null) {
                player.level().setBlock(pos, newState, Block.UPDATE_ALL_IMMEDIATE);
                didWork++;

                var result = hurtItemAndCheckIfBroken(player, hand);
                player.level().gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, newState));

                if (result || player.getFoodData().getFoodLevel() <= 0) {
                    break;
                }
            }
        }

        //noinspection ConstantConditions
        if (didWork > 0) {
            // suppress warning: didWork only looks false due to mixin
            player.level().playSound(player, clickPos, SoundEvents.SHOVEL_FLATTEN.value(), SoundSource.BLOCKS, 1F, 1F);
        }

        return didWork;
    }

    static boolean hurtItemAndCheckIfBroken(ServerPlayer player, InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);
        itemStack.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
        return itemStack.isEmpty();
    }

    static int farmlandConversion(ServerPlayer player, InteractionHand hand, BlockPos clickPos, FTBUltiminePlayerData data) {
        int clicked = 0;

        for (BlockPos pos : data.cachedPositions()) {
            if (!player.level().getBlockState(pos.above()).isAir()) {
                continue;
            }
            BlockState state = player.level().getBlockState(pos);
            if (state.is(FTBUltimine.TILLABLE_TAG)) {
                player.level().setBlock(pos, Blocks.FARMLAND.defaultBlockState(), Block.UPDATE_ALL_IMMEDIATE);
                player.level().gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, Blocks.FARMLAND.defaultBlockState()));
                clicked++;

                if (!player.isCreative()) {
                    player.causeFoodExhaustion((float) (FTBUltimineServerConfig.getExhaustionPerBlock(player) * 0.005D));
                    if (hurtItemAndCheckIfBroken(player, hand) || FTBUltimine.isTooExhausted(player)) {
                        break;
                    }
                }
            }
        }

        if (clicked > 0) {
            player.level().playSound(player, clickPos, SoundEvents.HOE_TILL.value(), SoundSource.BLOCKS, 1F, 1F);
        }

        return clicked;
    }

    static int cropHarvesting(ServerPlayer player, InteractionHand hand, BlockPos clickPos, Direction face, FTBUltiminePlayerData data) {
        int clicked = 0;

        ItemCollection itemCollection = new ItemCollection();

        for (BlockPos pos : data.cachedPositions()) {
            BlockState state = player.level().getBlockState(pos);

            if (isHarvestable(state)) {
                BlockEntity blockEntity = state.hasBlockEntity() ? player.level().getBlockEntity(pos) : null;
                List<ItemStack> drops = Block.getDrops(state, (ServerLevel) player.level(), pos, blockEntity, player, ItemStack.EMPTY);

                for (ItemStack stack : drops) {
                    // should work for most if not all modded crop blocks, hopefully
                    if (Block.byItem(stack.getItem()) == state.getBlock() && consumesItemToReplant(state)) {
                        stack.shrink(1);
                    }
                    itemCollection.add(stack);
                }

                resetAge(player.level(), pos, state);
                clicked++;
            }
        }

        itemCollection.drop(player.level(), face == null ? clickPos : clickPos.relative(face));

        return clicked;
    }

    private static boolean consumesItemToReplant(BlockState state) {
        return state.getBlock() != Blocks.SWEET_BERRY_BUSH;
    }

    private static boolean isHarvestable(BlockState state) {
        return state.getBlock() instanceof CropBlock cropBlock && cropBlock.isMaxAge(state)
                || state.getBlock() instanceof SweetBerryBushBlock && state.getValue(SweetBerryBushBlock.AGE) >= SweetBerryBushBlock.MAX_AGE
                || state.getBlock() instanceof CocoaBlock && state.getValue(CocoaBlock.AGE) >= CocoaBlock.MAX_AGE;
    }

    private static void resetAge(Level level, BlockPos pos, BlockState currentState) {
        if (currentState.getBlock() instanceof CropBlock cropBlock) {
            level.setBlock(pos, cropBlock.getStateForAge(0), Block.UPDATE_ALL);
        } else if (currentState.getBlock() instanceof SweetBerryBushBlock) {
            level.setBlock(pos, currentState.setValue(SweetBerryBushBlock.AGE, 1), Block.UPDATE_ALL);
        } else if (currentState.getBlock() instanceof CocoaBlock) {
            level.setBlock(pos, currentState.setValue(CocoaBlock.AGE, 0), Block.UPDATE_ALL);
        }
    }
}
