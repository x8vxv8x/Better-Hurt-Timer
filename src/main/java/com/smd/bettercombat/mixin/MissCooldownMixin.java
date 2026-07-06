package com.smd.bettercombat.mixin;

import com.smd.bettercombat.config.DamageConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Minecraft.class)
public abstract class MissCooldownMixin {
    @org.spongepowered.asm.mixin.injection.Inject(method = "clickMouse", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/PlayerControllerMP;attackEntity(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/entity/Entity;)V"), cancellable = true, require = 1)
    private void bettercombat$checkCharge(org.spongepowered.asm.mixin.injection.callback.CallbackInfo callback) {
        EntityPlayerSP player = Minecraft.getMinecraft().player;
        if (!player.isSpectator() && !com.smd.bettercombat.combat.AttackActions.charged(player, false)) callback.cancel();
    }
    @Redirect(method = "clickMouse", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/entity/EntityPlayerSP;resetCooldown()V"))
    private void bettercombat$resetOnMiss(EntityPlayerSP player) {
        if (!DamageConfig.melee.refoundEnergy) {
            player.resetCooldown();
        }
    }
}
