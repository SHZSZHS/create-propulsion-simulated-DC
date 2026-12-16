package dev.propulsionteam.propulsionsimulated.utility;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.Nullable;
import net.minecraft.world.level.block.Block;

/**
 * 1.20.1 Forge has no {@code IForgeBlockGetter#getCapability(Capability, BlockPos, Direction)};
 * NeoForge 1.21 code calls {@code level.getCapability(cap, pos, side)} directly. This helper
 * resolves the block entity and queries its capability, returning {@code null} when absent.
 */
public final class CapabilityUtil {
    private CapabilityUtil() {
    }

    @Nullable
    public static <T> T get(@Nullable Level level, @Nullable BlockPos pos, Capability<T> capability, @Nullable Direction side) {
        if (level == null || pos == null) {
            return null;
        }
        return get(level.getBlockEntity(pos), capability, side);
    }

    @Nullable
    public static <T> T get(@Nullable BlockEntity blockEntity, Capability<T> capability, @Nullable Direction side) {
        if (blockEntity == null) {
            return null;
        }
        LazyOptional<T> optional = blockEntity.getCapability(capability, side);
        return optional.orElse(null);
    }

    public static <T> LazyOptional<T> getLazy(@Nullable BlockEntity blockEntity, Capability<T> capability, @Nullable Direction side) {
        if (blockEntity == null) {
            return LazyOptional.empty();
        }
        return blockEntity.getCapability(capability, side);
    }
}
