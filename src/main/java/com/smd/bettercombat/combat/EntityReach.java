package com.smd.bettercombat.combat;

import com.smd.bettercombat.config.DamageConfig;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.util.math.MathHelper;
import java.util.UUID;

public final class EntityReach {
    private EntityReach() {}

    private static final UUID BASE = UUID.fromString("00d4860f-b487-4402-b424-373a52566330");
    public static volatile DamageConfig.Reach clientSettings = new DamageConfig.Reach();

    public static DamageConfig.Reach settings(EntityPlayer player) {
        return player.world.isRemote ? clientSettings : DamageConfig.reach;
    }

    public static void applyBase(EntityPlayer player, boolean creative) {
        DamageConfig.Reach config = settings(player);
        IAttributeInstance attribute = player.getEntityAttribute(EntityPlayer.REACH_DISTANCE);
        double offset = (creative ? config.reachCreative : config.reach) - 5.0D;
        AttributeModifier old = attribute.getModifier(BASE);
        if (old != null && old.getAmount() == offset) return;
        attribute.removeModifier(BASE);
        attribute.applyModifier(new AttributeModifier(BASE, "betterhurttimer:base_reach", offset, 0).setSaved(false));
    }

    public static double blockDistance(EntityPlayer player) {
        return player.getEntityAttribute(EntityPlayer.REACH_DISTANCE).getAttributeValue();
    }

    public static double distance(EntityPlayer player) {
        DamageConfig.Reach config = settings(player);
        double delta = player.isCreative() ? config.entityReachCreative - config.reachCreative : config.entityReach - config.reach;
        return MathHelper.clamp(blockDistance(player) + delta, 0, 1024);
    }

    public static boolean inRange(EntityPlayer player, Entity entity) {
        double limit = distance(player) + 1.0D;
        return BoundingBoxUtil.distanceSq(BoundingBoxUtil.getInteractionBoundingBox(entity, 1.0F), player.getPositionEyes(1.0F)) < limit * limit;
    }
}
