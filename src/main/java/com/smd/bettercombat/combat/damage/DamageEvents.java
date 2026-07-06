package com.smd.bettercombat.combat.damage;


import com.smd.bettercombat.Tags;
import com.smd.bettercombat.config.DamageConfig;
import com.smd.bettercombat.capability.HurtCapability;
import com.smd.bettercombat.combat.damage.PreLivingKnockBackEvent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public class DamageEvents {

    private static Set<String> KNOCKBACK_EXEMPT_SOURCES = Collections.emptySet();

    public static void refreshConfigCaches() {
        KNOCKBACK_EXEMPT_SOURCES = new HashSet<>();
        Collections.addAll(KNOCKBACK_EXEMPT_SOURCES, DamageConfig.CONFIG.knockbackFrames.knockbackExemptSource);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onPlayerAttack(AttackEntityEvent event) {
        EntityPlayer player = event.getEntityPlayer();
        if (player.world.isRemote) return;
        if (!com.smd.bettercombat.combat.AttackActions.charged(player, false)) event.setCanceled(true);
    }
    @SubscribeEvent()
    public static void onKnockback(PreLivingKnockBackEvent event) {
        if (isClientWorld(event.getEntityLiving())) return;
        if (KNOCKBACK_EXEMPT_SOURCES.contains(event.getSource().getDamageType())) {
            event.setCanceled(true);
        }
    }

    public static boolean isClientWorld(Entity entity) {
        return entity.getEntityWorld().isRemote;
    }
}

