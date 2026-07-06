package com.smd.bettercombat.mixin;

import com.mojang.authlib.GameProfile;
import com.smd.bettercombat.combat.EntityReach;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.GameType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NetworkPlayerInfo.class)
public abstract class ClientGameModeMixin {
    @Shadow public abstract GameProfile getGameProfile();

    @Inject(method = "setGameType", at = @At("HEAD"), require = 1)
    private void bettercombat$changeReach(GameType mode, CallbackInfo callback) {
        Minecraft client = Minecraft.getMinecraft();
        if (client.world == null) return;
        EntityPlayer player = client.world.getPlayerEntityByUUID(getGameProfile().getId());
        if (player != null) EntityReach.applyBase(player, mode == GameType.CREATIVE);
    }
}
