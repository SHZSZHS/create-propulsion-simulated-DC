package dev.propulsionteam.propulsionsimulated.particles.smoke;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.foundation.particle.ICustomParticleData;
import dev.propulsionteam.propulsionsimulated.particles.ParticleTypes;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;

public record ThrusterSmokeParticleData(
        float scale,
        int lifetime,
        float r,
        float g,
        float b
) implements ParticleOptions, ICustomParticleData<ThrusterSmokeParticleData> {

    public ThrusterSmokeParticleData() {
        this(2.5f, 55, 0.24f, 0.24f, 0.27f);
    }

    public static final Codec<ThrusterSmokeParticleData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.FLOAT.fieldOf("scale").forGetter(ThrusterSmokeParticleData::scale),
            Codec.INT.fieldOf("lifetime").forGetter(ThrusterSmokeParticleData::lifetime),
            Codec.FLOAT.fieldOf("r").forGetter(ThrusterSmokeParticleData::r),
            Codec.FLOAT.fieldOf("g").forGetter(ThrusterSmokeParticleData::g),
            Codec.FLOAT.fieldOf("b").forGetter(ThrusterSmokeParticleData::b)
    ).apply(instance, ThrusterSmokeParticleData::new));

    @Override
    public ParticleType<?> getType() {
        return ParticleTypes.getSmokeType();
    }

    @Override
    public Codec<ThrusterSmokeParticleData> getCodec(ParticleType<ThrusterSmokeParticleData> type) {
        return CODEC;
    }

    @Override
    public void writeToNetwork(FriendlyByteBuf buf) {
        buf.writeFloat(this.scale);
        buf.writeVarInt(this.lifetime);
        buf.writeFloat(this.r);
        buf.writeFloat(this.g);
        buf.writeFloat(this.b);
    }

    @Override
    public String writeToString() {
        return "createpropulsion:ThrusterSmokeParticleData";
    }

    @Override
    public ParticleOptions.Deserializer<ThrusterSmokeParticleData> getDeserializer() {
        return new ParticleOptions.Deserializer<>() {
            @Override
            public ThrusterSmokeParticleData fromCommand(ParticleType<ThrusterSmokeParticleData> type, StringReader reader) throws CommandSyntaxException {
                throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownArgument().create();
            }

            @Override
            public ThrusterSmokeParticleData fromNetwork(ParticleType<ThrusterSmokeParticleData> type, FriendlyByteBuf buf) {
                return new ThrusterSmokeParticleData(buf.readFloat(), buf.readVarInt(), buf.readFloat(), buf.readFloat(), buf.readFloat());
            }
        };
    }

    @Override
    public ParticleProvider<ThrusterSmokeParticleData> getFactory() {
        return (data, level, x, y, z, xd, yd, zd) -> null;
    }

    @Override
    public void register(ParticleType<ThrusterSmokeParticleData> type, RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(type, ThrusterSmokeParticle.Provider::new);
    }
}
