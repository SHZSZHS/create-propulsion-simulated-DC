package dev.propulsionteam.propulsionsimulated.mixin;

import com.simibubi.create.content.schematics.packet.SchematicPlacePacket;
import dev.propulsionteam.propulsionsimulated.assemblerstick.interaction.GluedContraptionMoverService;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SchematicPlacePacket.class)
public abstract class SchematicPlacePacketMixin {
    @Shadow
    public ItemStack stack;

    @Inject(method = "handle", at = @At("TAIL"), remap = false)
    private void assemblystick$finalizeMove(final NetworkEvent.Context context, final CallbackInfoReturnable<Boolean> cir) {
        final ServerPlayer player = context.getSender();
        if (player == null) {
            return;
        }
        GluedContraptionMoverService.finalizePlacedMove(player, this.stack);
    }
}
