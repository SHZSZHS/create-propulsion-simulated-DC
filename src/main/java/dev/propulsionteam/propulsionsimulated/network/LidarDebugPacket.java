package dev.propulsionteam.propulsionsimulated.network;

import java.util.function.Supplier;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/** Server to client: one lidar scan, drawn by the client-side debug renderer. */
public record LidarDebugPacket(long lidar, Vec3 origin, float[] ends, byte[] kinds) {

    public static void encode(LidarDebugPacket packet, FriendlyByteBuf buf) {
        buf.writeLong(packet.lidar());
        buf.writeDouble(packet.origin().x);
        buf.writeDouble(packet.origin().y);
        buf.writeDouble(packet.origin().z);
        buf.writeByteArray(packet.kinds());
        for (float f : packet.ends()) {
            buf.writeFloat(f);
        }
    }

    public static LidarDebugPacket decode(FriendlyByteBuf buf) {
        long lidar = buf.readLong();
        Vec3 origin = new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
        byte[] kinds = buf.readByteArray();
        float[] ends = new float[kinds.length * 3];
        for (int i = 0; i < ends.length; i++) {
            ends[i] = buf.readFloat();
        }
        return new LidarDebugPacket(lidar, origin, ends, kinds);
    }

    public static void handle(LidarDebugPacket packet, Supplier<NetworkEvent.Context> ctx) {
        // The renderer is client-only; guard the class load so a dedicated server never resolves it.
        DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,
                () -> () -> dev.propulsionteam.propulsionsimulated.client.LidarDebugRenderer
                        .show(packet.lidar(), packet.origin(), packet.ends(), packet.kinds()));
    }
}
