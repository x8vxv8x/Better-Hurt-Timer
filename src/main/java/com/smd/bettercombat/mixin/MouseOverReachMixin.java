package com.smd.bettercombat.mixin;

import com.smd.bettercombat.combat.EntityReach;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.util.EntitySelectors;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderer.class)
public abstract class MouseOverReachMixin {
    @Shadow private Entity pointedEntity;

    @Inject(method = "getMouseOver", at = @At("HEAD"), cancellable = true)
    private void bettercombat$pick(float partialTicks, CallbackInfo callback) {
        Minecraft client = Minecraft.getMinecraft();
        Entity view = client.getRenderViewEntity();
        if (view == null || client.player == null || client.world == null) return;
        RayTraceResult pick = com.smd.bettercombat.client.EntityRendererHook.pointedObject(view, client.player,
                client.world, partialTicks);
        client.objectMouseOver = pick;
        pointedEntity = pick.entityHit;
        client.pointedEntity = pointedEntity;
        callback.cancel();
    }
}
