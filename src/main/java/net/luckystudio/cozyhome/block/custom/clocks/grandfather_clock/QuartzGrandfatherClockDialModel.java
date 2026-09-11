package net.luckystudio.cozyhome.block.custom.clocks.grandfather_clock;

import net.minecraft.client.model.*;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;

/** Centered hour markers and gold centre pin for the restored quartz clock. */
public class QuartzGrandfatherClockDialModel extends Model {
    private final ModelPart dial;
    private final ModelPart knob;

    public QuartzGrandfatherClockDialModel(ModelPart root) {
        super(RenderLayer::getEntityCutoutNoCullZOffset);
        this.dial = root.getChild("dial");
        this.knob = root.getChild("knob");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData root = modelData.getRoot();
        root.addChild("dial", ModelPartBuilder.create().uv(0, 0)
                        .cuboid(-4.5F, -4.5F, 0.40F, 9.0F, 9.0F, 0.0F, new Dilation(0.0F)),
                ModelTransform.pivot(0.0F, -13.0F, -7.5F));
        root.addChild("knob", ModelPartBuilder.create().uv(18, 0)
                        .cuboid(-1.0F, -1.0F, -0.50F, 2.0F, 2.0F, 1.0F, new Dilation(0.0F)),
                ModelTransform.pivot(0.0F, -13.0F, -7.5F));
        return TexturedModelData.of(modelData, 32, 16);
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        dial.render(matrices, vertices, light, overlay, color);
        knob.render(matrices, vertices, light, overlay, color);
    }

}
