package dev.propulsionteam.propulsionsimulated.registries;

import dev.propulsionteam.propulsionsimulated.CreatePropulsion;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fml.DistExecutor;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class PropulsionFluids {
    private static final String TURPENTINE_DESCRIPTION = "fluid." + CreatePropulsion.ID + ".turpentine";
    private static final String CORAL_DESCRIPTION = "fluid." + CreatePropulsion.ID + ".coral";

    public static final DeferredRegister<FluidType> FLUID_TYPES = DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, CreatePropulsion.ID);
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(ForgeRegistries.FLUIDS, CreatePropulsion.ID);

    public static final RegistryObject<FluidType> TURPENTINE_TYPE = FLUID_TYPES.register("turpentine_type",
            () -> clientAwareType(TURPENTINE_DESCRIPTION, 500, 1000, () -> () -> PropulsionFluidsClient.TURPENTINE));
    public static final RegistryObject<FluidType> CORAL_TYPE = FLUID_TYPES.register("coral_type",
            () -> clientAwareType(CORAL_DESCRIPTION, 1000, 1200, () -> () -> PropulsionFluidsClient.CORAL));
    public static final RegistryObject<FluidType> OXIDIZER_TYPE = FLUID_TYPES.register("oxidizer_type",
            () -> clientAwareType("fluid." + CreatePropulsion.ID + ".oxidizer", 700, 500, () -> () -> PropulsionFluidsClient.OXIDIZER));
    public static final RegistryObject<FluidType> HYDRAZINE_TYPE = FLUID_TYPES.register("hydrazine_type",
            () -> clientAwareType("fluid." + CreatePropulsion.ID + ".hydrazine", 1000, 1000, () -> () -> PropulsionFluidsClient.HYDRAZINE));

    /**
     * 1.20.1 has no RegisterClientExtensionsEvent, so each fluid type hands its client appearance out
     * through FluidType#initializeClient. DistExecutor keeps the client class off the dedicated server.
     */
    private static FluidType clientAwareType(String descriptionId, int density, int viscosity,
                                             Supplier<Supplier<IClientFluidTypeExtensions>> clientExtensions) {
        return new FluidType(FluidType.Properties.create().descriptionId(descriptionId).density(density).viscosity(viscosity)) {
            @Override
            public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
                IClientFluidTypeExtensions extensions =
                        DistExecutor.unsafeRunForDist(clientExtensions, () -> () -> null);
                if (extensions != null) {
                    consumer.accept(extensions);
                }
            }
        };
    }

    public static final RegistryObject<ForgeFlowingFluid.Source> TURPENTINE = FLUIDS.register("turpentine",
            () -> new ProtectedFlowingFluid.Source(turpentineProperties()));
    public static final RegistryObject<ForgeFlowingFluid.Flowing> FLOWING_TURPENTINE = FLUIDS.register("flowing_turpentine",
            () -> new ProtectedFlowingFluid.Flowing(turpentineProperties()));
    public static final RegistryObject<ForgeFlowingFluid.Source> CORAL = FLUIDS.register("coral",
            () -> new ProtectedFlowingFluid.Source(coralProperties()));
    public static final RegistryObject<ForgeFlowingFluid.Flowing> FLOWING_CORAL = FLUIDS.register("flowing_coral",
            () -> new ProtectedFlowingFluid.Flowing(coralProperties()));
    public static final RegistryObject<ForgeFlowingFluid.Source> OXIDIZER = FLUIDS.register("oxidizer",
            () -> new ProtectedFlowingFluid.Source(oxidizerProperties()));
    public static final RegistryObject<ForgeFlowingFluid.Flowing> FLOWING_OXIDIZER = FLUIDS.register("flowing_oxidizer",
            () -> new ProtectedFlowingFluid.Flowing(oxidizerProperties()));
    public static final RegistryObject<ForgeFlowingFluid.Source> HYDRAZINE = FLUIDS.register("hydrazine",
            () -> new ProtectedFlowingFluid.Source(hydrazineProperties()));
    public static final RegistryObject<ForgeFlowingFluid.Flowing> FLOWING_HYDRAZINE = FLUIDS.register("flowing_hydrazine",
            () -> new ProtectedFlowingFluid.Flowing(hydrazineProperties()));

    public static final RegistryObject<LiquidBlock> TURPENTINE_BLOCK = PropulsionBlocks.BLOCKS.register("turpentine",
            () -> new LiquidBlock((FlowingFluid) TURPENTINE.get(), BlockBehaviour.Properties.copy(Blocks.WATER).noLootTable()));
    public static final RegistryObject<LiquidBlock> CORAL_BLOCK = PropulsionBlocks.BLOCKS.register("coral",
            () -> new LiquidBlock((FlowingFluid) CORAL.get(), BlockBehaviour.Properties.copy(Blocks.WATER).noLootTable()));
    public static final RegistryObject<LiquidBlock> OXIDIZER_BLOCK = PropulsionBlocks.BLOCKS.register("oxidizer",
            () -> new LiquidBlock((FlowingFluid) OXIDIZER.get(), BlockBehaviour.Properties.copy(Blocks.WATER).noLootTable()));
    public static final RegistryObject<LiquidBlock> HYDRAZINE_BLOCK = PropulsionBlocks.BLOCKS.register("hydrazine",
            () -> new LiquidBlock((FlowingFluid) HYDRAZINE.get(), BlockBehaviour.Properties.copy(Blocks.WATER).noLootTable()));

    public static void register(IEventBus modBus) {
        FLUID_TYPES.register(modBus);
        FLUIDS.register(modBus);
    }

    private static ForgeFlowingFluid.Properties turpentineProperties() {
        return new ForgeFlowingFluid.Properties(
                TURPENTINE_TYPE,
                TURPENTINE,
                FLOWING_TURPENTINE
        ).bucket(PropulsionItems.TURPENTINE_BUCKET)
                .block(TURPENTINE_BLOCK)
                .levelDecreasePerBlock(1)
                .tickRate(7)
                .slopeFindDistance(3)
                .explosionResistance(100f);
    }
    private static ForgeFlowingFluid.Properties coralProperties() {
        return new ForgeFlowingFluid.Properties(
                CORAL_TYPE,
                CORAL,
                FLOWING_CORAL
        ).bucket(PropulsionItems.CORAL_BUCKET)
                .block(CORAL_BLOCK)
                .levelDecreasePerBlock(1)
                .tickRate(7)
                .slopeFindDistance(3)
                .explosionResistance(100f);
    }
    private static ForgeFlowingFluid.Properties hydrazineProperties() {
        return new ForgeFlowingFluid.Properties(
                HYDRAZINE_TYPE,
                HYDRAZINE,
                FLOWING_HYDRAZINE
        ).bucket(PropulsionItems.HYDRAZINE_BUCKET)
                .block(HYDRAZINE_BLOCK)
                .levelDecreasePerBlock(1)
                .tickRate(5)
                .slopeFindDistance(3)
                .explosionResistance(100f);
    }
    private static ForgeFlowingFluid.Properties oxidizerProperties() {
        return new ForgeFlowingFluid.Properties(
                OXIDIZER_TYPE,
                OXIDIZER,
                FLOWING_OXIDIZER
        ).bucket(PropulsionItems.OXIDIZER_BUCKET)
                .block(OXIDIZER_BLOCK)
                .levelDecreasePerBlock(1)
                .tickRate(5)
                .slopeFindDistance(3)
                .explosionResistance(100f);
    }
}
