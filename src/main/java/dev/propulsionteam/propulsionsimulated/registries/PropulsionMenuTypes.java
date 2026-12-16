package dev.propulsionteam.propulsionsimulated.registries;

import dev.propulsionteam.propulsionsimulated.CreatePropulsion;
import dev.propulsionteam.propulsionsimulated.content.lidar.LidarMenu;
import dev.propulsionteam.propulsionsimulated.content.thruster.ActivationLinkMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class PropulsionMenuTypes {
    private static final DeferredRegister<MenuType<?>> MENU_TYPES =
            DeferredRegister.create(Registries.MENU, CreatePropulsion.ID);

    public static final RegistryObject<MenuType<LidarMenu>> LIDAR = MENU_TYPES.register("lidar",
            () -> IForgeMenuType.create((id, inv, buf) -> new LidarMenu(PropulsionMenuTypes.LIDAR.get(), id, inv, buf)));

    public static final RegistryObject<MenuType<ActivationLinkMenu>> ACTIVATION_LINK = MENU_TYPES.register("activation_link",
            () -> IForgeMenuType.create((id, inv, buf) -> new ActivationLinkMenu(PropulsionMenuTypes.ACTIVATION_LINK.get(), id, inv, buf)));

    public static void register(IEventBus modBus) {
        MENU_TYPES.register(modBus);
    }
}
