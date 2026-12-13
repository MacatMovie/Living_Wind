package com.macatmovie.livingwind.client.instrument;

import com.macatmovie.livingwind.LivingWind;
import com.macatmovie.livingwind.balloon.LooseBalloons;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public final class LooseBalloonRenderer extends EntityRenderer<LooseBalloons> {
    private static final ResourceLocation TEXTURE = LivingWind.id("textures/item/balloon.png");
    public LooseBalloonRenderer(EntityRendererProvider.Context context) { super(context); }
    @Override public ResourceLocation getTextureLocation(LooseBalloons entity) { return TEXTURE; }
    @Override public boolean shouldRender(LooseBalloons entity, net.minecraft.client.renderer.culling.Frustum frustum, double x, double y, double z) {
        return entity.shouldRender(x, y, z) && frustum.isVisible(entity.getBoundingBox().inflate(com.macatmovie.livingwind.balloon.BalloonIds.clientReach(entity.colors().length)));
    }
    @Override public void render(LooseBalloons entity, float yaw, float partialTick, PoseStack stack, MultiBufferSource buffers, int light) {
        stack.pushPose();
        stack.translate(-.5, 0, -.5);
        BalloonRenderer.draw(entity, entity.getUUID().getLeastSignificantBits(), entity.colors(), entity.position(), entity,
            stack, buffers, light, OverlayTexture.NO_OVERLAY);
        stack.popPose();
        super.render(entity, yaw, partialTick, stack, buffers, light);
    }
}
