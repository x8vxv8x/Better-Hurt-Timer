package com.smd.bettercombat.handler;

import com.smd.bettercombat.Tags;
import com.smd.bettercombat.capability.CapabilityOffhandCooldown;
import com.smd.bettercombat.combat.AttackActions;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityInject;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class EventHandlers
{
    public static final EventHandlers INSTANCE = new EventHandlers();

    @CapabilityInject(CapabilityOffhandCooldown.class)
    public static final Capability<CapabilityOffhandCooldown> TUTO_CAP = AttackActions.getNull();

    private EventHandlers() {}

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if( event.phase != TickEvent.Phase.END ) {
            return;
        }
        CapabilityOffhandCooldown cooldown = event.player.getCapability(TUTO_CAP, null);
        if( cooldown != null ) {
            cooldown.tick();
        }
    }

    @SubscribeEvent
    public void onEntityConstruct(AttachCapabilitiesEvent event) {
        if( event.getGenericType() != Entity.class ) {
            return;
        }
        if( event.getObject() instanceof EntityPlayer ) {
            event.addCapability(new ResourceLocation(Tags.MOD_ID, "TUTO_CAP"), new CapabilityOffhandCooldown((EntityPlayer) event.getObject()));
        }

    }
}
