package net.imaddon;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Клієнт повідомляє серверу, яку дальність виставив гравець. */
public record AmplifierRangePayload(BlockPos pos, int range) implements CustomPacketPayload {
    public static final Type<AmplifierRangePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(ImAddon.ID, "amplifier_range"));
    public static final StreamCodec<RegistryFriendlyByteBuf, AmplifierRangePayload> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, AmplifierRangePayload::pos,
            ByteBufCodecs.VAR_INT, AmplifierRangePayload::range,
            AmplifierRangePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, CODEC, (payload, context) -> {
            var player = context.player();
            var level = player.level();
            BlockPos pos = payload.pos();
            if (!player.mayBuild() || !level.isLoaded(pos) || player.distanceToSqr(Vec3.atCenterOf(pos)) > 64) return;
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof AmplifierBlock) {
                level.setBlock(pos, state.setValue(AmplifierBlock.RANGE, Mth.clamp(payload.range(), 50, 200)), 3);
            }
        });
    }
}
