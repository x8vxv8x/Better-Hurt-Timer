package com.smd.bettercombat.mixin;

import com.smd.bettercombat.config.DamageConfig;
import com.smd.bettercombat.config.DamageRules;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(EntityLivingBase.class)
public abstract class HurtTimeMixin {
    @Shadow protected float lastDamage;

    @Unique
    private static boolean bettercombat$bypassesWindow(EntityLivingBase target, DamageSource source) {
        return source.getTrueSource() instanceof EntityPlayer && !(target instanceof EntityPlayer)
                && !DamageRules.isProtected(target);
    }

    @Redirect(method = "attackEntityFrom", at = @At(value = "FIELD", target = "Lnet/minecraft/entity/EntityLivingBase;hurtResistantTime:I", opcode = Opcodes.GETFIELD))
    private int readWindow(EntityLivingBase target, DamageSource source, float amount) {
        return bettercombat$bypassesWindow(target, source) ? 0 : target.hurtResistantTime;
    }

    @Redirect(method = "attackEntityFrom", at = @At(value = "FIELD", target = "Lnet/minecraft/entity/EntityLivingBase;lastDamage:F", opcode = Opcodes.PUTFIELD))
    private void writeDamage(EntityLivingBase target, float damage, DamageSource source, float amount) {
        if (!bettercombat$bypassesWindow(target, source)) lastDamage = damage;
    }

    @Redirect(method = "attackEntityFrom", at = @At(value = "FIELD", target = "Lnet/minecraft/entity/EntityLivingBase;hurtResistantTime:I", opcode = Opcodes.PUTFIELD))
    private void writeWindow(EntityLivingBase target, int vanillaTime, DamageSource source, float amount) {
        if (target instanceof EntityPlayer) {
            target.hurtResistantTime = bettercombat$windowTimer(target, DamageConfig.CONFIG.damageFrames.hurtResistantTimePlayer);
        } else if (DamageRules.isProtected(target)) {
            target.hurtResistantTime = vanillaTime;
        } else if (!(source.getTrueSource() instanceof EntityPlayer)) {
            int duration = DamageConfig.CONFIG.damageFrames.nonDirectDamageResistantTime;
            target.hurtResistantTime = duration < 0 ? vanillaTime : bettercombat$windowTimer(target, duration);
        }
    }

    @Unique
    private static int bettercombat$windowTimer(EntityLivingBase target, int duration) {
        return duration == 0 ? 0 : (int) Math.min(Integer.MAX_VALUE, (long) target.maxHurtResistantTime / 2 + duration);
    }
}

