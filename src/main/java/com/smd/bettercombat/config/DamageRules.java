package com.smd.bettercombat.config;

import com.smd.bettercombat.BetterCombatMod;
import com.smd.bettercombat.combat.damage.DamageEvents;
import com.smd.bettercombat.combat.damage.DamageRuntime;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.player.EntityPlayer;
import java.util.function.ToDoubleFunction;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class DamageRules {
    private static final Pattern ATTACK_RULE = Pattern.compile("^(.*:.*):((\\d*\\.)?\\d+)$");

    private static final java.util.Set<ResourceLocation> PROTECTED = new java.util.HashSet<>();

    public static boolean isProtected(net.minecraft.entity.Entity entity) {
        return !PROTECTED.isEmpty() && PROTECTED.contains(DamageRuntime.getEntityLocation(entity));
    }

    private static volatile ToDoubleFunction<ResourceLocation> clientThresholds;

    public static void setClientThresholds(double minimum, Map<ResourceLocation, Double> overrides) {
        clientThresholds = item -> overrides.getOrDefault(item, minimum);
    }

    public static double threshold(EntityPlayer player, ResourceLocation item) {
        ToDoubleFunction<ResourceLocation> synced = clientThresholds;
        if (player.world.isRemote && synced != null) return synced.applyAsDouble(item);
        return DamageRuntime.ATTACK_ITEM_THRESHOLDS.getOrDefault(item, DamageConfig.CONFIG.attackFrames.attackThresholdPlayer);
    }

    private DamageRules() {}

    public static void reloadRuntimeCaches() {
        loadAttackRules(DamageConfig.CONFIG.attackFrames.itemSource, DamageRuntime.ATTACK_ITEM_THRESHOLDS);
        PROTECTED.clear();
        for (String id : DamageConfig.CONFIG.damageFrames.entityBlacklist) {
            PROTECTED.add(new ResourceLocation(id.trim()));
        }
        DamageEvents.refreshConfigCaches();
    }

    private static void loadAttackRules(String[] entries, Map<ResourceLocation, Double> thresholds) {
        thresholds.clear();
        for (String entry : entries) {
            Matcher matcher = ATTACK_RULE.matcher(entry);
            if (matcher.matches()) {
                thresholds.put(new ResourceLocation(matcher.group(1)), Double.parseDouble(matcher.group(2)));
            } else {
                BetterCombatMod.LOG.warn("Invalid attack frame rule: {}", entry);
            }
        }
    }
}
