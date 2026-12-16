package dev.propulsionteam.propulsionsimulated.registries;

import dev.propulsionteam.propulsionsimulated.CreatePropulsion;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.fml.common.Mod;

/**
 * Client-only fluid appearance for the mod's fluid types.
 * <p>
 * 1.21 NeoForge registered these through {@code RegisterClientExtensionsEvent}; 1.20.1 Forge has no such
 * event, so every {@code FluidType} in {@link PropulsionFluids} subclasses {@code FluidType#initializeClient}
 * and hands out one of the extensions below instead.
 */
public final class PropulsionFluidsClient {

    public static final IClientFluidTypeExtensions TURPENTINE = new Simple(
            new ResourceLocation("minecraft:block/water_still"),
            new ResourceLocation("minecraft:block/water_flow"),
            0xFFD69E49);

    public static final IClientFluidTypeExtensions CORAL = new Simple(
            new ResourceLocation(CreatePropulsion.ID, "block/coral_still"),
            new ResourceLocation(CreatePropulsion.ID, "block/coral_flow"),
            0xFFFFFFFF);

    public static final IClientFluidTypeExtensions OXIDIZER = new Simple(
            new ResourceLocation("minecraft:block/water_still"),
            new ResourceLocation("minecraft:block/water_flow"),
            0xFF88CCFF);

    public static final IClientFluidTypeExtensions HYDRAZINE = new Simple(
            new ResourceLocation(CreatePropulsion.ID, "fluid/hydrazine_still"),
            new ResourceLocation(CreatePropulsion.ID, "fluid/hydrazine_flow"),
            0xFFFFFFFF);

    private PropulsionFluidsClient() {
    }

    /**
     * Plain still/flowing textures with a constant tint, matching the anonymous classes the 1.21 branch
     * registered through {@code RegisterClientExtensionsEvent#registerFluidType}.
     */
    public static class Simple implements IClientFluidTypeExtensions {

        private final ResourceLocation still;
        private final ResourceLocation flowing;
        private final int tint;

        public Simple(ResourceLocation still, ResourceLocation flowing, int tint) {
            this.still = still;
            this.flowing = flowing;
            this.tint = tint;
        }

        @Override
        public ResourceLocation getStillTexture() {
            return still;
        }

        @Override
        public ResourceLocation getFlowingTexture() {
            return flowing;
        }

        @Override
        public int getTintColor() {
            return tint;
        }

        @Override
        public int getTintColor(net.minecraft.world.level.material.FluidState state,
                                net.minecraft.world.level.BlockAndTintGetter getter,
                                net.minecraft.core.BlockPos pos) {
            return tint;
        }

        @Override
        public int getTintColor(net.minecraftforge.fluids.FluidStack stack) {
            return tint;
        }
    }
}
