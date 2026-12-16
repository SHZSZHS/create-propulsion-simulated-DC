package dev.propulsionteam.propulsionsimulated.network;

import java.util.function.Supplier;

import dev.propulsionteam.propulsionsimulated.content.lidar.LidarDebug;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/** Client to server: toggle the debug ray view for this player (operators only). */
public record LidarDebugViewPacket(boolean enabled) {

    public static void encode(LidarDebugViewPacket packet, FriendlyByteBuf buf) {
        buf.writeBoolean(packet.enabled());
    }

    public static LidarDebugViewPacket decode(FriendlyByteBuf buf) {
        return new LidarDebugViewPacket(buf.readBoolean());
    }

    public static void handle(LidarDebugViewPacket packet, Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer player = ctx.get().getSender();
        if (player != null && (!packet.enabled() || player.hasPermissions(2))) {
            LidarDebug.setViewer(player, packet.enabled());
        }
    }
}
