package com.macatmovie.livingwind.mixin;

import com.macatmovie.livingwind.client.ParticularLeafCompat;
import com.macatmovie.livingwind.client.ParticleSourceCompat;
import com.macatmovie.livingwind.client.ParticleWindFilter;
import com.macatmovie.livingwind.client.AtmosphericsDustCompat;
import com.macatmovie.livingwind.client.SkyLandsParticleWindCompat;
import com.macatmovie.livingwind.client.access.WindParticleAccess;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleEngine.class)
public abstract class ParticleEngineMixin {
    @Inject(method = "createParticle", at = @At("HEAD"), cancellable = true)
    private void livingwind$beginParticleCreate(
        ParticleOptions options,
        double x, double y, double z,
        double xSpeed, double ySpeed, double zSpeed,
        CallbackInfoReturnable<Particle> cir
    ) {
        // Filter Atmospherics' desert dust before it is constructed, avoiding
        // stationary clouds in calm weather and reducing the particle workload.
        ResourceLocation id = BuiltInRegistries.PARTICLE_TYPE.getKey(options.getType());
        // Ecliptic Seasons' leaves have their own spawn logic. Suppress them at
        // creation when native leaves are selected, avoiding unnecessary particle
        // allocations and leaving Ecliptic's other seasonal effects untouched.
        if (id != null && "eclipticseasons".equals(id.getNamespace())
                && "fallen_leaves".equals(id.getPath())
                && !com.macatmovie.livingwind.client.ParticleWindFilter.shouldSpawnEclipticLeaves()) {
            cir.setReturnValue(null);
            return;
        }
        if (!AtmosphericsDustCompat.shouldSpawn(id, x, y, z)) {
            cir.setReturnValue(null);
            return;
        }
        if (!ParticularLeafCompat.beginCreate(options, x, y, z, xSpeed, ySpeed, zSpeed)) {
            cir.setReturnValue(null);
        }
    }

    @Inject(method = "add", at = @At("HEAD"), cancellable = true)
    private void livingwind$particularLeafDensity(Particle particle, CallbackInfo ci) {
        if (!ParticularLeafCompat.allowCurrentAdd()) {
            ci.cancel();
            return;
        }
        // Lodestone particle types are shared by other mods. Protect Malum's
        // scripted ritual and altar emissions even when added without an ID.
        if (particle instanceof WindParticleAccess access
                && particle.getClass().getName().startsWith("team.lodestar.lodestone.")
                && StackWalker.getInstance().walk(frames -> frames.anyMatch(frame -> {
                    String emitter = frame.getClassName();
                    return emitter.equals("com.sammy.malum.visual_effects.TotemParticleEffects")
                            || emitter.equals("com.sammy.malum.visual_effects.SpiritAltarParticleEffects");
                }))) {
            access.livingwind$setSourceAnchored(true);
        }
    }

    @Inject(method = "createParticle", at = @At("RETURN"))
    private void livingwind$captureParticleTypeAndFinishDensity(
        ParticleOptions options,
        double x, double y, double z,
        double xSpeed, double ySpeed, double zSpeed,
        CallbackInfoReturnable<Particle> cir
    ) {
        Particle particle = cir.getReturnValue();
        if (particle instanceof WindParticleAccess access) {
            ResourceLocation id = BuiltInRegistries.PARTICLE_TYPE.getKey(options.getType());
            access.livingwind$setParticleType(id);
            // Scorchful also uses dust_grain for a scripted Heat Vision burst;
            // only the larger (scale 10) sandstorm cloud should use ambient wind.
            access.livingwind$setScorchfulStormDust(
                com.macatmovie.livingwind.client.ParticleWindFilter.isScorchfulStormParticleOptions(options, id));
            if (SkyLandsParticleWindCompat.sourceAnchoredAtSpawn(id, x, y, z, xSpeed, ySpeed, zSpeed)
                    || ParticleSourceCompat.isHybridVentSmoke(id, x, y, z, xSpeed, ySpeed, zSpeed))
                access.livingwind$setSourceAnchored(true);
            // TFC's constructor adds its climate wind to the original emitter velocity.
            // Remove ONLY that native component when our generic wind is active; the
            // normal Particle.move hook provides continuously changing LW drift.
            if (ParticleSourceCompat.isTfcSmoke(id)
                    && "net.dries007.tfc.client.particle.VariableHeightSmokeParticle".equals(particle.getClass().getName())
                    && ParticleWindFilter.replacesTfcSmokeWind(id, particle)) {
                access.livingwind$setHorizontalVelocity(xSpeed, zSpeed);
            }
        }
        ParticularLeafCompat.finishCreate((ParticleEngine) (Object) this, particle);
    }
}
