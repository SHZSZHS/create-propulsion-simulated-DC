package dev.propulsionteam.propulsionsimulated.events;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import dev.propulsionteam.propulsionsimulated.CreatePropulsion;
import dev.propulsionteam.propulsionsimulated.content.thruster.AbstractThrusterBlockEntity;
import dev.propulsionteam.propulsionsimulated.content.thruster.ThrusterDyeItemHandler;
import dev.propulsionteam.propulsionsimulated.content.thruster.SoundMufflerBehaviour;
import dev.propulsionteam.propulsionsimulated.content.thruster.PropulsionCoreBehaviour;
import dev.propulsionteam.propulsionsimulated.registries.PropulsionBlockEntities;
import dev.propulsionteam.propulsionsimulated.content.cable.fe.FeCableBlockEntity;
import dev.propulsionteam.propulsionsimulated.content.hydropump.HydropumpBlockEntity;
import dev.propulsionteam.propulsionsimulated.content.heat.burners.liquid.LiquidBurnerBlockEntity;
import dev.propulsionteam.propulsionsimulated.content.heat.burners.liquid.PassthroughFluidHandler;
import dev.propulsionteam.propulsionsimulated.content.cable.hub.CableHubBlockEntity;
import dev.propulsionteam.propulsionsimulated.content.platinum.CoralGeneratorBlockEntity;
import dev.propulsionteam.propulsionsimulated.content.heat.burners.solid.SolidBurnerBlockEntity;
import dev.propulsionteam.propulsionsimulated.content.thruster.ion_thruster.IonThrusterBlockEntity;
import dev.propulsionteam.propulsionsimulated.content.thruster.vector_thruster.liquid_vector_thruster.LiquidVectorThrusterBlockEntity;
import dev.propulsionteam.propulsionsimulated.content.thruster.thruster.ThrusterBlockEntity;
import dev.propulsionteam.propulsionsimulated.content.thruster.solid_fuel_thruster.SolidFuelThrusterBlockEntity;
import dev.propulsionteam.propulsionsimulated.content.thruster.rcs_thruster.RcsThrusterBlockEntity;
import dev.propulsionteam.propulsionsimulated.content.platinum.PlatinumFluidTankBlockEntity;
import dev.propulsionteam.propulsionsimulated.content.platinum.PlatinumFluidVesselBlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.CombinedInvWrapper;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.world.level.block.Block;

/**
 * Forge 1.20.1 has no {@code RegisterCapabilitiesEvent#registerBlockEntity}; capabilities are
 * attached per block entity instance through {@link AttachCapabilitiesEvent}.
 */
public class ModCapabilityEvents {
    // 1.20.1 的两类事件分属不同总线：RegisterCapabilitiesEvent 在 MOD 总线，
    // AttachCapabilitiesEvent 在 FORGE 总线，同一个类不能只用一种 @EventBusSubscriber，
    // 因此在 CreatePropulsion 构造器里分别显式注册。


    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.register(dev.propulsionteam.propulsionsimulated.content.heat.IHeatSource.class);
        event.register(dev.propulsionteam.propulsionsimulated.content.heat.IHeatConsumer.class);
    }

    @SubscribeEvent
    public static void onAttachBlockEntityCapabilities(AttachCapabilitiesEvent<BlockEntity> event) {
        BlockEntity blockEntity = event.getObject();

        if (blockEntity instanceof AbstractThrusterBlockEntity thruster) {
            attach(event, "thruster_items", ForgeCapabilities.ITEM_HANDLER,
                side -> getThrusterItemHandler(thruster));
        }
        // 只给「普通推进器」挂流体：IonThrusterBlockEntity 是 VectorThrusterBlockEntity 的父类，
        // 而创造矢量 / 液体矢量推进器又继承它，用 instanceof 会给它们挂上多余的能力。
        if (blockEntity instanceof ThrusterBlockEntity thruster
                && blockEntity.getType() == PropulsionBlockEntities.THRUSTER_BLOCK_ENTITY.get()) {
            attach(event, "thruster_fluids", ForgeCapabilities.FLUID_HANDLER,
                thruster::getFluidHandler);
        }
        if (blockEntity instanceof LiquidVectorThrusterBlockEntity liquidVector) {
            attach(event, "liquid_vector_fluids", ForgeCapabilities.FLUID_HANDLER,
                liquidVector::getFluidHandler);
        }
        if (blockEntity instanceof LiquidBurnerBlockEntity liquidBurner) {
            attach(event, "liquid_burner_fluids", ForgeCapabilities.FLUID_HANDLER,
                side -> getLiquidBurnerFluidHandler(liquidBurner, side));
        }
        if (blockEntity instanceof SolidBurnerBlockEntity solidBurner) {
            attach(event, "solid_burner_items", ForgeCapabilities.ITEM_HANDLER,
                solidBurner::getItemHandler);
        }
        if (blockEntity instanceof SolidFuelThrusterBlockEntity solidFuelThruster) {
            attach(event, "solid_fuel_thruster_items", ForgeCapabilities.ITEM_HANDLER,
                side -> getSolidFuelThrusterItemHandler(solidFuelThruster, side));
        }
        // 离子推进器与矢量推进器共用 ION_THRUSTER_BLOCK_ENTITY 类型（上游即如此注册），
        // 因此用类型精确比对：创造矢量 / 液体矢量推进器没有 FE。
        if (blockEntity instanceof IonThrusterBlockEntity ionThruster
                && blockEntity.getType() == PropulsionBlockEntities.ION_THRUSTER_BLOCK_ENTITY.get()) {
            attach(event, "ion_thruster_energy", ForgeCapabilities.ENERGY,
                ionThruster::getEnergyHandler);
        }
        if (blockEntity instanceof CoralGeneratorBlockEntity coralGenerator) {
            attach(event, "coral_generator_fluids", ForgeCapabilities.FLUID_HANDLER,
                coralGenerator::getFluidHandler);
            attach(event, "coral_generator_energy", ForgeCapabilities.ENERGY,
                coralGenerator::getEnergyHandler);
        }
        if (blockEntity instanceof PlatinumFluidTankBlockEntity platinumTank) {
            attach(event, "platinum_tank_fluids", ForgeCapabilities.FLUID_HANDLER,
                side -> platinumTank.getCapabilityHandler());
        }
        if (blockEntity instanceof PlatinumFluidVesselBlockEntity platinumVessel) {
            attach(event, "platinum_vessel_fluids", ForgeCapabilities.FLUID_HANDLER,
                side -> platinumVessel.getCapabilityHandler());
        }
        if (blockEntity instanceof CableHubBlockEntity cableHub) {
            attach(event, "cable_hub_energy", ForgeCapabilities.ENERGY,
                cableHub::getEnergyHandler);
        }
        if (blockEntity instanceof FeCableBlockEntity feCable) {
            attach(event, "fe_cable_energy", ForgeCapabilities.ENERGY,
                feCable::getEnergyHandler);
        }
        // 水力泵的 FE 输入：上游 2.1 在 RegisterCapabilitiesEvent 里注册
        // （Capabilities.EnergyStorage.BLOCK），1.20.1 只能在 AttachCapabilitiesEvent 里挂。
        // 缺这一条时线缆（FeCableBlock）按能力判断连接，会表现为「线缆接不上泵」。
        if (blockEntity instanceof HydropumpBlockEntity hydropump) {
            attach(event, "hydropump_energy", ForgeCapabilities.ENERGY,
                hydropump::getEnergyHandler);
        }
        // RCS 推进器的燃料罐（肼）：上游同样是在能力注册表里暴露的。
        if (blockEntity instanceof RcsThrusterBlockEntity rcsThruster) {
            attach(event, "rcs_thruster_fluids", ForgeCapabilities.FLUID_HANDLER,
                side -> rcsThruster.tank == null ? null : rcsThruster.tank.getPrimaryHandler());
        }
    }

    private static <T> void attach(AttachCapabilitiesEvent<BlockEntity> event, String name,
                                   Capability<T> capability, Function<Direction, T> factory) {
        ResourceLocation id = new ResourceLocation(CreatePropulsion.ID, name);
        if (event.getCapabilities().containsKey(id)) {
            return;
        }
        SidedProvider<T> provider = new SidedProvider<>(capability, factory);
        event.addCapability(id, provider);
        // Forge only runs these listeners from invalidateCaps(). Wiring the provider to them means a
        // topology change that calls invalidateCaps() + reviveCaps() (see
        // AbstractThrusterBlockEntity#refreshCapabilities) really does drop the handler instances the
        // neighbours cached, while a plain invalidation (block entity removal) still ends the caps for good.
        event.addListener(provider::invalidateCache);
    }

    /** ComputerCraft peripherals are attached by ComputerCraft itself; nothing to do on Forge. */
    private static void attachComputerCapability(AttachCapabilitiesEvent<BlockEntity> event) {
        // no-op
    }

    private static IFluidHandler getLiquidBurnerFluidHandler(LiquidBurnerBlockEntity blockEntity, Direction side) {
        IFluidHandler primaryHandler = blockEntity.getPrimaryFluidHandler();
        if (primaryHandler == null) {
            return null;
        }
        if (side == null) {
            return primaryHandler;
        }
        return new PassthroughFluidHandler(blockEntity, side);
    }

    private static IItemHandler getSolidFuelThrusterItemHandler(SolidFuelThrusterBlockEntity blockEntity, Direction side) {
        IItemHandler fuel = blockEntity.getItemHandler(side);
        var muffler = blockEntity.getBehaviour(SoundMufflerBehaviour.TYPE).getItemHandler();
        var core = blockEntity.getBehaviour(PropulsionCoreBehaviour.TYPE).getItemHandler();
        var dye = new ThrusterDyeItemHandler(blockEntity);
        return fuel == null ? new CombinedInvWrapper(muffler, core, dye)
                : new CombinedInvWrapper(blockEntity.inventory, muffler, core, dye);
    }

    private static IItemHandler getThrusterItemHandler(SmartBlockEntity blockEntity) {
        var muffler = blockEntity.getBehaviour(SoundMufflerBehaviour.TYPE).getItemHandler();
        var core = blockEntity.getBehaviour(PropulsionCoreBehaviour.TYPE).getItemHandler();
        return blockEntity instanceof AbstractThrusterBlockEntity thruster
                ? new CombinedInvWrapper(muffler, core, new ThrusterDyeItemHandler(thruster))
                : new CombinedInvWrapper(muffler, core);
    }

    /**
     * A capability provider whose value depends on the queried side (null = no side).
     */
    private static final class SidedProvider<T> implements ICapabilityProvider {
        private final Capability<T> capability;
        private final Function<Direction, T> factory;
        private final Map<Direction, LazyOptional<T>> cache = new HashMap<>();

        private SidedProvider(Capability<T> capability, Function<Direction, T> factory) {
            this.capability = capability;
            this.factory = factory;
        }

        @Override
        public <C> LazyOptional<C> getCapability(Capability<C> cap, Direction side) {
            if (cap != capability) {
                return LazyOptional.empty();
            }
            LazyOptional<T> cached = cache.get(side);
            if (cached != null) {
                return cached.cast();
            }
            T value = factory.apply(side);
            if (value == null) {
                return LazyOptional.empty();
            }
            LazyOptional<T> created = LazyOptional.of(() -> value);
            cache.put(side, created);
            return created.cast();
        }

        /** Drops every cached instance; called by Forge on {@code BlockEntity#invalidateCaps()}. */
        private void invalidateCache() {
            cache.values().forEach(LazyOptional::invalidate);
            cache.clear();
        }
    }
}



