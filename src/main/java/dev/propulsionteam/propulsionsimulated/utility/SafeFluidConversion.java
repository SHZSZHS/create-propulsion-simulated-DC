package dev.propulsionteam.propulsionsimulated.utility;

import javax.annotation.Nullable;

import com.simibubi.create.foundation.fluid.FluidHelper;

import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

/**
 * 2.1 引入的安全流体归一化（上游 "Fuel property safeguards" 之一）。
 *
 * <p>Create 的 {@link FluidHelper#convertToStill(Fluid)} 在遇到尚未完成注册的流体（例如数据包
 * 重载阶段被配置引用的流体、或某个附属模组中途注销的流体）时会抛 {@link NullPointerException}，
 * 一次异常就会让整张燃料表重建失败。这里把它收敛成 {@link Fluids#EMPTY}，调用方只需判空。</p>
 */
public final class SafeFluidConversion {
    private SafeFluidConversion() {
    }

    public static Fluid toStill(@Nullable Fluid fluid) {
        if (fluid == null || fluid == Fluids.EMPTY) {
            return Fluids.EMPTY;
        }
        try {
            return FluidHelper.convertToStill(fluid);
        } catch (NullPointerException ignored) {
            return Fluids.EMPTY;
        }
    }
}
