package dev.propulsionteam.propulsionsimulated.events;

import dev.propulsionteam.propulsionsimulated.content.thruster.rcs_thruster.RcsThrusterRenderer;
import com.simibubi.create.CreateClient;
import com.simibubi.create.content.decoration.encasing.EncasedCTBehaviour;
import com.simibubi.create.foundation.block.connected.CTModel;
import com.simibubi.create.foundation.model.ModelSwapper;
import com.simibubi.create.foundation.item.render.SimpleCustomRenderer;
import dev.propulsionteam.propulsionsimulated.content.propulsion_core.PropulsionCoreRenderer;
import dev.propulsionteam.propulsionsimulated.registries.PropulsionItems;
import dev.createpropulsionsimulated.client.sound.ThrusterLoopSoundController;
import dev.createpropulsionsimulated.client.sound.RcsThrusterSoundController;
import dev.propulsionteam.propulsionsimulated.CreatePropulsion;
import dev.propulsionteam.propulsionsimulated.PropulsionConfig;
import dev.propulsionteam.propulsionsimulated.content.heat.burners.liquid.LiquidBurnerRenderer;
import dev.propulsionteam.propulsionsimulated.content.platinum.PlatinumFluidTankModel;
import dev.propulsionteam.propulsionsimulated.content.platinum.PlatinumPipeModel;
import dev.propulsionteam.propulsionsimulated.content.platinum.PlatinumFluidVesselModel;
import dev.propulsionteam.propulsionsimulated.content.platinum.PlatinumFluidVesselRenderer;
import dev.propulsionteam.propulsionsimulated.registries.PropulsionBlocks;
import dev.propulsionteam.propulsionsimulated.registries.PropulsionSpriteShifts;
import dev.propulsionteam.propulsionsimulated.content.heat.burners.liquid.LiquidBurnerVisual;
import dev.propulsionteam.propulsionsimulated.content.heat.engine.StirlingEngineRenderer;
import dev.propulsionteam.propulsionsimulated.content.heat.engine.StirlingEngineVisual;
import dev.propulsionteam.propulsionsimulated.ponder.DeltaPonderPlugin;
import dev.propulsionteam.propulsionsimulated.content.redstone_transmission.RedstoneTransmissionRenderer;
import dev.propulsionteam.propulsionsimulated.content.redstone_transmission.RedstoneTransmissionVisual;
import dev.propulsionteam.propulsionsimulated.registries.PropulsionBlockEntities;
import dev.propulsionteam.propulsionsimulated.registries.PropulsionInstanceTypes;
import dev.propulsionteam.propulsionsimulated.content.thruster.thruster.creative_thruster.CreativeThrusterRenderer;
import dev.propulsionteam.propulsionsimulated.content.thruster.ion_thruster.IonThrusterRenderer;
import dev.propulsionteam.propulsionsimulated.content.thruster.vector_thruster.liquid_vector_thruster.LiquidVectorThrusterRenderer;
import dev.propulsionteam.propulsionsimulated.content.thruster.thruster.ThrusterRenderer;
import dev.propulsionteam.propulsionsimulated.registries.PropulsionFluids;
import com.simibubi.create.content.fluids.tank.FluidTankRenderer;

import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.createmod.ponder.foundation.PonderIndex;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.material.FluidState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.sound.SoundEngineLoadEvent;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;

import net.minecraftforge.fluids.FluidStack;
import dev.propulsionteam.propulsionsimulated.content.thruster.solid_fuel_thruster.SolidFuelThrusterRenderer;
import net.minecraft.world.level.block.Block;

@Mod.EventBusSubscriber(modid = CreatePropulsion.ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModClientEvents {

    @SubscribeEvent
    public static void onSoundEngineLoad(SoundEngineLoadEvent event) {
        ThrusterLoopSoundController.onSoundEngineReload();
        RcsThrusterSoundController.reset();
    }

    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        // Removed colorized optical lens handling.
    }

    @SubscribeEvent
    public static void registerGuiOverlays(RegisterGuiOverlaysEvent event) {
        // Removed assembly gauge overlay.
    }

    /**
     * Client config reloads arrive on the MOD event bus (Forge 1.20.1), while
     * {@link dev.propulsionteam.propulsionsimulated.client.PlumeRenderModeSync} lives on the game bus.
     */
    @SubscribeEvent
    public static void onClientConfigReload(ModConfigEvent.Reloading event) {
        if (event.getConfig().getSpec() == PropulsionConfig.CLIENT_SPEC) {
            net.minecraft.client.Minecraft.getInstance()
                .execute(dev.propulsionteam.propulsionsimulated.client.PlumeRenderModeSync::send);
        }
    }

    @SubscribeEvent
    public static void clientInit(final FMLClientSetupEvent event) {
        // 铂管道必须换掉 Create 的默认管道贴图（create:block/pipes_connected 是占位精灵），
        // 否则铂管道会渲染成铜色细管。
        //
        // 注意这里必须走 Create 自己的 CustomBlockModels 注册表，而不是在
        // ModelEvent.ModifyBakingResult 里直接 ModelSwapper.swapModels(...)：
        // 1.20.1 的 Flywheel 在烘焙后会继续遍历模型表做实例化，直接塞进去的
        // PipeAttachmentModel 包装会让它整条管线失败（表现为所有 Flywheel 渲染的
        // 方块/物品动态部分全部不可见）。Create 自己（AllBlocks 里的
        // PipeAttachmentModel::withAO）就是通过 CustomBlockModels 注册的。
        CreateClient.MODEL_SWAPPER.getCustomBlockModels()
                .register(new ResourceLocation(CreatePropulsion.ID, "platinum_pipe"),
                        PlatinumPipeModel::new);
        CreateClient.MODEL_SWAPPER.getCustomBlockModels()
                .register(new ResourceLocation(CreatePropulsion.ID, "glass_platinum_pipe"),
                        PlatinumPipeModel::new);

        event.enqueueWork(() -> {
            ItemBlockRenderTypes.setRenderLayer(PropulsionFluids.TURPENTINE.get(), RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(PropulsionFluids.FLOWING_TURPENTINE.get(), RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(PropulsionFluids.CORAL.get(), RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(PropulsionFluids.FLOWING_CORAL.get(), RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(PropulsionFluids.OXIDIZER.get(), RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(PropulsionFluids.FLOWING_OXIDIZER.get(), RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(PropulsionFluids.HYDRAZINE.get(), RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(PropulsionFluids.FLOWING_HYDRAZINE.get(), RenderType.translucent());
        });

        PonderIndex.addPlugin(new DeltaPonderPlugin());
        PropulsionInstanceTypes.register();

        CreateClient.CASING_CONNECTIVITY.makeCasing(PropulsionBlocks.PLATINUM_CASING.get(), PropulsionSpriteShifts.PLATINUM_CASING_TEXTURE);
        CreateClient.CASING_CONNECTIVITY.makeCasing(PropulsionBlocks.STRIPED_PLATINUM_CASING.get(), PropulsionSpriteShifts.STRIPED_PLATINUM_CASING_TEXTURE);
        CreateClient.CASING_CONNECTIVITY.makeCasing(PropulsionBlocks.BARRED_PLATINUM_CASING.get(), PropulsionSpriteShifts.BARRED_PLATINUM_CASING_TEXTURE);
        CreateClient.CASING_CONNECTIVITY.makeCasing(PropulsionBlocks.REINFORCED_PLATINUM_CASING.get(), PropulsionSpriteShifts.REINFORCED_PLATINUM_CASING_TEXTURE);

        SimpleBlockEntityVisualizer.builder(PropulsionBlockEntities.STIRLING_ENGINE_BLOCK_ENTITY.get())
            .factory(StirlingEngineVisual::new)
            .skipVanillaRender(be -> VisualizationManager.supportsVisualization(be.getLevel()))
            .apply();

        SimpleBlockEntityVisualizer.builder(PropulsionBlockEntities.REDSTONE_TRANSMISSION_BLOCK_ENTITY.get())
            .factory(RedstoneTransmissionVisual::new)
            .skipVanillaRender(be -> VisualizationManager.supportsVisualization(be.getLevel()))
            .apply();

        SimpleBlockEntityVisualizer.builder(PropulsionBlockEntities.LIQUID_BURNER_BLOCK_ENTITY.get())
            .factory(LiquidBurnerVisual::new)
            .skipVanillaRender(be -> VisualizationManager.supportsVisualization(be.getLevel()))
            .apply();
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(PropulsionBlockEntities.RCS_THRUSTER_BLOCK_ENTITY.get(), RcsThrusterRenderer::new);
        event.registerBlockEntityRenderer(PropulsionBlockEntities.STIRLING_ENGINE_BLOCK_ENTITY.get(), StirlingEngineRenderer::new);
        event.registerBlockEntityRenderer(PropulsionBlockEntities.REDSTONE_TRANSMISSION_BLOCK_ENTITY.get(), RedstoneTransmissionRenderer::new);
        event.registerBlockEntityRenderer(PropulsionBlockEntities.CREATIVE_THRUSTER_BLOCK_ENTITY.get(), CreativeThrusterRenderer::new);
        event.registerBlockEntityRenderer(PropulsionBlockEntities.CREATIVE_VECTOR_THRUSTER_BLOCK_ENTITY.get(), IonThrusterRenderer::new);
        event.registerBlockEntityRenderer(PropulsionBlockEntities.THRUSTER_BLOCK_ENTITY.get(), ThrusterRenderer::new);
        event.registerBlockEntityRenderer(PropulsionBlockEntities.ION_THRUSTER_BLOCK_ENTITY.get(), IonThrusterRenderer::new);
        event.registerBlockEntityRenderer(PropulsionBlockEntities.LIQUID_VECTOR_THRUSTER_BLOCK_ENTITY.get(), LiquidVectorThrusterRenderer::new);
        event.registerBlockEntityRenderer(PropulsionBlockEntities.LIQUID_BURNER_BLOCK_ENTITY.get(), LiquidBurnerRenderer::new);
        event.registerBlockEntityRenderer(PropulsionBlockEntities.PLATINUM_FLUID_TANK_BLOCK_ENTITY.get(), FluidTankRenderer::new);
        event.registerBlockEntityRenderer(PropulsionBlockEntities.PLATINUM_FLUID_VESSEL_BLOCK_ENTITY.get(), PlatinumFluidVesselRenderer::new);
        event.registerBlockEntityRenderer(PropulsionBlockEntities.SOLID_FUEL_THRUSTER_BLOCK_ENTITY.get(), SolidFuelThrusterRenderer::new);
    }

    @SubscribeEvent
    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        EncasedCTBehaviour behaviour = new EncasedCTBehaviour(PropulsionSpriteShifts.PLATINUM_CASING_TEXTURE);
        ModelSwapper.swapModels(event.getModels(),
            ModelSwapper.getAllBlockStateModelLocations(PropulsionBlocks.PLATINUM_CASING.get()),
            model -> new CTModel(model, behaviour));
        ModelSwapper.swapModels(event.getModels(),
            ModelSwapper.getAllBlockStateModelLocations(PropulsionBlocks.STRIPED_PLATINUM_CASING.get()),
            model -> new CTModel(model, new EncasedCTBehaviour(PropulsionSpriteShifts.STRIPED_PLATINUM_CASING_TEXTURE)));
        ModelSwapper.swapModels(event.getModels(),
            ModelSwapper.getAllBlockStateModelLocations(PropulsionBlocks.BARRED_PLATINUM_CASING.get()),
            model -> new CTModel(model, new EncasedCTBehaviour(PropulsionSpriteShifts.BARRED_PLATINUM_CASING_TEXTURE)));
        ModelSwapper.swapModels(event.getModels(),
            ModelSwapper.getAllBlockStateModelLocations(PropulsionBlocks.REINFORCED_PLATINUM_CASING.get()),
            model -> new CTModel(model, new EncasedCTBehaviour(PropulsionSpriteShifts.REINFORCED_PLATINUM_CASING_TEXTURE)));
        ModelSwapper.swapModels(event.getModels(),
            ModelSwapper.getAllBlockStateModelLocations(PropulsionBlocks.PLATINUM_FLUID_TANK.get()),
            PlatinumFluidTankModel::new);
        ModelSwapper.swapModels(event.getModels(),
            ModelSwapper.getAllBlockStateModelLocations(PropulsionBlocks.PLATINUM_FLUID_VESSEL.get()),
            PlatinumFluidVesselModel::new);
    }
}



