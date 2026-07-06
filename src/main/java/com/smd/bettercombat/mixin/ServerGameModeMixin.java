package com.smd.bettercombat.mixin;

import com.smd.bettercombat.combat.EntityReach;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.management.PlayerInteractionManager;
import net.minecraft.world.GameType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerInteractionManager.class)
public abstract class ServerGameModeMixin {
    @Shadow public EntityPlayerMP player;

    @Inject(method = "setGameType", at = @At("HEAD"), require = 1)
    private void bettercombat$changeReach(GameType mode, CallbackInfo callback) {
        if (player != null) EntityReach.applyBase(player, mode == GameType.CREATIVE);
    }
}
