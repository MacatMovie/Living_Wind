package com.macatmovie.livingwind.mixin;

import com.macatmovie.livingwind.client.compat.InteractiveFoliageWindCompat;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * IF 26.1/26.2 uses vanilla's preprocessed shader sources; 26.3 also reads
 * includes directly. Cover both without replacing anyone's installed assets.
 * No resources outside IF's exact sway include are changed.
 */
@Mixin(MultiPackResourceManager.class)
public abstract class InteractiveFoliageResourceMixin {
    @Inject(method = "getResource(Lnet/minecraft/resources/Identifier;)Ljava/util/Optional;", at = @At("RETURN"), cancellable = true, require = 0)
    private void livingwind$foliageResource(Identifier id, CallbackInfoReturnable<Optional<Resource>> cir) {
        Optional<Resource> found = cir.getReturnValue();
        if (found != null && found.isPresent() && InteractiveFoliageWindCompat.isSwayInclude(id)) {
            cir.setReturnValue(found.map(InteractiveFoliageWindCompat::wrapSwayResource));
        }
    }

    @Inject(method = "listResources(Ljava/lang/String;Ljava/util/function/Predicate;)Ljava/util/Map;", at = @At("RETURN"), cancellable = true, require = 0)
    private void livingwind$foliageResources(String path, Predicate<Identifier> filter,
            CallbackInfoReturnable<Map<Identifier, Resource>> cir) {
        Map<Identifier, Resource> found = cir.getReturnValue();
        if (found == null) return;
        // Copy only when the specific include is present, preserving all other
        // resource lookups and avoiding changes to the manager's own map.
        Identifier id = InteractiveFoliageWindCompat.swayIncludeId();
        Resource resource = found.get(id);
        if (resource != null) {
            Map<Identifier, Resource> patched = new LinkedHashMap<>(found);
            patched.put(id, InteractiveFoliageWindCompat.wrapSwayResource(resource));
            cir.setReturnValue(patched);
        }
    }
}
