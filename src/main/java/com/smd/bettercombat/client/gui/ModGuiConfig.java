package com.smd.bettercombat.client.gui;

import com.smd.bettercombat.Tags;
import com.smd.bettercombat.config.DamageConfig;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.common.config.ConfigElement;
import net.minecraftforge.fml.client.config.GuiConfig;

public class ModGuiConfig
        extends GuiConfig
{
    public ModGuiConfig(GuiScreen guiScreen) {
        super(guiScreen, ConfigElement.from(DamageConfig.class).getChildElements(), Tags.MOD_ID, false, false,
              "betterhurttimer.cfg");
    }
}
