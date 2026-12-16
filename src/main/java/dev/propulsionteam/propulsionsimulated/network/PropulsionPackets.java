package dev.propulsionteam.propulsionsimulated.network;

import java.util.function.Supplier;

import dev.propulsionteam.propulsionsimulated.CreatePropulsion;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

/**
 * Forge 1.20.1 SimpleChannel replacement for the 1.21 NeoForge payload registrar.
 */
public class PropulsionPackets {
    private static final String NETWORK_PROTOCOL_VERSION = "3";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
        new ResourceLocation(CreatePropulsion.ID, "main"),
        () -> NETWORK_PROTOCOL_VERSION,
        NETWORK_PROTOCOL_VERSION::equals,
        NETWORK_PROTOCOL_VERSION::equals
    );

    private static int nextId = 0;

    public static void init() {
        CHANNEL.registerMessage(nextId++, SyncThrusterFuelsPacket.class,
            (msg, buf) -> msg.encode(buf), SyncThrusterFuelsPacket::decode,
            (msg, ctx) -> handle(ctx, msg::handle));

        CHANNEL.registerMessage(nextId++, SyncSolidThrusterFuelsPacket.class,
            (msg, buf) -> msg.encode(buf), SyncSolidThrusterFuelsPacket::decode,
            (msg, ctx) -> handle(ctx, msg::handle));

        CHANNEL.registerMessage(nextId++, PlumeRenderModePacket.class,
            (msg, buf) -> PlumeRenderModePacket.encode(msg, buf), PlumeRenderModePacket::decode,
            (msg, ctx) -> handle(ctx, () -> PlumeRenderModePacket.handle(msg, ctx)));

        CHANNEL.registerMessage(nextId++, LidarDebugViewPacket.class,
            (msg, buf) -> LidarDebugViewPacket.encode(msg, buf), LidarDebugViewPacket::decode,
            (msg, ctx) -> handle(ctx, () -> LidarDebugViewPacket.handle(msg, ctx)));

        CHANNEL.registerMessage(nextId++, LidarSettingsPacket.class,
            (msg, buf) -> LidarSettingsPacket.encode(msg, buf), LidarSettingsPacket::decode,
            (msg, ctx) -> handle(ctx, () -> LidarSettingsPacket.handle(msg, ctx)));

        CHANNEL.registerMessage(nextId++, ActivationLinkApplyPacket.class,
            (msg, buf) -> ActivationLinkApplyPacket.encode(msg, buf), ActivationLinkApplyPacket::decode,
            (msg, ctx) -> handle(ctx, () -> ActivationLinkApplyPacket.handle(msg, ctx)));

        CHANNEL.registerMessage(nextId++, LidarDebugPacket.class,
            (msg, buf) -> LidarDebugPacket.encode(msg, buf), LidarDebugPacket::decode,
            (msg, ctx) -> handle(ctx, () -> LidarDebugPacket.handle(msg, ctx)));

        CHANNEL.registerMessage(nextId++, SunDebugPacket.class,
            (msg, buf) -> SunDebugPacket.encode(msg, buf), SunDebugPacket::decode,
            (msg, ctx) -> handle(ctx, () -> SunDebugPacket.handle(msg, ctx)));
    }

    private static void handle(Supplier<NetworkEvent.Context> ctx, Runnable work) {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(work);
        context.setPacketHandled(true);
    }

    public static <MSG> void sendToPlayer(MSG message, ServerPlayer player) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), message);
    }

    public static <MSG> void sendToAll(MSG message) {
        CHANNEL.send(PacketDistributor.ALL.noArg(), message);
    }

    public static <MSG> void sendToTracking(MSG message, LevelChunk chunk) {
        CHANNEL.send(PacketDistributor.TRACKING_CHUNK.with(() -> chunk), message);
    }

    public static <MSG> void sendToServer(MSG message) {
        CHANNEL.sendToServer(message);
    }
}
