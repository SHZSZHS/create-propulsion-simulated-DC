package dev.propulsionteam.propulsionsimulated.particles.plasma;

import java.util.ArrayList;
import java.util.List;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.foundation.particle.ICustomParticleDataWithSprite;

import net.minecraft.client.particle.ParticleEngine.SpriteParticleRegistration;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import dev.propulsionteam.propulsionsimulated.particles.ParticleTypes;

public class PlasmaParticleData implements ParticleOptions, ICustomParticleDataWithSprite<PlasmaParticleData> {
    private final List<ResourceLocation> overrideTextures;
    private final Integer overrideColor;
    private final Float overrideSize;
    private final Float startupProgress;
    private final Vec3 inheritedVelocity;
    private final float trailCoverage;
    private final BlockPos source;

    public PlasmaParticleData() {
        this(List.of(), null, null, null, Vec3.ZERO);
    }

    public PlasmaParticleData(List<ResourceLocation> overrideTextures, Integer overrideColor) {
        this(overrideTextures, overrideColor, null, null, Vec3.ZERO);
    }

    public PlasmaParticleData(List<ResourceLocation> overrideTextures, Integer overrideColor, Float overrideSize) {
        this(overrideTextures, overrideColor, overrideSize, null, Vec3.ZERO);
    }

    public PlasmaParticleData(List<ResourceLocation> overrideTextures, Integer overrideColor, Float overrideSize, Float startupProgress) {
        this(overrideTextures, overrideColor, overrideSize, startupProgress, Vec3.ZERO);
    }

    public PlasmaParticleData(List<ResourceLocation> overrideTextures, Integer overrideColor, Float overrideSize,
                              Float startupProgress, Vec3 inheritedVelocity) {
        this(overrideTextures, overrideColor, overrideSize, startupProgress, inheritedVelocity, 0.0f);
    }

    public PlasmaParticleData(List<ResourceLocation> overrideTextures, Integer overrideColor, Float overrideSize,
                              Float startupProgress, Vec3 inheritedVelocity, float trailCoverage) {
        this(overrideTextures, overrideColor, overrideSize, startupProgress, inheritedVelocity, trailCoverage, null);
    }

    public PlasmaParticleData(List<ResourceLocation> overrideTextures, Integer overrideColor, Float overrideSize,
                              Float startupProgress, Vec3 inheritedVelocity, float trailCoverage, BlockPos source) {
        this.overrideTextures = overrideTextures == null ? List.of() : List.copyOf(overrideTextures);
        this.overrideColor = overrideColor;
        this.overrideSize = overrideSize;
        this.startupProgress = startupProgress;
        this.inheritedVelocity = inheritedVelocity == null ? Vec3.ZERO : inheritedVelocity;
        this.trailCoverage = Mth.clamp(trailCoverage, 0.0f, 1.0f);
        this.source = source;
    }

    public List<ResourceLocation> overrideTextures() {
        return overrideTextures;
    }

    public Integer overrideColor() {
        return overrideColor;
    }

    public Float overrideSize() {
        return overrideSize;
    }

    public Float startupProgress() { return startupProgress; }

    public Vec3 inheritedVelocity() { return inheritedVelocity; }
    public float trailCoverage() { return trailCoverage; }
    public BlockPos source() { return source; }

    @Override
    public ParticleType<?> getType(){
        return ParticleTypes.getPlasmaType();
    }

    public Codec<PlasmaParticleData> getCodec(ParticleType<PlasmaParticleData> type) {
        return net.minecraft.nbt.CompoundTag.CODEC.xmap(tag -> {
            java.util.List<ResourceLocation> textures = new java.util.ArrayList<>();
            net.minecraft.nbt.ListTag textureList = tag.getList("override_textures", 8);
            for (int i = 0; i < textureList.size(); i++) {
                textures.add(new ResourceLocation(textureList.getString(i)));
            }
            Integer color = tag.contains("override_color") ? tag.getInt("override_color") : null;
            Float size = tag.contains("override_size") ? tag.getFloat("override_size") : null;
            Float startup = tag.contains("startup_progress") ? tag.getFloat("startup_progress") : null;
            Vec3 velocity = new Vec3(tag.getDouble("inherited_velocity_x"), tag.getDouble("inherited_velocity_y"), tag.getDouble("inherited_velocity_z"));
            float coverage = tag.getFloat("trail_coverage");
            BlockPos src = tag.contains("source", 10) ? net.minecraft.nbt.NbtUtils.readBlockPos(tag.getCompound("source")) : null;
            return new PlasmaParticleData(textures, color, size, startup, velocity, coverage, src);
        }, data -> {
            net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
            net.minecraft.nbt.ListTag textureList = new net.minecraft.nbt.ListTag();
            for (ResourceLocation texture : data.overrideTextures()) {
                textureList.add(net.minecraft.nbt.StringTag.valueOf(texture.toString()));
            }
            tag.put("override_textures", textureList);
            if (data.overrideColor() != null) tag.putInt("override_color", data.overrideColor());
            if (data.overrideSize() != null) tag.putFloat("override_size", data.overrideSize());
            if (data.startupProgress() != null) tag.putFloat("startup_progress", data.startupProgress());
            tag.putDouble("inherited_velocity_x", data.inheritedVelocity().x);
            tag.putDouble("inherited_velocity_y", data.inheritedVelocity().y);
            tag.putDouble("inherited_velocity_z", data.inheritedVelocity().z);
            tag.putFloat("trail_coverage", data.trailCoverage());
            if (data.source() != null) tag.put("source", net.minecraft.nbt.NbtUtils.writeBlockPos(data.source()));
            return tag;
        });
    }

    @Override
    public void writeToNetwork(FriendlyByteBuf buf) {
        buf.writeCollection(this.overrideTextures, (b, rl) -> b.writeResourceLocation(rl));
        buf.writeBoolean(this.overrideColor != null);
        if (this.overrideColor != null) buf.writeInt(this.overrideColor);
        buf.writeBoolean(this.overrideSize != null);
        if (this.overrideSize != null) buf.writeFloat(this.overrideSize);
        buf.writeBoolean(this.startupProgress != null);
        if (this.startupProgress != null) buf.writeFloat(this.startupProgress);
        buf.writeDouble(this.inheritedVelocity.x);
        buf.writeDouble(this.inheritedVelocity.y);
        buf.writeDouble(this.inheritedVelocity.z);
        buf.writeFloat(this.trailCoverage);
        buf.writeBoolean(this.source != null);
        if (this.source != null) buf.writeBlockPos(this.source);
    }

    @Override
    public String writeToString() {
        return "createpropulsion:PlasmaParticleData";
    }

    @Override
    public ParticleOptions.Deserializer<PlasmaParticleData> getDeserializer() {
        return new ParticleOptions.Deserializer<>() {
            @Override
            public PlasmaParticleData fromCommand(ParticleType<PlasmaParticleData> type, StringReader reader) throws CommandSyntaxException {
                throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownArgument().create();
            }

            @Override
            public PlasmaParticleData fromNetwork(ParticleType<PlasmaParticleData> type, FriendlyByteBuf buf) {
                List<ResourceLocation> textures = buf.readCollection(ArrayList::new, b -> b.readResourceLocation());
                Integer color = buf.readBoolean() ? buf.readInt() : null;
                Float size = buf.readBoolean() ? buf.readFloat() : null;
                Float startup = buf.readBoolean() ? buf.readFloat() : null;
                Vec3 inheritedVelocity = new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
                float coverage = buf.readFloat();
                BlockPos source = buf.readBoolean() ? buf.readBlockPos() : null;
                return new PlasmaParticleData(textures, color, size, startup, inheritedVelocity, coverage, source);
            }
        };
    }
    @Override
    public SpriteParticleRegistration<PlasmaParticleData> getMetaFactory() {
        return PlasmaParticle.Factory::new;
    }
}
