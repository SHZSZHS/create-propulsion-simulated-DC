package dev.propulsionteam.propulsionsimulated.network;

import java.util.function.Supplier;

import dev.propulsionteam.propulsionsimulated.client.LidarDebugRenderer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/**
 * 2.1 新增：把激光雷达的逐条射线（起点 + 终点 + 命中类型）发给客户端调试渲染器。
 *
 * <p>1.20.1 没有 {@code CustomPacketPayload}/{@code StreamCodec}，这里用 Forge {@code SimpleChannel}
 * 的静态 encode/decode/handle 三件套。客户端渲染器只能在客户端触碰，因此用
 * {@link DistExecutor} 把调用包进 dist 判断，服务端加载本类时不会解析到客户端类。</p>
 */
public record SunDebugPacket(long holder, float[] starts, float[] ends, byte[] kinds) {

    public static void encode(SunDebugPacket packet, FriendlyByteBuf buf) {
        buf.writeLong(packet.holder);
        buf.writeByteArray(packet.kinds);
        for (float f : packet.starts) {
            buf.writeFloat(f);
        }
        for (float f : packet.ends) {
            buf.writeFloat(f);
        }
    }

    public static SunDebugPacket decode(FriendlyByteBuf buf) {
        long holder = buf.readLong();
        byte[] kinds = buf.readByteArray();
        float[] starts = new float[kinds.length * 3];
        float[] ends = new float[kinds.length * 3];
        for (int i = 0; i < starts.length; i++) {
            starts[i] = buf.readFloat();
        }
        for (int i = 0; i < ends.length; i++) {
            ends[i] = buf.readFloat();
        }
        return new SunDebugPacket(holder, starts, ends, kinds);
    }

    public static void handle(SunDebugPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> LidarDebugRenderer.showRays(packet.starts, packet.ends, packet.kinds)));
        context.setPacketHandled(true);
    }
}
