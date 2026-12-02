package com.macatmovie.livingwind.client.compat;

import com.macatmovie.livingwind.client.ClientWindState;
import com.macatmovie.livingwind.compat.ImmersiveEngineeringGliderMath;
import com.macatmovie.livingwind.wind.GameplayShelter;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** IE uses vanilla fall-flying for its chest-equipped glider on both supported versions. */
public final class ImmersiveEngineeringGliderWind {
    private static final ResourceLocation GLIDER = ResourceLocation.tryParse("immersiveengineering:glider");
    private ImmersiveEngineeringGliderWind() {}

    /** Called once on the locally controlled player, before generic Entity Wind. */
    public static boolean tick(Player player) {
        float influence = ClientWindState.ieGliderWindInfluence();
        if (!(influence > 0) || !player.isFallFlying() || !player.isAlive() || player.isSpectator()
                || player.getAbilities().flying || player.isPassenger() || player.onGround()
                || player.isInWaterOrBubble() || player.isInLava()
                || !GLIDER.equals(BuiltInRegistries.ITEM.getKey(player.getItemBySlot(EquipmentSlot.CHEST).getItem()))) return false;
        // A recognized glider owns the wind path even when shelter cancels its force.
        if (!GameplayShelter.openSky(player.level(), player.blockPosition().above())) return true;
        Vec3 v = player.getDeltaMovement();
        var impulse = ImmersiveEngineeringGliderMath.impulse(v.x, v.y, v.z,
            ClientWindState.localWindX(), ClientWindState.localWindZ(), influence);
        if (impulse.x() != 0 || impulse.z() != 0) {
            player.setDeltaMovement(v.add(impulse.x(), 0, impulse.z()));
            player.hasImpulse = true;
        }
        return true;
    }
}
