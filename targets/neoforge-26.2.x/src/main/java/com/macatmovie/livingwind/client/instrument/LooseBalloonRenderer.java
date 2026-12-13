package com.macatmovie.livingwind.client.instrument;

import com.macatmovie.livingwind.LivingWind;
import com.macatmovie.livingwind.balloon.LooseBalloons;
import com.macatmovie.livingwind.balloon.BalloonIds;
import net.minecraft.world.phys.AABB;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
public final class LooseBalloonRenderer extends EntityRenderer<LooseBalloons,LooseBalloonRenderer.State> {
    public LooseBalloonRenderer(EntityRendererProvider.Context context){super(context);}
    public static final class State extends EntityRenderState {
        final BalloonRenderer.Group group = new BalloonRenderer.Group();
    }
    // Mob tethers and free bunches use the same entity. Only its strings
    // start at the entity origin. Cover the full swing without changing hits.
    protected AABB getBoundingBoxForCulling(LooseBalloons entity) {
        return entity.getBoundingBox().inflate(BalloonIds.clientReach(entity.colors().length));
    }
    protected AABB getBoundingBoxForCulling(LooseBalloons entity,float partial) {
        return new AABB(entity.getPosition(partial),entity.position())
            .inflate(BalloonIds.clientReach(entity.colors().length));
    }

    @Override public State createRenderState(){return new State();}
    @Override public void extractRenderState(LooseBalloons entity,State state,float partial){
        super.extractRenderState(entity,state,partial);
        BalloonRenderer.sample(state.group,entity,entity.getUUID().getLeastSignificantBits(),entity.colors(),entity.getPosition(partial),entity);
    }
    @Override public void submit(State state,PoseStack pose,SubmitNodeCollector collector,CameraRenderState camera){
        pose.pushPose();
        pose.translate(-.5,0,-.5);
        BalloonRenderer.draw(state.group,pose,collector,state.lightCoords);
        pose.popPose();
    }
}
