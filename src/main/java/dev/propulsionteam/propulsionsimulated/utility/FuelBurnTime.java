package dev.propulsionteam.propulsionsimulated.utility;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.common.ForgeHooks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.Item;

/**
 * Resolves the burn time (in ticks) of a fuel item.
 *
 * <p>On 1.21.1 {@code ItemStack#getBurnTime(RecipeType)} already returned the real value from the
 * vanilla fuel table, so the upstream code compares it directly against {@code 0}. On 1.20.1 Forge
 * that method is no longer the vanilla table: {@code IForgeItem#getBurnTime} defaults to
 * {@code -1}, which means "let the default vanilla logic decide", and only
 * {@link ForgeHooks#getBurnTime(ItemStack, RecipeType)} turns that sentinel into a real value via
 * Forge's {@code VANILLA_BURNS} map (rebuilt by {@code ForgeHooks#updateBurns()} from
 * {@code TagsUpdatedEvent}, so it is valid on both sides once datapacks are loaded).
 *
 * <p>Calling {@code stack.getBurnTime(...)} directly therefore reports {@code -1} for every vanilla
 * fuel (coal, charcoal, coal block, ...). Anything gated on {@code > 0} silently rejected them,
 * while custom items overriding the method kept working — which is exactly why the solid burner
 * accepted nothing from the hand or from a hopper, yet the thruster (with its {@code 1600}
 * fallback) still "worked", just at the wrong fuel values.
 */
public final class FuelBurnTime {
    private FuelBurnTime() {}

    public static int of(ItemStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }
        return ForgeHooks.getBurnTime(stack, RecipeType.SMELTING);
    }
}
