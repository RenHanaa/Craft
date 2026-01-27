package com.fox.infinitygojo.capability;

import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.capabilities.AutoRegisterCapability;
import net.minecraftforge.common.util.INBTSerializable;

@AutoRegisterCapability
public interface IInfinityData extends INBTSerializable<CompoundTag> {
    boolean isUnlocked();
    void setUnlocked(boolean value);

    boolean isActive();
    void setActive(boolean value);

    boolean isExhaustionInit();
    void setExhaustionInit(boolean value);

    float getLastExhaustion();
    void setLastExhaustion(float value);

    boolean hasPreEatSnapshot();
    void setPreEatSnapshot(boolean value);

    int getPreFood();
    void setPreFood(int value);

    float getPreSaturation();
    void setPreSaturation(float value);
}
