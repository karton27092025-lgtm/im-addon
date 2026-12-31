package net.imaddon;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;

import java.util.Map;
import java.util.WeakHashMap;

/** Шукає наші блоки біля музиканта (не частіше ніж раз на пів секунди). */
public final class Nearby {
    private static final Map<Entity, long[]> CACHE = new WeakHashMap<>();

    public static int amplifierRange(Entity entity) {
        return (int) scan(entity)[1];
    }

    public static boolean hasDrumKit(Entity entity) {
        return scan(entity)[2] != 0;
    }

    private static long[] scan(Entity entity) {
        long now = entity.level().getGameTime();
        long[] cached = CACHE.get(entity);
        if (cached != null && now >= cached[0] && now - cached[0] < 10) return cached;

        long[] result = {now, 0, 0};
        BlockPos center = entity.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-8, -4, -8), center.offset(8, 4, 8))) {
            var state = entity.level().getBlockState(pos);
            if (state.getBlock() instanceof AmplifierBlock) {
                result[1] = Math.max(result[1], AmplifierBlock.range(state.getValue(AmplifierBlock.POWER)));
            } else if (state.getBlock() instanceof DrumKitBlock && pos.closerThan(center, 4.0)) {
                result[2] = 1;
            }
        }
        CACHE.put(entity, result);
        return result;
    }
}
