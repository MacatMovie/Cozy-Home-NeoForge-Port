package net.luckystudio.cozyhome.entity.custom;

import net.luckystudio.cozyhome.block.ModBlocks;
import net.luckystudio.cozyhome.block.custom.water_holding_blocks.bathtub.BathTubBlock;
import net.luckystudio.cozyhome.block.custom.telescope.TelescopeBlock;
import net.luckystudio.cozyhome.block.custom.telescope.TelescopeBlockEntity;
import net.luckystudio.cozyhome.block.util.interfaces.SeatBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.*;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.*;
import net.minecraft.world.World;

public class SeatEntity extends Entity {

    public SeatEntity(EntityType<? extends Entity> entityType, World world) {
        super(entityType, world);
    }

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        return ActionResult.PASS;
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {

    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {

    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {

    }

    // Can player ride entity
    @Override
    protected boolean canStartRiding(Entity entity) {
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        World world = this.getWorld();

        // The server owns the seat lifecycle. A client can briefly receive the seat entity
        // before its passenger packet; removing the seat during that window causes mount desync
        // and "Received passengers for unknown entity" warnings on dedicated servers.
        if (world.isClient) {
            return;
        }

        Entity entity = this.getFirstPassenger();
        BlockState state = world.getBlockState(this.getBlockPos());

        // Remove the invisible seat if the block it belongs to was broken, or if nobody is riding it anymore.
        if (!(state.getBlock() instanceof SeatBlock)) {
            if (entity != null) {
                entity.stopRiding();
            }
            this.remove(RemovalReason.DISCARDED);
            return;
        }
        if (entity == null) {
            this.remove(RemovalReason.DISCARDED);
            return;
        }

        if (entity instanceof LivingEntity livingEntity) {
            if (state.getBlock() instanceof BathTubBlock && world.getBlockState(getBlockPos().down()).getBlock() == Blocks.MAGMA_BLOCK) {
                livingEntity.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 60, 0)); // 3 seconds (60 ticks), level 1
            }
            // Aiming the telescope
            if (isOffsettingBlock()) {
                if (this.getWorld().getBlockEntity(this.getBlockPos()) instanceof TelescopeBlockEntity telescopeBlockEntity) {
                    telescopeBlockEntity.setYaw(TelescopeBlock.getModelYawForPlayerYaw(state, livingEntity.getYaw()));
                    telescopeBlockEntity.setPitch(-livingEntity.getPitch());
                    TelescopeBlock.isFacingMoon(world, state, getBlockPos(), livingEntity.getYaw(), -livingEntity.getPitch());
                    telescopeBlockEntity.markDirty();
                }
            }
        }
    }

    // Runs when
    @Override
    protected void addPassenger(Entity passenger) {
        BlockPos pos = this.getBlockPos();
        BlockState state = this.getWorld().getBlockState(pos);
        if (state.getBlock() instanceof SeatBlock) {
            passenger.setYaw(this.getYaw());
            super.addPassenger(passenger);
        }
    }
/**
     This method makes sure the dismount location is valid.
     This is the same as the pig class, maybe try and access it instead?
     Also, this method handles the despawning of the entity when the player dismounts
 */
    @Override
    public Vec3d updatePassengerForDismount(LivingEntity passenger) {
        Vec3d dismountPos = super.updatePassengerForDismount(passenger);
        if (!this.getWorld().isClient) {
            this.remove(RemovalReason.DISCARDED);
        }
        return dismountPos;
    }

    @Override
    public void remove(RemovalReason reason) {
        World world = this.getWorld();
        BlockPos pos = this.getBlockPos();
        BlockState state = world.getBlockState(pos);

        // Only the logical server may change occupancy state. Clients learn both the seat
        // removal and the block-state change through normal synchronization.
        if (!world.isClient
                && state.getBlock() instanceof SeatBlock
                && !(state.getBlock() instanceof BathTubBlock)
                && state.contains(Properties.TRIGGERED)
                && state.get(Properties.TRIGGERED)) {
            world.setBlockState(pos, state.with(Properties.TRIGGERED, false));
        }
        super.remove(reason);
    }

    @Override
    protected Vec3d getPassengerAttachmentPos(Entity passenger, EntityDimensions dimensions, float scaleFactor) {
        Vec3d attachmentPoint = super.getPassengerAttachmentPos(passenger, dimensions, scaleFactor);
        if (passenger instanceof PlayerEntity) {
            float yaw = passenger.getYaw();
            if (Float.isNaN(yaw)) yaw = 0.0F;

            float riderYaw = yaw + 180.0F;
            double radians = Math.toRadians(riderYaw);

            double offsetX = isOffsettingBlock() ? -Math.sin(radians) : 0.0;
            double offsetZ = isOffsettingBlock() ? Math.cos(radians) : 0.0;

            double yOffset = getHeightOffset();

            // Apply the offset
            return attachmentPoint.add(offsetX, yOffset - 1, offsetZ);
        }
        return super.getPassengerAttachmentPos(passenger, dimensions, scaleFactor);
    }

    private float getHeightOffset() {
        BlockPos pos = this.getBlockPos();
        BlockState state = getWorld().getBlockState(pos);
        if (state.getBlock() instanceof SeatBlock seatBlock) {
            return seatBlock.getSeatHeight(state);
        }
        return 0f;
    }

    // This allows the seat entity to get moved by a piston
    @Override
    protected Vec3d adjustMovementForPiston(Vec3d movement) {
        return super.adjustMovementForPiston(movement);
    }

    private boolean isOffsettingBlock() {
        BlockPos pos = this.getBlockPos();
        BlockState state = this.getWorld().getBlockState(pos);
        return state.getBlock() == ModBlocks.TELESCOPE;
    }
}
