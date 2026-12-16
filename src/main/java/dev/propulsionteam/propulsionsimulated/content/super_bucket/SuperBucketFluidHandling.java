package dev.propulsionteam.propulsionsimulated.content.super_bucket;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.capability.IFluidHandler;

final class SuperBucketFluidHandling {
    private SuperBucketFluidHandling() {
    }

    static FluidStack copyFluid(IFluidHandler handler) {
        for (int tank = 0; tank < handler.getTanks(); tank++) {
            FluidStack fluid = handler.getFluidInTank(tank);
            if (!fluid.isEmpty()) {
                // Inspect rather than drain: even output-locked containers can be sampled.
                FluidStack bucket = fluid.copy();
                bucket.setAmount(FluidType.BUCKET_VOLUME);
                return bucket;
            }
        }
        return FluidStack.EMPTY;
    }

    static long fillContainer(IFluidHandler handler, FluidStack selected) {
        if (selected.isEmpty()) {
            return 0;
        }
        long filled = 0;
        for (int tank = 0; tank < handler.getTanks(); tank++) {
            FluidStack stored = handler.getFluidInTank(tank);
            if (!stored.isEmpty() && !(stored.isFluidEqual(selected) && java.util.Objects.equals(stored.getTag(), selected.getTag()))) {
                continue;
            }
            int missing = handler.getTankCapacity(tank) - stored.getAmount();
            if (missing > 0 && handler.isFluidValid(tank, selected)) {
                filled += handler.fill(copyWithAmount(selected, missing), IFluidHandler.FluidAction.EXECUTE);
            }
        }
        return filled;
    }

    private static FluidStack copyWithAmount(FluidStack stack, int amount) {
        FluidStack copy = stack.copy();
        copy.setAmount(amount);
        return copy;
    }

    static long clearContainer(IFluidHandler handler) {
        long drained = 0;
        for (int tank = 0; tank < handler.getTanks(); tank++) {
            FluidStack stored = handler.getFluidInTank(tank);
            if (!stored.isEmpty()) {
                // Request each fluid separately so mixed-fluid containers are emptied too.
                drained += handler.drain(stored.copy(), IFluidHandler.FluidAction.EXECUTE).getAmount();
            }
        }
        return drained;
    }
}
