package dev.propulsionteam.propulsionsimulated.network;

import java.util.function.Supplier;

import dev.propulsionteam.propulsionsimulated.content.lidar.LidarMenu;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/** Client to server: the player edited the settings in the Lidar menu. */
public record LidarSettingsPacket(int detection, boolean exclude, boolean binary, boolean inverted, int range) {

    public static void encode(LidarSettingsPacket packet, FriendlyByteBuf buf) {
        buf.writeVarInt(packet.detection());
        buf.writeBoolean(packet.exclude());
        buf.writeBoolean(packet.binary());
        buf.writeBoolean(packet.inverted());
        buf.writeVarInt(packet.range());
    }

    public static LidarSettingsPacket decode(FriendlyByteBuf buf) {
        int detection = buf.readVarInt();
        boolean exclude = buf.readBoolean();
        boolean binary = buf.readBoolean();
        boolean inverted = buf.readBoolean();
        int range = buf.readVarInt();
        return new LidarSettingsPacket(detection, exclude, binary, inverted, range);
    }

    public static void handle(LidarSettingsPacket packet, Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer player = ctx.get().getSender();
        if (player != null && player.containerMenu instanceof LidarMenu menu
                && menu.contentHolder != null && menu.stillValid(player)) {
            menu.contentHolder.applySettings(packet.detection(), packet.exclude(), packet.binary(),
                    packet.inverted(), packet.range());
        }
    }
}
