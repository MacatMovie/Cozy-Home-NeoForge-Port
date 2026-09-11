package net.luckystudio.cozyhome.block.custom.clocks.grandfather_clock;

import com.google.common.collect.Maps;
import net.luckystudio.cozyhome.CozyHome;
import net.luckystudio.cozyhome.block.util.ModProperties;
import net.luckystudio.cozyhome.block.util.enums.TripleTallBlock;
import net.luckystudio.cozyhome.client.ModEntityModelLayers;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.state.property.Properties;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.RotationPropertyHelper;

import java.util.Map;

public class GrandfatherClockBlockEntityRenderer implements BlockEntityRenderer<GrandfatherClockBlockEntity> {
    private static final Identifier QUARTZ_DIAL_TEXTURE = Identifier.of(CozyHome.MOD_ID, "textures/block/grandfather_clock/quartz_grandfather_clock_dial.png");
    private final GrandfatherClockModel grandfatherClock;
    private final QuartzGrandfatherClockDialModel quartzDial;
    private static final Map<GrandfatherClockBlock.GrandfatherClockType, Identifier> TEXTURES = Util.make(Maps.newHashMap(), map -> {
        map.put(GrandfatherClockBlock.Type.OAK, Identifier.of(CozyHome.MOD_ID,"textures/block/grandfather_clock/oak_grandfather_clock.png"));
        map.put(GrandfatherClockBlock.Type.SPRUCE, Identifier.of(CozyHome.MOD_ID,"textures/block/grandfather_clock/spruce_grandfather_clock.png"));
        map.put(GrandfatherClockBlock.Type.BIRCH, Identifier.of(CozyHome.MOD_ID,"textures/block/grandfather_clock/birch_grandfather_clock.png"));
        map.put(GrandfatherClockBlock.Type.JUNGLE, Identifier.of(CozyHome.MOD_ID,"textures/block/grandfather_clock/jungle_grandfather_clock.png"));
        map.put(GrandfatherClockBlock.Type.ACACIA, Identifier.of(CozyHome.MOD_ID,"textures/block/grandfather_clock/acacia_grandfather_clock.png"));
        map.put(GrandfatherClockBlock.Type.DARK_OAK, Identifier.of(CozyHome.MOD_ID,"textures/block/grandfather_clock/dark_oak_grandfather_clock.png"));
        map.put(GrandfatherClockBlock.Type.MANGROVE, Identifier.of(CozyHome.MOD_ID,"textures/block/grandfather_clock/mangrove_grandfather_clock.png"));
        map.put(GrandfatherClockBlock.Type.CHERRY, Identifier.of(CozyHome.MOD_ID,"textures/block/grandfather_clock/cherry_grandfather_clock.png"));
        map.put(GrandfatherClockBlock.Type.BAMBOO, Identifier.of(CozyHome.MOD_ID,"textures/block/grandfather_clock/bamboo_grandfather_clock.png"));
        map.put(GrandfatherClockBlock.Type.CRIMSON, Identifier.of(CozyHome.MOD_ID,"textures/block/grandfather_clock/crimson_grandfather_clock.png"));
        map.put(GrandfatherClockBlock.Type.WARPED, Identifier.of(CozyHome.MOD_ID,"textures/block/grandfather_clock/warped_grandfather_clock.png"));
        map.put(GrandfatherClockBlock.Type.QUARTZ, Identifier.of(CozyHome.MOD_ID,"textures/block/grandfather_clock/quartz_grandfather_clock.png"));
        map.put(GrandfatherClockBlock.Type.PRINCESS, Identifier.of(CozyHome.MOD_ID,"textures/block/grandfather_clock/princess_grandfather_clock.png"));
        map.put(GrandfatherClockBlock.Type.IRON, Identifier.of(CozyHome.MOD_ID,"textures/block/grandfather_clock/iron_grandfather_clock.png"));
        map.put(GrandfatherClockBlock.Type.GLASS, Identifier.of(CozyHome.MOD_ID,"textures/block/grandfather_clock/glass_grandfather_clock.png"));
        map.put(GrandfatherClockBlock.Type.UNDEAD, Identifier.of(CozyHome.MOD_ID,"textures/block/grandfather_clock/undead_grandfather_clock.png"));
        map.put(GrandfatherClockBlock.Type.OMINOUS, Identifier.of(CozyHome.MOD_ID,"textures/block/grandfather_clock/ominous_grandfather_clock_inactive.png"));
    });

    @Override
    public int getRenderDistance() {
        return 64;
    }

    public GrandfatherClockBlockEntityRenderer(BlockEntityRendererFactory.Context ctx) {
        this.grandfatherClock = new GrandfatherClockModel(ctx.getLayerModelPart(ModEntityModelLayers.GRANDFATHER_CLOCK));
        this.quartzDial = new QuartzGrandfatherClockDialModel(ctx.getLayerModelPart(ModEntityModelLayers.QUARTZ_GRANDFATHER_CLOCK_DIAL));
    }

    @Override
    public void render(GrandfatherClockBlockEntity entity, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, int overlay) {
        BlockState blockState = entity.getCachedState();
        if (blockState.get(ModProperties.TRIPLE_TALL_BLOCK) != TripleTallBlock.TOP) return;

        matrices.push();
        matrices.translate(0.5, -0.5, 0.5);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(180));

        GrandfatherClockBlock.GrandfatherClockType clockType = ((GrandfatherClockBlock) blockState.getBlock()).getGrandfatherClockType();
        float renderRotation = clockType == GrandfatherClockBlock.Type.QUARTZ
                ? RotationPropertyHelper.toDegrees(blockState.get(Properties.ROTATION))
                : ModProperties.setSeatRotationFromRotation(blockState);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(renderRotation));

        float hourAngle = lerpAngleDegrees(tickDelta, entity.lastHourHandAngle, entity.currentHourHandAngle);
        float minuteAngle = lerpAngleDegrees(tickDelta, entity.lastMinuteHandAngle, entity.currentMinuteHandAngle);
        float pendulumAngle = MathHelper.lerp(tickDelta, entity.lastPendulumAngle, entity.currentPendulumAngle);
        grandfatherClock.setAngles(
                hourAngle * ((float) Math.PI / 180.0F),
                minuteAngle * ((float) Math.PI / 180.0F),
                pendulumAngle * ((float) Math.PI / 180.0F));

        VertexConsumer clockVertices = vertexConsumers.getBuffer(getGrandfatherClockRenderLayer(clockType, blockState));
        if (clockType == GrandfatherClockBlock.Type.QUARTZ) {
            // Align with the restored baked face and keep the dial and hands outside it.
            matrices.translate(0.0D, -3.0D / 16.0D, -5.0D / 64.0D);
            VertexConsumer dialVertices = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCullZOffset(QUARTZ_DIAL_TEXTURE));
            quartzDial.render(matrices, dialVertices, light, overlay);
            grandfatherClock.renderHands(matrices, clockVertices, light, overlay);
        } else {
            grandfatherClock.render(matrices, clockVertices, light, overlay);
        }
        matrices.pop();
    }

    private static float lerpAngleDegrees(float tickDelta, float start, float end) {
        return start + tickDelta * MathHelper.wrapDegrees(end - start);
    }

    public static RenderLayer getGrandfatherClockRenderLayer(GrandfatherClockBlock.GrandfatherClockType type, BlockState blockState) {
        Identifier identifier;
        if (type == GrandfatherClockBlock.Type.OMINOUS) {
            identifier = blockState.get(Properties.TRIGGERED)
                    ? Identifier.of(CozyHome.MOD_ID, "textures/block/grandfather_clock/ominous_grandfather_clock_active.png")
                    : Identifier.of(CozyHome.MOD_ID, "textures/block/grandfather_clock/ominous_grandfather_clock_inactive.png");
        } else {
            identifier = TEXTURES.get(type);
        }
        return RenderLayer.getEntityCutoutNoCullZOffset(identifier);
    }
}
