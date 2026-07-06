package com.smd.bettercombat.combat;

import com.smd.bettercombat.Tags;
import com.smd.bettercombat.network.PacketHandler;
import com.smd.bettercombat.network.PacketReachSettings;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class ReachEvents {
    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        PacketHandler.instance.sendTo(new PacketReachSettings(), (EntityPlayerMP) event.player);
        EntityReach.applyBase(event.player, event.player.isCreative());
    }

    @SubscribeEvent
    public static void respawn(PlayerEvent.PlayerRespawnEvent event) {
        EntityReach.applyBase(event.player, event.player.isCreative());
    }

    @SubscribeEvent
    public static void dimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        EntityReach.applyBase(event.player, event.player.isCreative());
    }
}
