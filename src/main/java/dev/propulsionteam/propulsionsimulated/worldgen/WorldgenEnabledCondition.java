package dev.propulsionteam.propulsionsimulated.worldgen;

import com.google.gson.JsonObject;
import dev.propulsionteam.propulsionsimulated.CreatePropulsion;
import dev.propulsionteam.propulsionsimulated.PropulsionConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.crafting.conditions.ICondition;
import net.minecraftforge.common.crafting.conditions.IConditionSerializer;

/**
 * Recipe/worldgen condition: {@code createpropulsion:worldgen_enabled}.
 * 1.20.1 Forge registers conditions through {@link CraftingHelper#register(ResourceLocation, IConditionSerializer)}.
 */
public final class WorldgenEnabledCondition implements ICondition {
    public static final ResourceLocation ID = new ResourceLocation(CreatePropulsion.ID, "worldgen_enabled");
    public static final WorldgenEnabledCondition INSTANCE = new WorldgenEnabledCondition();

    private WorldgenEnabledCondition() {
    }

    public static void register() {
        CraftingHelper.register(new Serializer());
    }

    @Override
    public ResourceLocation getID() {
        return ID;
    }

    @Override
    public boolean test(IContext context) {
        return !PropulsionConfig.COMMON_SPEC.isLoaded() || !PropulsionConfig.DISABLE_WORLDGEN.get();
    }

    @Override
    public String toString() {
        return ID.toString();
    }

    public static final class Serializer implements IConditionSerializer<WorldgenEnabledCondition> {
        @Override
        public void write(JsonObject json, WorldgenEnabledCondition value) {
        }

        @Override
        public WorldgenEnabledCondition read(JsonObject json) {
            return INSTANCE;
        }

        @Override
        public ResourceLocation getID() {
            return ID;
        }
    }
}
