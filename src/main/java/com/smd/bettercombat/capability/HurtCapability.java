package com.smd.bettercombat.capability;

import com.smd.bettercombat.Tags;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTBase;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityInject;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Optional;

@SuppressWarnings("ConstantConditions")
public class HurtCapability implements ICapabilityProvider, Capability.IStorage<HurtCapability> {

    @CapabilityInject(HurtCapability.class)
    public static final Capability<HurtCapability> CAPABILITY = null;

    private long shieldDamageCooldownUntil;

    public boolean canDamageShield(long serverTick) {
        return this.shieldDamageCooldownUntil <= serverTick;
    }

    public void markShieldDamaged(long serverTick, int cooldown) {
        this.shieldDamageCooldownUntil = serverTick + cooldown;
    }

    public static Optional<HurtCapability> get(@Nullable Entity entity) {
        return entity != null ? Optional.ofNullable(entity.getCapability(CAPABILITY, null)) : Optional.empty();
    }

    public static void init() {
        CapabilityManager.INSTANCE.register(HurtCapability.class, new HurtCapability(), HurtCapability::new);
        MinecraftForge.EVENT_BUS.register(new Handler());
    }

    @Override
    public boolean hasCapability(@Nonnull Capability<?> capability, @Nullable EnumFacing facing) {
        return getCapability(capability, facing) != null;
    }

    @Override
    @Nullable
    public <T> T getCapability(@Nonnull Capability<T> capability, @Nullable EnumFacing facing) {
        return capability == CAPABILITY ? CAPABILITY.cast(this) : null;
    }

    @Override
    @Nullable
    public NBTBase writeNBT(Capability<HurtCapability> capability, HurtCapability instance, EnumFacing side) {
        return null;
    }

    @Override
    public void readNBT(Capability<HurtCapability> capability, HurtCapability instance, EnumFacing side, NBTBase nbt) {
    }

    public static class Handler {
        private static final ResourceLocation KEY = new ResourceLocation(Tags.MOD_ID, "HURT");

        @SubscribeEvent
        public void attachCapabilities(AttachCapabilitiesEvent<Entity> event) {
            if (event.getObject() instanceof EntityPlayer) {
                event.addCapability(KEY, CAPABILITY.getDefaultInstance());
            }
        }
    }
}


