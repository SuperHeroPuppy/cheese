package net.supersnetwork.cheese.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.IntProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.supersnetwork.cheese.CheeseMod;

public class CheeseWheelBlock extends Block {
    public static final EnumProperty<Direction> FACING = Properties.HORIZONTAL_FACING;
    public static final IntProperty SLICES = IntProperty.of("slice", 1, 4);

    public CheeseWheelBlock(Settings settings) {
        super(settings);
        setDefaultState(getStateManager().getDefaultState().with(FACING, Direction.NORTH).with(SLICES, 4));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING, SLICES);
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext context) {
        return getDefaultState().with(FACING, context.getHorizontalPlayerFacing().getOpposite());
    }

    @Override
    public BlockState rotate(BlockState state, BlockRotation rotation) {
        return state.with(FACING, rotation.rotate(state.get(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, BlockMirror mirror) {
        return state.rotate(mirror.getRotation(state.get(FACING)));
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, net.minecraft.block.ShapeContext context) {
        int count = state.get(SLICES);
        VoxelShape shape = VoxelShapes.empty();
        VoxelShape[] quarters = {
                Block.createCuboidShape(1, 0, 8, 8, 6, 15),
                Block.createCuboidShape(8, 0, 8, 15, 6, 15),
                Block.createCuboidShape(1, 0, 1, 8, 6, 8),
                Block.createCuboidShape(8, 0, 1, 15, 6, 8)
        };
        int[] order = switch (state.get(FACING)) {
            case EAST -> new int[] {2, 0, 3, 1};
            case SOUTH -> new int[] {3, 2, 1, 0};
            case WEST -> new int[] {1, 3, 0, 2};
            default -> new int[] {0, 1, 2, 3};
        };
        for (int i = 0; i < count; i++) {
            shape = VoxelShapes.union(shape, quarters[order[i]]);
        }
        return shape;
    }

    @Override
    protected ActionResult onUseWithItem(ItemStack held, BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (!held.isOf(CheeseMod.CHEESE_CUTTER)) return ActionResult.PASS_TO_DEFAULT_BLOCK_ACTION;
        if (!world.isClient) {
            int remaining = state.get(SLICES) - 1;
            if (remaining == 0) world.removeBlock(pos, false);
            else world.setBlockState(pos, state.with(SLICES, remaining), Block.NOTIFY_ALL);
            ItemStack slice = new ItemStack(CheeseMod.CHEESE_WAXED);
            if (!player.getInventory().insertStack(slice)) player.dropItem(slice, false);
            if (!player.getAbilities().creativeMode) held.damage(1, player, hand);
        }
        return world.isClient ? ActionResult.SUCCESS : ActionResult.SUCCESS_SERVER;
    }
}
