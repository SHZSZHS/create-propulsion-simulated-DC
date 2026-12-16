package dev.propulsionteam.propulsionsimulated.network;

import java.util.function.Supplier;

import dev.propulsionteam.propulsionsimulated.content.thruster.PlumeViewerPreferences;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/** Client to server: which plume render mode this player uses, so the server only sends plume particles to particle-mode players. */
public record PlumeRenderModePacket(boolean shaderPlumes) {

    public static void encode(PlumeRenderModePacket packet, FriendlyByteBuf buf) {
        buf.writeBoolean(packet.shaderPlumes());
    }

    public static PlumeRenderModePacket decode(FriendlyByteBuf buf) {
        return new PlumeRenderModePacket(buf.readBoolean());
    }

    public static void handle(PlumeRenderModePacket packet, Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer player = ctx.get().getSender();
        if (player != null) {
            PlumeViewerPreferences.set(player, packet.shaderPlumes());
        }
    }
}
