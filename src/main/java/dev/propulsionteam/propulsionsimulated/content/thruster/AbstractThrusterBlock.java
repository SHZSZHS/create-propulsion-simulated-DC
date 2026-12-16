package dev.propulsionteam.propulsionsimulated.content.thruster;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.content.equipment.wrench.WrenchItem;
import com.simibubi.create.foundation.block.IBE;
import dev.propulsionteam.propulsionsimulated.utility.DirectionalPlacement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.item.Item;

public abstract class AbstractThrusterBlock extends DirectionalBlock implements IBE<AbstractThrusterBlockEntity>, IWrenchable {
    public static final DirectionProperty FACING = BlockStateProperties.FACING;

    protected AbstractThrusterBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
        super.createBlockStateDefinition(builder);
    }

    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final Direction baseDirection = DirectionalPlacement.nearestLookingDirection(context);
        final Player player = context.getPlayer();
        final Direction placeDirection;
        if (player != null) {
            placeDirection = !player.isShiftKeyDown() ? baseDirection : baseDirection.getOpposite();
        } else {
            placeDirection = baseDirection.getOpposite();
        }
        return this.defaultBlockState().setValue(FACING, placeDirection);
    }

    @Override
    public BlockState rotate(final BlockState state, final Rotation rot) {
        return state.setValue(FACING, rot.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(final BlockState state, final Mirror mirror) {
        return rotate(state, mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public RenderShape getRenderShape(final BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public VoxelShape getCollisionShape(final BlockState state,
                                           final BlockGetter level,
                                           final BlockPos pos,
                                           final CollisionContext context) {
        return this.getShape(state, level, pos, context);
    }

    @Override
    public InteractionResult use(final BlockState state,
                                 final Level level,
                                 final BlockPos pos,
                                 final Player player,
                                 final InteractionHand hand,
                                 final BlockHitResult hitResult) {
        // 1.20.1 only has one block-interaction stage: Block#use runs *before* Item#useOn, and the
        // PASS -> SUCCESS fallback at the end of this method (the 1.20.1 stand-in for 1.21's
        // SKIP_DEFAULT_BLOCK_INTERACTION) consumes the click, so WrenchItem#useOn - which is what
        // dispatches IWrenchable#onWrenched - never runs and the wrench appears dead on every
        // thruster variant. Dispatch the wrench ourselves, exactly like WrenchItem would.
        final ItemStack heldStack = player == null ? ItemStack.EMPTY : player.getItemInHand(hand);
        if (heldStack.getItem() instanceof WrenchItem && player != null) {
            final InteractionResult wrenched =
                    this.onWrenched(state, new UseOnContext(player, hand, hitResult));
            if (wrenched != InteractionResult.PASS) {
                return wrenched;
            }
        }
        if (ThrusterInteractionHandler.handleInteraction(level.getBlockEntity(pos), player, hand)) {
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
        final AbstractThrusterBlockEntity blockEntity = this.getBlockEntity(level, pos);
        final ItemStack stack = player.getItemInHand(hand);
        if (blockEntity != null && blockEntity.tryConsumeFuelBucket(player, hand, stack)) {
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
        final InteractionResult defaultResult = super.use(state, level, pos, player, hand, hitResult);
        if (!stack.isEmpty() && defaultResult == InteractionResult.PASS) {
            return InteractionResult.SUCCESS;
        }
        return defaultResult;
    }

    @Override
    public void onPlace(final BlockState state,
                        final Level level,
                        final BlockPos pos,
                        final BlockState oldState,
                        final boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!level.isClientSide()) {
            this.withBlockEntityDo(level, pos, be -> be.setRedstonePower(level.getBestNeighborSignal(pos)));
        }
    }

    @Override
    public void neighborChanged(final BlockState state,
                                final Level level,
                                final BlockPos pos,
                                final Block neighborBlock,
                                final BlockPos neighborPos,
                                final boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighborBlock, neighborPos, movedByPiston);
        if (!level.isClientSide()) {
            this.withBlockEntityDo(level, pos, be -> be.setRedstonePower(level.getBestNeighborSignal(pos)));
        }
    }

    @Override
    public void onRemove(final BlockState state,
                         final Level level,
                         final BlockPos pos,
                         final BlockState newState,
                         final boolean movedByPiston) {
        IBE.onRemove(state, level, pos, newState);
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    public boolean isCreativeVariant() {
        return false;
    }

    public void doRedstoneCheck(Level level, BlockState state, BlockPos pos) {
        this.withBlockEntityDo(level, pos, be -> be.setRedstonePower(level.getBestNeighborSignal(pos)));
    }
}

