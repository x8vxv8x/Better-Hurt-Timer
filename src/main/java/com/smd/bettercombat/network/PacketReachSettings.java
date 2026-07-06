package com.smd.bettercombat.network;

import com.smd.bettercombat.combat.EntityReach;
import com.smd.bettercombat.combat.damage.DamageRuntime;
import com.smd.bettercombat.config.DamageConfig;
import io.netty.buffer.ByteBuf;
import com.smd.bettercombat.config.DamageRules;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacketReachSettings implements IMessage {
    private DamageConfig.Reach settings = DamageConfig.reach;
    private double minimum = DamageConfig.CONFIG.attackFrames.attackThresholdPlayer;
    private java.util.Map<ResourceLocation, Double> overrides;

    public void toBytes(ByteBuf buffer) {
        buffer.writeDouble(settings.reach).writeDouble(settings.reachCreative)
                .writeDouble(settings.entityReach).writeDouble(settings.entityReachCreative)
                .writeBoolean(settings.forceInteractionInsideVehicles);
        java.util.Map<net.minecraft.util.ResourceLocation, Double> rules = DamageRuntime.ATTACK_ITEM_THRESHOLDS;
        buffer.writeDouble(minimum).writeInt(rules.size());
        rules.forEach((item, value) -> {
            ByteBufUtils.writeUTF8String(buffer, item.toString());
            buffer.writeDouble(value);
        });
    }

    public void fromBytes(ByteBuf buffer) {
        settings = new DamageConfig.Reach();
        settings.reach = buffer.readDouble();
        settings.reachCreative = buffer.readDouble();
        settings.entityReach = buffer.readDouble();
        settings.entityReachCreative = buffer.readDouble();
        settings.forceInteractionInsideVehicles = buffer.readBoolean();
        minimum = buffer.readDouble();
        overrides = new java.util.HashMap<>();
        int count = buffer.readInt();
        for (int index = 0; index < count; index++) {
            overrides.put(new ResourceLocation(ByteBufUtils.readUTF8String(buffer)), buffer.readDouble());
        }
    }

    public static class Handler implements IMessageHandler<PacketReachSettings, IMessage> {
        public IMessage onMessage(PacketReachSettings message, MessageContext context) {
            DamageRules.setClientThresholds(message.minimum, message.overrides);
            EntityReach.clientSettings = message.settings;
            return null;
        }
    }
}
