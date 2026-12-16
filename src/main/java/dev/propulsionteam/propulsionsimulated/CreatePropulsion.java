package dev.propulsionteam.propulsionsimulated;

import dev.propulsionteam.propulsionsimulated.registries.*;

import dev.propulsionteam.propulsionsimulated.compat.computercraft.CCProxy;
import dev.propulsionteam.propulsionsimulated.events.ModSetupEvents;
import dev.propulsionteam.propulsionsimulated.network.PropulsionPackets;
import dev.propulsionteam.propulsionsimulated.particles.ParticleTypes;
import dev.propulsionteam.propulsionsimulated.assemblerstick.item.ModItems;
import dev.propulsionteam.propulsionsimulated.worldgen.WorldgenEnabledCondition;
import com.simibubi.create.compat.Mods;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(CreatePropulsion.ID)
public class CreatePropulsion {
    public static final String ID = "createpropulsion";
    private static final String INCOMPATIBLE_MOD_ID = "createpropulsionsimulated";

    public CreatePropulsion() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        if (ModList.get().isLoaded(INCOMPATIBLE_MOD_ID)) {
            throw new IllegalStateException(
                    "Create: Propulsion is incompatible with createpropulsionsimulated. "
                            + "Both mods provide the same features and cannot be loaded together.");
        }
        modBus.addListener(ModSetupEvents::onCommonSetup);

        // RegisterCapabilitiesEvent 在 MOD 总线，AttachCapabilitiesEvent 在 FORGE 总线
        modBus.addListener(dev.propulsionteam.propulsionsimulated.events.ModCapabilityEvents::registerCapabilities);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addGenericListener(
                net.minecraft.world.level.block.entity.BlockEntity.class,
                dev.propulsionteam.propulsionsimulated.events.ModCapabilityEvents::onAttachBlockEntityCapabilities);
        //Content
        ParticleTypes.register(modBus);
        PropulsionBlocks.register(modBus);
        PropulsionBlockEntities.register(modBus);
        PropulsionMenuTypes.register(modBus);
        PropulsionItems.register(modBus);
        ModItems.register(modBus);
        PropulsionSoundEvents.register(modBus);
        PropulsionFluids.register(modBus);
        WorldgenEnabledCondition.register();
        PropulsionPartialModels.register();
        PropulsionCreativeTab.register(modBus);
        PropulsionPackets.init();
        PropulsionDisplaySources.register();
        PropulsionSableBridge.init();

        //Compat
        Mods.COMPUTERCRAFT.executeIfInstalled(() -> CCProxy::register);

        //Config
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, PropulsionConfig.COMMON_SPEC, ID + "-common.toml");
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, PropulsionConfig.CLIENT_SPEC, ID + "-client.toml");
        PropulsionDefaultStress.init(PropulsionConfig.COMMON_SPEC);
    }

    public static ResourceLocation loc(String loc) {
        return new ResourceLocation(ID, loc);
    }
}

