package com.smd.bettercombat.network;

import com.smd.bettercombat.combat.AttackActions;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class PacketOffhandCooldown implements IMessage
{
    public int cooldown;

    public PacketOffhandCooldown(int cooldown) {
        this.cooldown = cooldown;
    }

    @SuppressWarnings("unused")
    public PacketOffhandCooldown() {}

    @Override
    public void fromBytes(ByteBuf buf) {
        this.cooldown = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.cooldown);
    }

    @SideOnly(Side.CLIENT)
    public static class ClientHandler
            implements IMessageHandler<PacketOffhandCooldown, IMessage>
    {
        @Override
        public IMessage onMessage(PacketOffhandCooldown message, MessageContext ctx) {
            Minecraft client = Minecraft.getMinecraft();
            client.addScheduledTask(() -> {
                if (client.player != null) AttackActions.setOffhandCooldown(client.player, message.cooldown);
            });
            return null;
        }
    }
}
