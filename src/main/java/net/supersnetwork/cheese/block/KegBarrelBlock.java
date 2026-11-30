package net.supersnetwork.cheese.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.block.CampfireBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.EnumProperty;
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
import net.supersnetwork.cheese.block.entity.KegBarrelBlockEntity;
import org.jetbrains.annotations.Nullable;

public class KegBarrelBlock extends BlockWithEntity {
    public static final EnumProperty<Direction> FACING = Properties.HORIZONTAL_FACING;
    public static final BooleanProperty CAMPFIRE = BooleanProperty.of("campfire");
    public static final MapCodec<KegBarrelBlock> CODEC = createCodec(KegBarrelBlock::new);

    @Override
    protected MapCodec<? extends BlockWithEntity> getCodec() {
        return CODEC;
    }

    private static final VoxelShape STANDING = VoxelShapes.union(
            Block.createCuboidShape(1, 2, 0, 15, 15, 16),
            Block.createCuboidShape(2, 0, 1, 4, 2, 15),
            Block.createCuboidShape(12, 0, 1, 14, 2, 15));
    private static final VoxelShape LOWERED = VoxelShapes.union(
            Block.createCuboidShape(1, -6, 0, 15, 7, 16),
            Block.createCuboidShape(2, -8, 1, 4, -6, 15),
            Block.createCuboidShape(12, -8, 1, 14, -6, 15));
    private static final VoxelShape STANDING_SIDEWAYS = VoxelShapes.union(
            Block.createCuboidShape(0, 2, 1, 16, 15, 15),
            Block.createCuboidShape(1, 0, 2, 15, 2, 4),
            Block.createCuboidShape(1, 0, 12, 15, 2, 14));
    private static final VoxelShape LOWERED_SIDEWAYS = VoxelShapes.union(
            Block.createCuboidShape(0, -6, 1, 16, 7, 15),
            Block.createCuboidShape(1, -8, 2, 15, -6, 4),
            Block.createCuboidShape(1, -8, 12, 15, -6, 14));

    public KegBarrelBlock(Settings settings) {
        super(settings);
        setDefaultState(getStateManager().getDefaultState().with(FACING, Direction.NORTH).with(CAMPFIRE, false));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING, CAMPFIRE);
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext context) {
        BlockPos below = context.getBlockPos().down();
        return getDefaultState().with(FACING, context.getHorizontalPlayerFacing().getOpposite())
                .with(CAMPFIRE, context.getWorld().getBlockState(below).getBlock() instanceof CampfireBlock);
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
        boolean sideways = state.get(FACING).getAxis() == Direction.Axis.X;
        return state.get(CAMPFIRE)
                ? (sideways ? LOWERED_SIDEWAYS : LOWERED)
                : (sideways ? STANDING_SIDEWAYS : STANDING);
    }

    @Override
    public BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new KegBarrelBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        return world.isClient ? null : validateTicker(type, CheeseMod.KEG_BARREL_ENTITY, KegBarrelBlockEntity::tick);
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient && world.getBlockEntity(pos) instanceof NamedScreenHandlerFactory factory) {
            player.openHandledScreen(factory);
        }
        return world.isClient ? ActionResult.SUCCESS : ActionResult.SUCCESS_SERVER;
    }

    @Override
    protected void onStateReplaced(BlockState state, ServerWorld world, BlockPos pos, boolean moved) {
        if (!state.isOf(world.getBlockState(pos).getBlock()) && world.getBlockEntity(pos) instanceof KegBarrelBlockEntity keg) {
            net.minecraft.util.ItemScatterer.spawn(world, pos, keg);
            world.updateComparators(pos, this);
        }
        super.onStateReplaced(state, world, pos, moved);
    }
}
