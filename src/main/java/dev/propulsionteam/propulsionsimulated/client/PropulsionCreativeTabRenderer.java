package dev.propulsionteam.propulsionsimulated.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.propulsionteam.propulsionsimulated.registries.PropulsionCreativeTab;
import dev.simulated_team.simulated.client.sections.SimulatedSection;
import dev.simulated_team.simulated.index.SimResourceManagers;
import dev.simulated_team.simulated.mixin.accessor.CreativeModeInventoryScreenAccessor;
import dev.simulated_team.simulated.registrate.simulated_tab.SimulatedCreativeTab;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public final class PropulsionCreativeTabRenderer {
    private PropulsionCreativeTabRenderer() {
    }

    public static void render(CreativeModeInventoryScreen screen, GuiGraphics graphics, int mouseX, int mouseY) {
        PoseStack poseStack = graphics.pose();
        poseStack.pushPose();

        RenderSystem.enableDepthTest();
        RenderSystem.setShaderColor(1, 1, 1, 1);
        int left = ((CreativeModeInventoryScreenAccessor) screen).getLeftPos() + 8;
        int top = ((CreativeModeInventoryScreenAccessor) screen).getTopPos() + 17;
        poseStack.translate(left, top, 0);

        for (ResourceLocation sectionId : PropulsionCreativeTab.SECTIONS) {
            SimulatedSection section = SimResourceManagers.SIMULATED_SECTION.get(sectionId);
            Integer sectionY = PropulsionCreativeTab.SECTION_ROWS.get(sectionId);
            if (section == null || sectionY == null) {
                continue;
            }

            int sectionRow = sectionY - SimulatedCreativeTab.CURRENT_ROW;
            if (sectionRow < 0 || sectionRow > 4) {
                continue;
            }

            renderSection(section, graphics, mouseX, mouseY, left, top, sectionRow * 18);
        }

        poseStack.popPose();
        RenderSystem.disableDepthTest();
    }

    private static final int BANNER_FRAME_HEIGHT = 18;
    private static final int BANNER_FRAME_TIME_MS = 150;

    private static void renderSection(
            SimulatedSection section, GuiGraphics graphics, int mouseX, int mouseY, int left, int top, int y) {
        int width = 162;
        int height = BANNER_FRAME_HEIGHT;

        // 与 SimulatedCreativeTab 共用同一套 banner 贴图：自建 DynamicTexture + 帧数取自图片高度，
        // 绕开 GeckoLib AnimatableTexture 对资源路径的接管（否则条幅被竖向拉长且不播动画）。
        SimulatedCreativeTab.BannerSprite banner = SimulatedCreativeTab.bannerSprite(section);
        int bannerFrames = banner.frames();

        int frame = 0;
        if (section.animateOnHover()) {
            boolean hovering = mouseX >= left && mouseX <= left + width && mouseY >= top + y && mouseY <= top + y + height;
            if (hovering) {
                frame = (int) ((net.minecraft.Util.getMillis() / BANNER_FRAME_TIME_MS) % bannerFrames);
            }
        }

        graphics.blit(banner.location(), 0, y, 0f, frame * (float) height, width, height, width, bannerFrames * height);

        Font font = Minecraft.getInstance().font;
        Component text = section.title().text();
        int textWidth = font.width(text);
        int background = section.title().background();
        graphics.fill(2, y + 2, textWidth + 8, y + height - 2, background);

        int light = section.title().color();
        int dark = section.title().secondaryColor().orElse(darken(light, 0.2f));
        SimulatedCreativeTab.drawAuraText(graphics, text, dark, light, 5, y + 5);
    }

    private static int darken(int argb, float amount) {
        int alpha = (argb >> 24) & 0xFF;
        int red = (argb >> 16) & 0xFF;
        int green = (argb >> 8) & 0xFF;
        int blue = argb & 0xFF;
        float factor = 1.0f - amount;
        return (alpha << 24) | (Math.round(red * factor) << 16) | (Math.round(green * factor) << 8) | Math.round(blue * factor);
    }
}
