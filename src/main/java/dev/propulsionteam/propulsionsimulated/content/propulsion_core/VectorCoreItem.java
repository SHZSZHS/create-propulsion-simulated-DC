package dev.propulsionteam.propulsionsimulated.content.propulsion_core;

import dev.propulsionteam.propulsionsimulated.client.VectorCoreClientExtension;
import net.minecraft.world.item.Item;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Consumer;

/**
 * The vector core item renders a spinning plume ring model. 1.21 NeoForge registered that through
 * {@code RegisterClientExtensionsEvent}; 1.20.1 Forge wants the item itself to hand the client extension out.
 *
 * <p>The actual Create renderer wiring is delegated to {@link VectorCoreClientExtension}: this class is
 * loaded on both sides, so it must not mention any client-only type in its constant pool (see the note in
 * that class for the dedicated-server failure this avoids).
 */
public class VectorCoreItem extends Item {

    public VectorCoreItem(Properties properties) {
        super(properties);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        VectorCoreClientExtension.register(this, consumer);
    }
}
