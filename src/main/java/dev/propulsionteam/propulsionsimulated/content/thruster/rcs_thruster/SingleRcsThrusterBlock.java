package dev.propulsionteam.propulsionsimulated.content.thruster.rcs_thruster;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.DirectionalBlock;

public class SingleRcsThrusterBlock extends RcsThrusterBlock {

    public SingleRcsThrusterBlock(Properties properties) { super(properties); }


    @Override
    public boolean isSingle() { return true; }
}
