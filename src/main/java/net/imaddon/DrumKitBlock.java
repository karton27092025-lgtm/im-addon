package net.imaddon;

import immersive_melodies.network.Network;
import immersive_melodies.network.c2s.OpenMenuRequest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A 3x1 drum kit. The middle part draws the whole model. */
public class DrumKitBlock extends Block {
    public enum Part implements StringRepresentable {
        LEFT, MIDDLE, RIGHT;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<Part> PART = EnumProperty.create("part", Part.class);
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 14, 16);

    public DrumKitBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(PART, Part.MIDDLE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PART);
    }

    /** Direction from the middle part towards the RIGHT part (the model's +X). */
    private static Direction side(BlockState state) {
        return state.getValue(FACING).getClockWise();
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
        BlockPos pos = context.getClickedPos();
        for (BlockPos other : new BlockPos[]{pos.relative(side(state)), pos.relative(side(state).getOpposite())}) {
            if (!context.getLevel().getBlockState(other).canBeReplaced(context)) return null;
        }
        return state;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        level.setBlock(pos.relative(side(state)), state.setValue(PART, Part.RIGHT), 3);
        level.setBlock(pos.relative(side(state).getOpposite()), state.setValue(PART, Part.LEFT), 3);
    }

    private static BlockPos middle(BlockState state, BlockPos pos) {
        return switch (state.getValue(PART)) {
            case LEFT -> pos.relative(side(state));
            case RIGHT -> pos.relative(side(state).getOpposite());
            case MIDDLE -> pos;
        };
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level,
                                     BlockPos pos, BlockPos neighborPos) {
        Part part = state.getValue(PART);
        boolean linked = part == Part.MIDDLE && direction.getAxis() == side(state).getAxis()
                || part == Part.LEFT && direction == side(state)
                || part == Part.RIGHT && direction == side(state).getOpposite();
        if (linked && !neighbor.is(this)) return Blocks.AIR.defaultBlockState();
        return state;
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        // in creative, remove the middle first so that it drops nothing
        if (!level.isClientSide && player.isCreative() && state.getValue(PART) != Part.MIDDLE) {
            BlockPos middle = middle(state, pos);
            if (level.getBlockState(middle).is(this)) level.setBlock(middle, Blocks.AIR.defaultBlockState(), 35);
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return state.getValue(PART) == Part.MIDDLE ? RenderShape.MODEL : RenderShape.INVISIBLE;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        boolean sticks = "drums".equals(ImAddon.idOf(player.getMainHandItem().getItem()))
                || "drums".equals(ImAddon.idOf(player.getOffhandItem().getItem()));
        if (level.isClientSide) {
            if (sticks) {
                Network.sendToServer(new OpenMenuRequest());
            } else {
                player.displayClientMessage(Component.translatable("im_addon.drums.need_sticks"), true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
