package dev.propulsionteam.propulsionsimulated.client.render.plume;

import dev.propulsionteam.propulsionsimulated.CreatePropulsion;
import dev.propulsionteam.propulsionsimulated.PropulsionConfig;
import foundry.veil.api.client.render.VeilRenderSystem;
import foundry.veil.api.client.render.deferred.light.PointLight;
import foundry.veil.api.client.render.deferred.light.renderer.LightRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.opengl.GL11C;
import org.lwjgl.opengl.GL15C;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Dynamic thruster glow.
 *
 * <p>1.20.1 runs Veil 1.0.0.296, which only has the older deferred {@code PointLight} +
 * {@link LightRenderer} API (updated-by-handle lights arrived in Veil 1.0.6). This class therefore
 * keeps one {@link PointLight} per thruster and mutates it in place instead of using render handles.</p>
 */
@Mod.EventBusSubscriber(modid = CreatePropulsion.ID, value = Dist.CLIENT)
public final class PlumeGlow {
    private static final float RADIUS = 10.0f;
    private static final int[] PIXEL_STORE = {3314, 3315, 3316, 32878, 32877, 3312, 3313, 3317};
    private static final Map<BlockPos, Light> LIGHTS = new HashMap<>();
    private static boolean ready;
    private static boolean failed;

    private PlumeGlow() {
    }

    public static void keep(BlockPos pos, Vec3 at, long gameTime, float time, float power, float r, float g, float b) {
        if (!ready) return;
        try {
            Light light = LIGHTS.get(pos);
            if (light == null) {
                PointLight created = new PointLight();
                LightRenderer renderer = lightRenderer();
                if (renderer == null) return;
                renderer.addLight(created);
                light = new Light(created);
                LIGHTS.put(pos.immutable(), light);
            }
            float flicker = 1.0f + 0.12f * (float) Math.sin(time * 1.7f + pos.hashCode()) + 0.05f * (float) Math.sin(time * 4.3f);
            light.pointLight.setColor(r, g, b);
            light.pointLight.setPosition(at.x, at.y, at.z);
            light.pointLight.setBrightness(1.5f * power * flicker);
            light.pointLight.setRadius(RADIUS * (0.4f + 0.6f * power));
            light.seen = gameTime;
        } catch (Throwable t) {
            failed = true;
            shutDown();
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        boolean wanted = mc.level != null && !failed && PropulsionConfig.useVeilLight() && !shaderPackActive();
        if (!wanted) {
            if (ready) shutDown();
            return;
        }
        if (!ready) {
            startUp();
            return;
        }
        long now = mc.level.getGameTime();
        Iterator<Light> it = LIGHTS.values().iterator();
        while (it.hasNext()) {
            Light light = it.next();
            if (now - light.seen <= 3L && now >= light.seen) continue;
            try {
                LightRenderer renderer = lightRenderer();
                if (renderer != null) renderer.removeLight(light.pointLight);
            } catch (Throwable ignored) {
            }
            it.remove();
        }
    }

    private static LightRenderer lightRenderer() {
        try {
            return VeilRenderSystem.renderer().getDeferredRenderer().getLightRenderer();
        } catch (Throwable t) {
            return null;
        }
    }

    private static boolean shaderPackActive() {
        try {
            Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            Object instance = api.getMethod("getInstance").invoke(null);
            return (Boolean) api.getMethod("isShaderPackInUse").invoke(instance);
        } catch (ReflectiveOperationException | LinkageError e) {
            return false;
        }
    }

    private static void startUp() {
        try {
            if (lightRenderer() == null) {
                failed = true;
                return;
            }
            createShadowTexture();
            ready = true;
        } catch (Throwable t) {
            failed = true;
        }
    }

    private static void shutDown() {
        LightRenderer renderer = lightRenderer();
        for (Light light : LIGHTS.values()) {
            try {
                if (renderer != null) renderer.removeLight(light.pointLight);
            } catch (Throwable ignored) {
            }
        }
        LIGHTS.clear();
        ready = false;
    }

    /**
     * Veil's shadows live in a 3D texture that must exist before lights are added. The class moved
     * between Veil versions, so this stays reflective and silently does nothing when absent.
     */
    private static void createShadowTexture() throws ReflectiveOperationException {
        Class<?> grid;
        try {
            grid = Class.forName("foundry.veil.impl.client.render.light.VoxelShadowGrid");
        } catch (ClassNotFoundException e) {
            return;
        }
        if ((Integer) grid.getMethod("getTextureId").invoke(null) != 0) return;
        Method create = grid.getDeclaredMethod("ensureTexture");
        create.setAccessible(true);

        int[] saved = new int[PIXEL_STORE.length];
        for (int i = 0; i < PIXEL_STORE.length; i++) {
            saved[i] = GL11C.glGetInteger(PIXEL_STORE[i]);
            GL11C.glPixelStorei(PIXEL_STORE[i], i == PIXEL_STORE.length - 1 ? 1 : 0);
        }
        int unpackBuffer = GL11C.glGetInteger(35055);
        int texture3d = GL11C.glGetInteger(32874);
        GL15C.glBindBuffer(35052, 0);
        try {
            create.invoke(null);
        } finally {
            GL11C.glBindTexture(32879, texture3d);
            GL15C.glBindBuffer(35052, unpackBuffer);
            for (int i = 0; i < PIXEL_STORE.length; i++) {
                GL11C.glPixelStorei(PIXEL_STORE[i], saved[i]);
            }
        }
    }

    private static final class Light {
        final PointLight pointLight;
        long seen;

        Light(PointLight pointLight) {
            this.pointLight = pointLight;
        }
    }
}
