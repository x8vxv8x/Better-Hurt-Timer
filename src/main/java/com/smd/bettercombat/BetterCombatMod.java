package com.smd.bettercombat;

import com.smd.bettercombat.config.ConfigurationHandler;
import com.smd.bettercombat.proxy.CommonProxy;

import com.smd.bettercombat.capability.HurtCapability;
import com.smd.bettercombat.combat.damage.DamageRuntime;
import com.smd.bettercombat.command.CommandExport;
import com.smd.bettercombat.config.DamageRules;
import com.smd.bettercombat.handler.EventHandlers;
import com.smd.bettercombat.capability.CapabilityOffhandCooldown;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(modid=Tags.MOD_ID, name= Tags.MOD_NAME, version=Tags.VERSION, guiFactory="com.smd.bettercombat.client.gui.GUIFactory")
public class BetterCombatMod
{
    @SidedProxy(modId = Tags.MOD_ID, clientSide = "com.smd.bettercombat.proxy.ClientProxy",
                                     serverSide = "com.smd.bettercombat.proxy.CommonProxy")
    public static CommonProxy proxy;

    public static Logger LOG = LogManager.getLogger(Tags.MOD_ID);

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        HurtCapability.init();
        MinecraftForge.EVENT_BUS.register(EventHandlers.INSTANCE);
        proxy.preInit(event);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        CapabilityOffhandCooldown.register();
        ConfigurationHandler.createInstLists();
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        DamageRuntime.initServerClock();
        DamageRules.reloadRuntimeCaches();
    }

    @Mod.EventHandler
    public void onServerStarting(FMLServerStartingEvent event) {
        DamageRuntime.resetServerTick();
        event.registerServerCommand(new CommandExport());
    }
}
