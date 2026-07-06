package com.smd.bettercombat.combat;

import com.smd.bettercombat.config.DamageConfig;
import com.smd.bettercombat.config.DamageRules;
import com.smd.bettercombat.config.ConfigurationHandler;

import com.smd.bettercombat.mixin.SwingTimerAccessor;

import com.smd.bettercombat.handler.EventHandlers;
import com.smd.bettercombat.capability.CapabilityOffhandCooldown;
import com.google.common.collect.Multimap;
import net.minecraft.entity.Entity;
import net.minecraft.entity.IEntityOwnable;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

public final class AttackActions
{

    private AttackActions() {}

    public static boolean charged(EntityPlayer player, boolean offhand) {
        ItemStack stack = offhand ? player.getHeldItemOffhand() : player.getHeldItemMainhand();
        double threshold = DamageRules.threshold(player, stack.getItem().getRegistryName());
        if (!offhand) return player.getCooledAttackStrength(0.5F) >= threshold;
        int remaining = execNullable(player.getCapability(EventHandlers.TUTO_CAP, null), CapabilityOffhandCooldown::getOffhandCooldown, 0);
        return 1.0D - remaining / (double) getOffhandCooldown(player) >= threshold;
    }

    public static <T> void execNullable(@Nullable T obj, Consumer<T> onNonNull) {
        if( obj != null ) {
            onNonNull.accept(obj);
        }
    }

    public static <T, R> R execNullable(@Nullable T obj, Function<T, R> onNonNull, R orElse) {
        if( obj != null ) {
            return onNonNull.apply(obj);
        }

        return orElse;
    }

    public static int getOffhandCooldown(EntityPlayer player) {
        Multimap<String, AttributeModifier> modifiers = player.getHeldItemOffhand().getAttributeModifiers(EntityEquipmentSlot.MAINHAND);
        double speed = 4.0D;
        for( Map.Entry<String, AttributeModifier> modifier : modifiers.entries()) {
            if( modifier.getKey().contains("attackSpeed") ) {
                speed = modifier.getValue().getAmount();
            }
        }
        double attackPeriod = 4.0D + speed;
        if( attackPeriod <= 0.0D ) {
            return 20;
        }

        return Math.max(1, (int) (20.0F / attackPeriod));
    }

    public static boolean canAttackOffhandTarget(EntityPlayerMP player, Entity target) {
        return canSwingOffhandFromServer(player) && target != null && target != player && target.world == player.world
                && isPvpAllowed(player, target) && EntityReach.inRange(player, target) && isOffhandTargetAllowed(player, target);
    }

    public static boolean canSwingOffhandFromServer(EntityPlayerMP player) {
        if( player == null || player.isSpectator() || !player.getActiveItemStack().isEmpty() ) {
            return false;
        }

        ItemStack offhandStack = player.getHeldItemOffhand();
        return DamageConfig.melee.enableOffHandAttack && !offhandStack.isEmpty()
               && ConfigurationHandler.isItemAttackUsable(offhandStack.getItem(), player.getHeldItemMainhand())
               && charged(player, true);
    }

    public static void setOffhandCooldown(EntityPlayer player, int cooldown) {
        CapabilityOffhandCooldown capability = player.getCapability(EventHandlers.TUTO_CAP, null);
        if( capability != null ) {
            capability.setOffhandCooldown(Math.max(0, cooldown));
            if( !player.world.isRemote ) {
                capability.sync();
            }
        }
    }

    private static boolean isPvpAllowed(EntityPlayerMP player, Entity targetEntity) {
        if( targetEntity instanceof EntityPlayerMP ) {
            return player.getServer() != null && player.getServer().isPVPEnabled();
        }

        return true;
    }

    private static boolean isOffhandTargetAllowed(EntityPlayerMP player, Entity targetEntity) {
        return ConfigurationHandler.isEntityAttackable(targetEntity)
               && !(targetEntity instanceof IEntityOwnable && ((IEntityOwnable) targetEntity).getOwner() == player);
    }

    public static void attackTargetEntityWithOffhandItem(EntityPlayer player, Entity targetEntity) {
        int cooldown = getOffhandCooldown(player);
        SwingTimerAccessor swingTimer = (SwingTimerAccessor) player;
        int mainhandTicksSinceLastSwing = swingTimer.bettercombat$getSwingTicks();
        int offhandCooldown = execNullable(player.getCapability(EventHandlers.TUTO_CAP, null), CapabilityOffhandCooldown::getOffhandCooldown, 0);
        ItemStack mainhand = player.getHeldItemMainhand();
        ItemStack offhand = player.getHeldItemOffhand();

        boolean swapped = false;
        try {
            player.setHeldItem(EnumHand.MAIN_HAND, offhand);
            player.setHeldItem(EnumHand.OFF_HAND, mainhand);
            swapped = true;
            float cooledStr = 1.0F - offhandCooldown / (float) cooldown;
            swingTimer.bettercombat$setSwingTicks(MathHelper.ceil(player.getCooldownPeriod() * MathHelper.clamp(cooledStr, 0.0F, 1.0F) - 0.5F));

            player.attackTargetEntityWithCurrentItem(targetEntity);
            setOffhandCooldown(player, cooldown);
        } finally {
            ItemStack offhandAfterAttack = swapped ? player.getHeldItemMainhand() : offhand;
            ItemStack mainhandAfterAttack = swapped ? player.getHeldItemOffhand() : mainhand;
            player.setHeldItem(EnumHand.OFF_HAND, offhandAfterAttack);
            player.setHeldItem(EnumHand.MAIN_HAND, mainhandAfterAttack);
            swingTimer.bettercombat$setSwingTicks(mainhandTicksSinceLastSwing);
        }
    }

    /**
     * This returns a null value for those final variables that have their values injected during runtime.
     * Prevents IDEs from warning the user of potential NullPointerExceptions on code using those variables.
     * @param <T> any type
     * @return null
     */
    @Nonnull
    @SuppressWarnings("ConstantConditions")
    public static <T> T getNull() {
        return null;
    }
}
