package dev.propulsionteam.propulsionsimulated.client;

import dev.propulsionteam.propulsionsimulated.CreatePropulsion;
import dev.propulsionteam.propulsionsimulated.PropulsionConfig;
import dev.propulsionteam.propulsionsimulated.network.PlumeRenderModePacket;

import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.network.PacketDistributor;

/** Tells the server this client's plume render mode on join and whenever the client config changes. */
@Mod.EventBusSubscriber(modid = CreatePropulsion.ID, value = Dist.CLIENT)
public final class PlumeRenderModeSync {
    private PlumeRenderModeSync() {}

    @SubscribeEvent
    public static void onLoggingIn(ClientPlayerNetworkEvent.LoggingIn event) {
        send();
    }

    public static void send() {
        if (Minecraft.getInstance().getConnection() == null) {
            return;
        }
        dev.propulsionteam.propulsionsimulated.network.PropulsionPackets.CHANNEL.sendToServer(new PlumeRenderModePacket(PropulsionConfig.useShaderPlumes()));
    }
}
