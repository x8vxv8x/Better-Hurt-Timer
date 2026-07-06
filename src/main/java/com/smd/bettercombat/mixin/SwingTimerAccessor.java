package com.smd.bettercombat.mixin;

import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EntityLivingBase.class)
public interface SwingTimerAccessor {
    @Accessor("ticksSinceLastSwing")
    int bettercombat$getSwingTicks();

    @Accessor("ticksSinceLastSwing")
    void bettercombat$setSwingTicks(int ticks);
}
