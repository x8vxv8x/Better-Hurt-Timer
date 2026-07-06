package com.smd.bettercombat.proxy;

import com.smd.bettercombat.client.handler.EventHandlersClient;
import com.smd.bettercombat.network.PacketHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

@SuppressWarnings("unused")
public class ClientProxy extends CommonProxy {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MinecraftForge.EVENT_BUS.register(EventHandlersClient.INSTANCE);
        PacketHandler.registerClientMessages();
    }

}
