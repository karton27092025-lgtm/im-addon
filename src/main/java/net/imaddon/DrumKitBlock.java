package net.imaddon;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/** Установка 3x1: модель малює центральний блок, бокові тільки займають місце. */
public class DrumKitBlock extends HorizontalDirectionalBlock {
    public enum Part implements StringRepresentable {
        LEFT, CENTER, RIGHT;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    public static final EnumProperty<Part> PART = EnumProperty.create("part", Part.class);
    public static final MapCodec<DrumKitBlock> CODEC = simpleCodec(DrumKitBlock::new);

    public DrumKitBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(PART, Part.CENTER));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PART);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection().getOpposite();
        Direction side = facing.getClockWise();
        BlockPos pos = context.getClickedPos();
        for (BlockPos other : new BlockPos[]{pos.relative(side), pos.relative(side.getOpposite())}) {
            if (!context.getLevel().getBlockState(other).canBeReplaced(context)) return null;
        }
        return defaultBlockState().setValue(FACING, facing);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        Direction side = state.getValue(FACING).getClockWise();
        level.setBlock(pos.relative(side.getOpposite()), state.setValue(PART, Part.LEFT), 3);
        level.setBlock(pos.relative(side), state.setValue(PART, Part.RIGHT), 3);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level,
                                     BlockPos pos, BlockPos neighborPos) {
        Direction side = state.getValue(FACING).getClockWise();
        Part part = state.getValue(PART);
        boolean needs = part == Part.CENTER && direction.getAxis() == side.getAxis()
                || part == Part.LEFT && direction == side
                || part == Part.RIGHT && direction == side.getOpposite();
        if (needs && !neighbor.is(this)) return Blocks.AIR.defaultBlockState();
        return state;
    }
}
