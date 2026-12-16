package dev.propulsionteam.propulsionsimulated.content.platinum;

import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.foundation.fluid.SmartFluidTank;
import dev.propulsionteam.propulsionsimulated.registries.PropulsionBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler.FluidAction;

public class PlatinumFluidTankBlockEntity extends FluidTankBlockEntity {
    public PlatinumFluidTankBlockEntity(BlockPos pos, BlockState state) {
        super(PropulsionBlockEntities.PLATINUM_FLUID_TANK_BLOCK_ENTITY.get(), pos, state);
    }

    @Override
    protected SmartFluidTank createInventory() {
        return new SmartFluidTank(getCapacityMultiplier() * 2, this::onFluidStackChanged);
    }

    @Override
    public void applyFluidTankSize(int blocks) {
        tankInventory.setCapacity(blocks * getCapacityMultiplier() * 2);
        int overflow = tankInventory.getFluidAmount() - tankInventory.getCapacity();
        if (overflow > 0) {
            tankInventory.drain(overflow, FluidAction.EXECUTE);
        }
        forceFluidLevelUpdate = true;
    }

    @Override
    public int getTankSize(int tank) {
        return getCapacityMultiplier() * 2;
    }

    public IFluidHandler getCapabilityHandler() {
        return fluidCapability.orElse(null);
    }

    @Override
    public float getFillState() {
        int capacity = Math.max(1, getTotalTankSize() * getCapacityMultiplier() * 2);
        return (float) tankInventory.getFluidAmount() / capacity;
    }

    @Override
    protected void read(CompoundTag compound, boolean clientPacket) {
        super.read(compound, clientPacket);
        if (!isController()) {
            return;
        }
        tankInventory.setCapacity(getTotalTankSize() * getCapacityMultiplier() * 2);
        if (compound.contains("TankContent")) {
            tankInventory.readFromNBT(compound.getCompound("TankContent"));
            if (tankInventory.getSpace() < 0) {
                tankInventory.drain(-tankInventory.getSpace(), FluidAction.EXECUTE);
            }
        }
    }
}
