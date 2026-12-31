package net.imaddon;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

public class AmplifierBlock extends HorizontalDirectionalBlock {
    public static final IntegerProperty POWER = IntegerProperty.create("power", 1, 3);
    public static final MapCodec<AmplifierBlock> CODEC = simpleCodec(AmplifierBlock::new);

    public AmplifierBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(POWER, 1));
    }

    /** Дальність чутності в блоках. */
    public static int range(int power) {
        return power == 3 ? 200 : power == 2 ? 128 : 96;
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWER);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            BlockState next = state.cycle(POWER);
            level.setBlockAndUpdate(pos, next);
            player.displayClientMessage(Component.translatable("message.im_addon.amplifier", range(next.getValue(POWER))), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
