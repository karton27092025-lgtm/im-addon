package net.imaddon;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Map;
import java.util.WeakHashMap;

/** Finds the amplifier and drum kit around a musician. */
public final class Stage {
    private record Found(long time, int range, boolean drumKit) {}

    private static final Map<Entity, Found> CACHE = new WeakHashMap<>();

    public static int range(Entity entity) {
        return find(entity).range;
    }

    public static boolean hasDrumKit(Entity entity) {
        return find(entity).drumKit;
    }

    private static synchronized Found find(Entity entity) {
        long now = entity.level().getGameTime();
        Found found = CACHE.get(entity);
        if (found != null && now >= found.time && now - found.time < 10) return found;

        int range = 0;
        boolean drumKit = false;
        BlockPos center = entity.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-8, -4, -8), center.offset(8, 4, 8))) {
            BlockState state = entity.level().getBlockState(pos);
            if (state.is(ImAddon.AMPLIFIER.get()) && state.getValue(AmplifierBlock.PART) == AmplifierBlock.Part.MAIN) {
                range = Math.max(range, state.getValue(AmplifierBlock.RANGE));
            } else if (state.is(ImAddon.DRUM_KIT.get()) && pos.closerThan(center, 3.5)) {
                drumKit = true;
            }
        }
        found = new Found(now, range, drumKit);
        CACHE.put(entity, found);
        return found;
    }
}
