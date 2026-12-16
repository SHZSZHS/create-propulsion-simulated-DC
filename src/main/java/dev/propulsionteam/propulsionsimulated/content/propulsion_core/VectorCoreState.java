package dev.propulsionteam.propulsionsimulated.content.propulsion_core;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

/**
 * Visual/behavioural state of the Vector Core item.
 *
 * <p>1.21 stores this in a {@code DataComponentType} (see upstream
 * {@code PropulsionDataComponents.VECTOR_CORE_STATE}). 1.20.1 has no data component API, so the
 * same five values are persisted in the stack's {@code VectorCore} NBT tag. Keeping the accessor
 * API identical means the item, renderer and tooltip code is untouched apart from this class.</p>
 */
public record VectorCoreState(boolean enabled, boolean depleted, long changedAt, float phase, long flashedAt) {
    public static final int FADE_TICKS = 20;
    private static final int PHASE_PERIOD = 120;
    private static final int FLASH_TICKS = 14;

    private static final String TAG_ROOT = "VectorCore";
    private static final String TAG_ENABLED = "enabled";
    private static final String TAG_DEPLETED = "depleted";
    private static final String TAG_CHANGED_AT = "changed_at";
    private static final String TAG_PHASE = "phase";
    private static final String TAG_FLASHED_AT = "flashed_at";

    public static boolean isEnabled(ItemStack stack) {
        VectorCoreState state = get(stack);
        return state == null || state.enabled;
    }

    public static boolean isDepleted(ItemStack stack) {
        return stack.isDamageableItem() && stack.getDamageValue() >= stack.getMaxDamage() - 1;
    }

    public static boolean isWorking(ItemStack stack) {
        return isEnabled(stack) && !isDepleted(stack);
    }

    public static boolean showsDepleted(ItemStack stack) {
        VectorCoreState state = get(stack);
        return state == null ? isDepleted(stack) : state.depleted;
    }

    public static void setEnabled(ItemStack stack, boolean enabled, long gameTime) {
        VectorCoreState state = get(stack);
        update(stack, enabled, state != null && state.depleted, gameTime);
    }

    public static boolean syncDepleted(ItemStack stack, long gameTime) {
        return update(stack, isEnabled(stack), isDepleted(stack), gameTime);
    }

    public static float phaseAt(ItemStack stack, double time) {
        VectorCoreState state = get(stack);
        if (state != null) return state.phaseAt(time);
        return isDepleted(stack) ? 0.0f : wrap(time);
    }

    public static float flashAt(ItemStack stack, double time) {
        VectorCoreState state = get(stack);
        if (state == null) return 0.0f;
        double elapsed = time - state.flashedAt;
        if (elapsed < -FLASH_TICKS) return 0.0f;
        return (float) Mth.clamp(1.0d - elapsed / FLASH_TICKS, 0.0d, 1.0d);
    }

    private static VectorCoreState get(ItemStack stack) {
        CompoundTag tag = stack.getTagElement(TAG_ROOT);
        if (tag == null || !tag.contains(TAG_CHANGED_AT)) return null;
        return new VectorCoreState(
                !tag.contains(TAG_ENABLED) || tag.getBoolean(TAG_ENABLED),
                tag.getBoolean(TAG_DEPLETED),
                tag.getLong(TAG_CHANGED_AT),
                tag.getFloat(TAG_PHASE),
                tag.getLong(TAG_FLASHED_AT));
    }

    private static void store(ItemStack stack, VectorCoreState state) {
        CompoundTag tag = stack.getOrCreateTagElement(TAG_ROOT);
        tag.putBoolean(TAG_ENABLED, state.enabled);
        tag.putBoolean(TAG_DEPLETED, state.depleted);
        tag.putLong(TAG_CHANGED_AT, state.changedAt);
        tag.putFloat(TAG_PHASE, state.phase);
        tag.putLong(TAG_FLASHED_AT, state.flashedAt);
    }

    private static boolean update(ItemStack stack, boolean enabled, boolean depleted, long gameTime) {
        VectorCoreState old = get(stack);
        if (old == null) {
            old = new VectorCoreState(true, false, gameTime - FADE_TICKS,
                    wrap(gameTime - travel(true, FADE_TICKS)), 0L);
        }
        if (old.enabled == enabled && old.depleted == depleted) return false;
        long changedAt = old.changedAt;
        float phase = old.phase;
        boolean spinning = enabled && !depleted;
        if (spinning != old.spinning()) {
            long elapsed = Math.max(0L, Math.min(gameTime - old.changedAt, FADE_TICKS));
            changedAt = gameTime - (FADE_TICKS - elapsed);
            phase = wrap(old.phaseAt(gameTime) - travel(spinning, gameTime - changedAt));
        }
        store(stack, new VectorCoreState(enabled, depleted, changedAt, phase, gameTime));
        return true;
    }

    private boolean spinning() {
        return enabled && !depleted;
    }

    private float phaseAt(double time) {
        return wrap(phase + travel(spinning(), time - changedAt));
    }

    private static double travel(boolean spinning, double elapsed) {
        double fade = Mth.clamp(elapsed, 0.0d, FADE_TICKS);
        double rampUp = fade * fade / (2 * FADE_TICKS);
        return spinning ? rampUp + Math.max(0.0d, elapsed - FADE_TICKS) : fade - rampUp;
    }

    private static float wrap(double phase) {
        return (float) Mth.positiveModulo(phase, (double) PHASE_PERIOD);
    }
}
