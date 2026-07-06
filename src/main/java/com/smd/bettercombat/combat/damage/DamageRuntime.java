package com.smd.bettercombat.combat.damage;

import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.registry.EntityEntry;
import net.minecraftforge.fml.common.registry.EntityRegistry;

import javax.annotation.Nullable;
import java.util.LinkedHashMap;
import java.util.Map;

public final class DamageRuntime {

    public static final Map<ResourceLocation, Double> ATTACK_ITEM_THRESHOLDS = new LinkedHashMap<>();

    private static final ServerClock SERVER_CLOCK = new ServerClock();
    private static boolean serverClockRegistered;
    private static long serverTick;

    private DamageRuntime() {
    }

    public static void initServerClock() {
        if (!serverClockRegistered) {
            MinecraftForge.EVENT_BUS.register(SERVER_CLOCK);
            serverClockRegistered = true;
        }
    }

    public static void resetServerTick() {
        serverTick = 0L;
    }

    public static long serverTick() {
        return serverTick;
    }

    @Nullable
    public static ResourceLocation getEntityLocation(@Nullable Entity entity) {
        if (entity == null) {
            return null;
        }
        EntityEntry entry = EntityRegistry.getEntry(entity.getClass());
        return entry != null ? entry.getRegistryName() : null;
    }

    private static class ServerClock {
        @SubscribeEvent
        public void onServerTick(TickEvent.ServerTickEvent event) {
            if (event.phase == TickEvent.Phase.START) {
                serverTick++;
            }
        }
    }
}


