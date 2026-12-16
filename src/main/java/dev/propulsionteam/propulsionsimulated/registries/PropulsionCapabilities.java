package dev.propulsionteam.propulsionsimulated.registries;

import dev.propulsionteam.propulsionsimulated.content.heat.IHeatConsumer;
import dev.propulsionteam.propulsionsimulated.content.heat.IHeatSource;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;

/**
 * Custom capabilities. 1.20.1 Forge has a single-parameter {@link Capability} (no context type
 * parameter like NeoForge), and instances are obtained through {@link CapabilityManager} after the
 * interface class has been registered in {@code RegisterCapabilitiesEvent}.
 */
public class PropulsionCapabilities {
    public static final Capability<IHeatSource> HEAT_SOURCE = CapabilityManager.get(new CapabilityToken<>() {
    });

    public static final Capability<IHeatConsumer> HEAT_CONSUMER = CapabilityManager.get(new CapabilityToken<>() {
    });
}
