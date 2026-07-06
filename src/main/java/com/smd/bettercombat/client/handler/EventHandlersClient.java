package com.smd.bettercombat.client.handler;


import com.smd.bettercombat.network.PacketHandler;
import com.smd.bettercombat.network.PacketOffhandAttack;
import com.smd.bettercombat.config.DamageConfig;
import com.smd.bettercombat.config.ConfigurationHandler;
import com.smd.bettercombat.combat.AttackActions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.entity.IEntityOwnable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.RayTraceResult;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class EventHandlersClient
{
    public static final EventHandlersClient INSTANCE = new EventHandlersClient();

    private EventHandlersClient() {}

    @SubscribeEvent(priority = EventPriority.NORMAL, receiveCanceled = true)
    public void onMouseEvent(MouseEvent event) {
        KeyBinding useItem = Minecraft.getMinecraft().gameSettings.keyBindUseItem;
        if( DamageConfig.melee.enableOffHandAttack && useItem.getKeyCode() < 0 && event.getButton() == useItem.getKeyCode() + 100 && event.isButtonstate() ) {
            onMouseRightClick();
        }
    }

    public static void onMouseRightClick() {
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer player = mc.player;
        if( player != null && !player.isSpectator() ) {
            if( !player.getActiveItemStack().isEmpty() ) {
                return;
            }
            if (!AttackActions.charged(player, true)) {
                return;
            }
            ItemStack stackOffHand = player.getHeldItemOffhand();

            if( stackOffHand.isEmpty() || !ConfigurationHandler.isItemAttackUsable(stackOffHand.getItem(), player.getHeldItemMainhand()) ) {
                return;
            }

            RayTraceResult mov = mc.objectMouseOver;
            boolean attackTarget = mov != null && shouldAttack(mov.entityHit, player);

            if( mov == null || mov.typeOfHit == RayTraceResult.Type.MISS || attackTarget ) {
                player.swingArm(EnumHand.OFF_HAND);
            }

            if( !DamageConfig.melee.refoundEnergy ) {
                AttackActions.setOffhandCooldown(player, AttackActions.getOffhandCooldown(player));
            }

            PacketHandler.instance.sendToServer(attackTarget
                    ? new PacketOffhandAttack(mov.entityHit.getEntityId()) : new PacketOffhandAttack());
        }
    }

    private static boolean shouldAttack(Entity entHit, EntityPlayer player) {
        if( entHit == null ) {
            return false;
        }

        if( entHit instanceof EntityPlayerMP ) {
            return AttackActions.execNullable(entHit.getServer(), MinecraftServer::isPVPEnabled, false);
        }

        return ConfigurationHandler.isEntityAttackable(entHit) && !(entHit instanceof IEntityOwnable && ((IEntityOwnable) entHit).getOwner() == player);
    }


}
