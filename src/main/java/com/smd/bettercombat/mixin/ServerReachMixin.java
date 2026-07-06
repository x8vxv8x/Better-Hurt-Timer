package com.smd.bettercombat.mixin;

import com.smd.bettercombat.combat.EntityReach;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetHandlerPlayServer;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(NetHandlerPlayServer.class)
public abstract class ServerReachMixin {
    @Shadow public EntityPlayerMP player;

    @ModifyConstant(method = "processPlayerDigging", constant = @Constant(doubleValue = 1.5D, ordinal = 0), require = 1)
    private double bettercombat$digHeight(double original) {
        return player.eyeHeight;
    }
    @Redirect(method = "processUseEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/EntityPlayerMP;getDistanceSq(Lnet/minecraft/entity/Entity;)D"), require = 1)
    private double bettercombat$checkReach(EntityPlayerMP player, Entity entity) {
        return EntityReach.inRange(player, entity) ? 0.0D : Double.POSITIVE_INFINITY;
    }
}
