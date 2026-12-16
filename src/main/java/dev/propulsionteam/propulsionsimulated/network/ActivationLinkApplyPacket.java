package dev.propulsionteam.propulsionsimulated.network;

import java.util.function.Supplier;

import dev.propulsionteam.propulsionsimulated.content.thruster.ActivationLinkMenu;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/** Client to server: the player pressed "apply" in the Activation Link menu. */
public class ActivationLinkApplyPacket {

    public static final ActivationLinkApplyPacket INSTANCE = new ActivationLinkApplyPacket();

    public static void encode(ActivationLinkApplyPacket packet, FriendlyByteBuf buf) {
        // No payload.
    }

    public static ActivationLinkApplyPacket decode(FriendlyByteBuf buf) {
        return INSTANCE;
    }

    public static void handle(ActivationLinkApplyPacket packet, Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer player = ctx.get().getSender();
        if (player != null && player.containerMenu instanceof ActivationLinkMenu menu && menu.stillValid(player)) {
            menu.apply();
        }
    }
}
