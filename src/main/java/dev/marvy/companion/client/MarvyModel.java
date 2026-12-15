package dev.marvy.companion.client;

import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.util.math.MathHelper;

/**
 * First custom humanoid Marvy model. The geometry is intentionally blocky so
 * it remains readable at Minecraft's native render scale.
 */
public final class MarvyModel extends EntityModel<LivingEntityRenderState> {
    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;
    private final ModelPart cape;
    private final ModelPart hairBack;

    public MarvyModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
        this.body = root.getChild("body");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
        this.cape = root.getChild("cape");
        this.hairBack = head.getChild("hair_back");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();

        ModelPartData head = root.addChild("head",
                ModelPartBuilder.create().uv(0, 0).cuboid(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                ModelTransform.origin(0.0F, -12.0F, 0.0F));
        head.addChild("hair_cap",
                ModelPartBuilder.create().uv(32, 0).cuboid(-4.5F, -8.5F, -4.5F, 9.0F, 3.0F, 9.0F),
                ModelTransform.NONE);
        head.addChild("fringe",
                ModelPartBuilder.create().uv(32, 12).cuboid(-4.0F, -6.0F, -4.6F, 8.0F, 3.0F, 1.0F),
                ModelTransform.NONE);
        head.addChild("hair_back",
                ModelPartBuilder.create().uv(40, 32).cuboid(-4.5F, -1.0F, 2.5F, 9.0F, 12.0F, 2.0F),
                ModelTransform.NONE);
        head.addChild("hair_left",
                ModelPartBuilder.create().uv(40, 32).cuboid(-4.8F, -1.0F, -3.5F, 2.0F, 11.0F, 7.0F),
                ModelTransform.NONE);
        head.addChild("hair_right",
                ModelPartBuilder.create().uv(40, 32).cuboid(2.8F, -1.0F, -3.5F, 2.0F, 11.0F, 7.0F),
                ModelTransform.NONE);

        root.addChild("body",
                ModelPartBuilder.create().uv(0, 16).cuboid(-4.0F, -4.0F, -2.0F, 8.0F, 12.0F, 4.0F)
                        .uv(48, 16).cuboid(-4.2F, -4.2F, -2.2F, 8.4F, 3.0F, 4.4F),
                ModelTransform.NONE);
        root.addChild("cape",
                ModelPartBuilder.create().uv(24, 16).cuboid(-4.0F, -3.0F, 2.1F, 8.0F, 12.0F, 1.0F),
                ModelTransform.origin(0.0F, -3.0F, 0.0F));

        root.addChild("right_arm",
                ModelPartBuilder.create().uv(40, 16).cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.origin(-5.0F, -2.0F, 0.0F));
        root.addChild("left_arm",
                ModelPartBuilder.create().uv(40, 16).mirrored().cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.origin(5.0F, -2.0F, 0.0F));
        root.addChild("right_leg",
                ModelPartBuilder.create().uv(0, 32).cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 10.0F, 4.0F)
                        .uv(24, 32).cuboid(-2.1F, 7.0F, -2.1F, 4.2F, 3.0F, 4.2F),
                ModelTransform.origin(-2.0F, 8.0F, 0.0F));
        root.addChild("left_leg",
                ModelPartBuilder.create().uv(0, 32).mirrored().cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 10.0F, 4.0F)
                        .uv(24, 32).mirrored().cuboid(-2.1F, 7.0F, -2.1F, 4.2F, 3.0F, 4.2F),
                ModelTransform.origin(2.0F, 8.0F, 0.0F));

        return TexturedModelData.of(data, 64, 64);
    }

    @Override
    public void setAngles(LivingEntityRenderState state) {
        float walk = state.limbSwingAnimationProgress;
        float amount = Math.min(state.limbSwingAmplitude, 1.0F);
        head.yaw = state.relativeHeadYaw * (MathHelper.PI / 180.0F);
        head.pitch = state.pitch * (MathHelper.PI / 180.0F);
        rightArm.pitch = MathHelper.cos(walk * 0.6662F + MathHelper.PI) * 2.0F * amount * 0.5F;
        leftArm.pitch = MathHelper.cos(walk * 0.6662F) * 2.0F * amount * 0.5F;
        rightLeg.pitch = MathHelper.cos(walk * 0.6662F) * 1.4F * amount;
        leftLeg.pitch = MathHelper.cos(walk * 0.6662F + MathHelper.PI) * 1.4F * amount;
        cape.pitch = 0.12F + MathHelper.sin(state.age * 0.08F) * 0.045F + amount * 0.12F;
        hairBack.yaw = MathHelper.sin(state.age * 0.06F) * 0.025F;
    }
}
