package net.luckystudio.cozyhome.block.custom.restored;

import net.luckystudio.cozyhome.block.util.ModBlockEntityTypes;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.Nullable;

public class TentBlockEntity extends BlockEntity {
    public TentBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntityTypes.TENT_BLOCK_ENTITY, pos, state);
    }


    @Override
    protected void readNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        super.readNbt(nbt, registryLookup);
    }

    @Override
    protected void readComponents(ComponentsAccess components) {
        super.readComponents(components);

        // BlockEntity's component map has already been replaced by the time this
        // callback runs. Comparing the colour here to getColor() therefore always
        // compared the new value against itself and skipped the client redraw.
        // Always invalidate the baked tent model after synced components are read.
        refreshClientRender();
    }

    @Nullable
    @Override
    public Packet<ClientPlayPacketListener> toUpdatePacket() {
        return BlockEntityUpdateS2CPacket.create(this);
    }

    @Override
    public NbtCompound toInitialChunkDataNbt(RegistryWrapper.WrapperLookup registryLookup) {
        return createNbt(registryLookup);
    }



    public void syncColorUpdate() {
        markDirty();

        World world = getWorld();
        if (!(world instanceof ServerWorld serverWorld)) {
            return;
        }

        // Send the new component data first. The tent is a tinted baked model,
        // so rebuilding the section before this packet reaches the client makes
        // it render the previous colour. A delayed block tick performs the
        // actual model refresh after the colour data has been synchronized.
        serverWorld.getChunkManager().markForUpdate(getPos());
        serverWorld.scheduleBlockTick(getPos(), getCachedState().getBlock(), 2);
    }

    private void refreshClientRender() {
        World world = getWorld();
        if (world == null || !world.isClient) {
            return;
        }

        // The tent is a tinted baked model, not a block-entity renderer. Its
        // section therefore needs to be rebuilt when the synced dye component
        // changes, otherwise the new colour remains hidden until another block
        // update happens nearby.
        requestModelDataUpdate();
        BlockState state = getCachedState();
        world.updateListeners(getPos(), state, state, Block.NOTIFY_ALL | 8);
    }

    public @Nullable Object getRenderData() {
        return getComponents().contains(DataComponentTypes.DYED_COLOR)
                ? getComponents().get(DataComponentTypes.DYED_COLOR).rgb()
                : -393218;
    }
}
