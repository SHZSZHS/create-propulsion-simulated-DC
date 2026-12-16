package dev.propulsionteam.propulsionsimulated.registries;

import dev.propulsionteam.propulsionsimulated.PropulsionConfig;
import dev.propulsionteam.propulsionsimulated.assemblerstick.item.ModItems;

import com.mojang.logging.LogUtils;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Item on/off switches from the "items" config section.
 *
 * <p>1.20.1 note: recipes are plain {@link Recipe} instances (the 1.21 {@code RecipeHolder} wrapper
 * does not exist), and {@code Recipe#getResultItem} takes a {@link RegistryAccess} instead of a
 * {@code HolderLookup.Provider}. Item results do not consult the registry access, so
 * {@link RegistryAccess#EMPTY} is safe here.</p>
 */
public final class PropulsionItemToggles {
    private static final Logger LOGGER = LogUtils.getLogger();

    private PropulsionItemToggles() {
    }

    private static final Set<String> EXCLUDED = Set.of(
            "unfinished_vector_core",
            "toolgun",
            "tilt_adapter",
            "advanced_tilt_adapter");

    public static Set<String> collectItemPaths() {
        Set<String> paths = new LinkedHashSet<>();
        net.minecraftforge.registries.ForgeRegistries.ITEMS.getKeys().stream()
            .filter(id -> id.getNamespace().equals(dev.propulsionteam.propulsionsimulated.CreatePropulsion.ID))
            .forEach(id -> paths.add(id.getPath()));
        paths.removeAll(EXCLUDED);
        return paths;
    }

    /** Returns the recipes that should survive, or {@code null} when nothing was removed. */
    public static List<Recipe<?>> filterRecipes(Collection<Recipe<?>> recipes) {
        List<Recipe<?>> kept = new ArrayList<>(recipes.size());
        int removed = 0;
        for (Recipe<?> recipe : recipes) {
            if (producesDisabledItem(recipe)) {
                removed++;
            } else {
                kept.add(recipe);
            }
        }
        if (removed == 0) {
            return null;
        }
        LOGGER.info("Disabled {} recipe(s) for items turned off in the Create Propulsion config", removed);
        return kept;
    }

    private static boolean producesDisabledItem(Recipe<?> recipe) {
        ItemStack result;
        try {
            result = recipe.getResultItem(RegistryAccess.EMPTY);
        } catch (Exception e) {
            return false;
        }
        if (result == null || result.isEmpty()) {
            return false;
        }
        return !PropulsionConfig.isItemEnabled(BuiltInRegistries.ITEM.getKey(result.getItem()));
    }
}
