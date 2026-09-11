package net.luckystudio.cozyhome.block.custom.water_holding_blocks;

import net.luckystudio.cozyhome.block.ModBlocks;
import net.luckystudio.cozyhome.block.custom.water_holding_blocks.sink.AbstractSinkBlock;
import net.luckystudio.cozyhome.block.util.ModLiquidCompat;
import net.luckystudio.cozyhome.block.util.ModProperties;
import net.luckystudio.cozyhome.block.util.enums.ContainsBlock;
import net.luckystudio.cozyhome.block.util.interfaces.WaterHoldingBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ItemStackParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public class AbstractWaterHoldingBlockEntity extends BlockEntity {

    public int timer;
    public int soupTime;

    public AbstractWaterHoldingBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        this.timer = 0;
        this.soupTime = 0;
    }

    public static void tick(World world, BlockPos blockPos, BlockState state, AbstractWaterHoldingBlockEntity blockEntity) {

        // Handle soup time
        if (blockEntity.soupTime > 0) {
            if (state.get(ModProperties.CONTAINS) != ContainsBlock.WATER) blockEntity.soupTime = 0;
            blockEntity.soupTime--;
        }

        // If the valve/switch is off, or if it's not a water holding block, return to stop the tick.
        if (!state.get(Properties.TRIGGERED) || !(state.getBlock() instanceof WaterHoldingBlock)) return;

        WaterHoldingBlock waterHoldingBlock = (WaterHoldingBlock) state.getBlock();

        BlockPos pullPos = waterHoldingBlock.pullingPos(state, world, blockPos);

        // Keep the valve/switch state as-is. If it is on, it should begin filling later
        // when a nearby source becomes available, and it should stay on when full.
        if (pullPos == null || waterHoldingBlock.isFull(state)) {
            return;
        }

        // Determine the liquid we should be pulling
        BlockState pullState = world.getBlockState(pullPos);
        ContainsBlock pullingLiquid = ModLiquidCompat.getLiquidFromSource(pullState);
        if (pullingLiquid == ContainsBlock.NONE || !ModLiquidCompat.isValidLiquidSource(pullState, world)) return;

        // Particle positions
        double faucetHeight = state.getBlock() instanceof AbstractSinkBlock ? 0.6625 : 0.55; // raised by one Minecraft pixel to align with the pipe mouth
        Vec3d centerTop = Vec3d.ofCenter(blockPos).add(0.0, faucetHeight, 0.0);

        // The restored quartz sink has a deeper faucet neck than the rewrite model.
        // Move only its emitter toward the actual pipe mouth.
        if (state.isOf(ModBlocks.QUARTZ_SINK_COUNTER)) {
            net.minecraft.util.math.Direction faucetSide = state.get(Properties.HORIZONTAL_FACING);
            centerTop = centerTop.add(
                    faucetSide.getOffsetX() * (3.0D / 16.0D),
                    0.0D,
                    faucetSide.getOffsetZ() * (3.0D / 16.0D)
            );
        }
        Vec3d center = new Vec3d(blockPos.getX() + 0.5, blockPos.getY() + waterHoldingBlock.getLiquidLevelHeight(state), blockPos.getZ() + 0.5);

        // Spawn particles
        if (pullingLiquid == ContainsBlock.HONEY || pullingLiquid == ContainsBlock.CHOCOLATE) {
            spawnCreateLiquidPourParticles(world, pullingLiquid, centerTop, center);
        } else {
            ParticleEffect dripParticle;
            ParticleEffect splashParticle;

            if (pullingLiquid == ContainsBlock.LAVA) {
                dripParticle = ParticleTypes.FALLING_LAVA;
                splashParticle = ParticleTypes.LANDING_LAVA;
            } else {
                dripParticle = ParticleTypes.FALLING_DRIPSTONE_WATER;
                splashParticle = ParticleTypes.SPLASH;
            }

            world.addParticle(dripParticle, centerTop.x, centerTop.y, centerTop.z, 0.0, 0.0, 0.0);
            world.addParticle(splashParticle, center.x, center.y, center.z, 0.0, 0.0, 0.0);
        }

        // Update timer and level
        blockEntity.timer++;

        if (blockEntity.timer < 20) return;
        waterHoldingBlock.addLiquid(state, world, blockPos, pullState, pullPos);
        blockEntity.timer = 0; // Reset timer
    }

    private static void spawnCreateLiquidPourParticles(World world, ContainsBlock liquid, Vec3d centerTop, Vec3d center) {
        ItemStack particleStack = ModLiquidCompat.getSmallVisibleLiquidParticleStack(liquid);
        if (particleStack.isEmpty()) return;

        // ITEM particles are smaller/shorter-lived than BLOCK particles, so the visible
        // pour no longer looks like chunky flakes and should not continue falling below
        // the sink/bathtub for as long. Keep a small droplet at the pipe mouth and put
        // most of the effect right on the liquid surface.
        ItemStackParticleEffect particle = new ItemStackParticleEffect(ParticleTypes.ITEM, particleStack);
        net.minecraft.util.math.random.Random random = world.getRandom();

        double surfaceY = center.y + 0.035D;

        double dripX = (random.nextDouble() - 0.5D) * 0.010D;
        double dripZ = (random.nextDouble() - 0.5D) * 0.010D;
        world.addParticle(particle, centerTop.x, centerTop.y, centerTop.z, dripX, -0.055D, dripZ);

        for (int i = 0; i < 3; i++) {
            double splashX = (random.nextDouble() - 0.5D) * 0.060D;
            double splashY = 0.035D + random.nextDouble() * 0.045D;
            double splashZ = (random.nextDouble() - 0.5D) * 0.060D;
            world.addParticle(particle, center.x, surfaceY, center.z, splashX, splashY, splashZ);
        }
    }

    @Override
    protected void writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        super.writeNbt(nbt, registryLookup);
        nbt.putInt("timer", this.timer);
        nbt.putInt("soupTime", this.soupTime);
    }

    @Override
    protected void readNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        super.readNbt(nbt, registryLookup);
        this.timer = nbt.getInt("timer");
        this.soupTime = nbt.getInt("soupTime");
    }

    @Nullable
    @Override
    public Packet<ClientPlayPacketListener> toUpdatePacket() {
        return BlockEntityUpdateS2CPacket.create(this);
    }

    // This Syncs the Client and Server
    @Override
    public NbtCompound toInitialChunkDataNbt(RegistryWrapper.WrapperLookup registryLookup) {
        return createNbt(registryLookup);
    }
}
