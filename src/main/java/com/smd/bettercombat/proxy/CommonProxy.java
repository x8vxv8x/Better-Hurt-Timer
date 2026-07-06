package com.smd.bettercombat.proxy;

import com.smd.bettercombat.Tags;
import com.smd.bettercombat.network.PacketHandler;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

@SuppressWarnings("unused")
public class CommonProxy
{
    public void preInit(FMLPreInitializationEvent event) {
        PacketHandler.registerMessages(Tags.MOD_ID);
    }

}
