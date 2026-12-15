package dev.marvy.companion.client;

import dev.marvy.companion.MarvyMod;
import dev.marvy.companion.entity.MarvyEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.util.Identifier;

public final class MarvyEntityRenderer extends MobEntityRenderer<MarvyEntity, LivingEntityRenderState, MarvyModel> {
    private static final Identifier TEXTURE = Identifier.of(MarvyMod.MOD_ID, "textures/entity/marvy.png");

    public MarvyEntityRenderer(EntityRendererFactory.Context context) {
        super(context, new MarvyModel(MarvyModel.getTexturedModelData().createModel()), 0.35F);
    }

    @Override
    public LivingEntityRenderState createRenderState() {
        return new LivingEntityRenderState();
    }

    @Override
    public Identifier getTexture(LivingEntityRenderState state) {
        return TEXTURE;
    }
}
