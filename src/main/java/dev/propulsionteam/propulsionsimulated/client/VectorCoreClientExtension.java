package dev.propulsionteam.propulsionsimulated.client;

import com.simibubi.create.foundation.item.render.SimpleCustomRenderer;
import dev.propulsionteam.propulsionsimulated.content.propulsion_core.PropulsionCoreRenderer;
import net.minecraft.world.item.Item;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Consumer;
import net.minecraftforge.fml.common.Mod;

/**
 * Client-only bridge for the vector core's custom item renderer.
 *
 * <p>1.20.1 Forge has no {@code RegisterClientExtensionsEvent}; the item itself has to hand the
 * {@link IClientItemExtensions} out through {@code Item#initializeClient}. Keeping that body inside the
 * item class is not safe though: {@code SimpleCustomRenderer}/{@code CustomRenderedItemModelRenderer}
 * are Create's client-only types, and on a dedicated server the constant pool of every class the
 * server loads is verified - which pulls in
 * {@code net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer} (the superclass of
 * {@code CustomRenderedItemModelRenderer}) and makes Forge's {@code RuntimeDistCleaner} abort the mod
 * with "Attempted to load class ... for invalid dist DEDICATED_SERVER".
 *
 * <p>The item therefore only calls this bridge, whose signature mentions nothing client specific, and
 * the actual Create renderer wiring lives in here where it is loaded on the client only.
 */
@OnlyIn(Dist.CLIENT)
public final class VectorCoreClientExtension {

    private VectorCoreClientExtension() {
    }

    public static void register(Item item, Consumer<IClientItemExtensions> consumer) {
        consumer.accept(SimpleCustomRenderer.create(item, new PropulsionCoreRenderer()));
    }
}
