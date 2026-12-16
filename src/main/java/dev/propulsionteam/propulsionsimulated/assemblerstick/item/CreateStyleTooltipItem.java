package dev.propulsionteam.propulsionsimulated.assemblerstick.item;

import com.simibubi.create.foundation.item.ItemDescription;
import net.createmod.catnip.lang.FontHelper.Palette;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

public class CreateStyleTooltipItem extends Item {
    public CreateStyleTooltipItem(final Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(
            final ItemStack stack,
            @Nullable final Level context,
            final List<Component> tooltipComponents,
            final TooltipFlag tooltipFlag
    ) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
        final ItemDescription description = ItemDescription.create(this, Palette.STANDARD_CREATE);
        if (description == null) {
            return;
        }
        tooltipComponents.addAll(Math.min(1, tooltipComponents.size()), description.getCurrentLines());
    }
}
