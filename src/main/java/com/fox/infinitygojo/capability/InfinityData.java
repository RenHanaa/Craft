package com.fox.infinitygojo.capability;

import net.minecraft.nbt.CompoundTag;

public class InfinityData implements IInfinityData {
    private boolean unlocked = false;
    private boolean active = false;

    private boolean exhaustionInit = false;
    private float lastExhaustion = 0.0f;

    private boolean preEatSnapshot = false;
    private int preFood = 0;
    private float preSaturation = 0.0f;

    @Override
    public boolean isUnlocked() {
        return unlocked;
    }

    @Override
    public void setUnlocked(boolean value) {
        unlocked = value;
    }

    @Override
    public boolean isActive() {
        return active;
    }

    @Override
    public void setActive(boolean value) {
        active = value;
    }

    @Override
    public boolean isExhaustionInit() {
        return exhaustionInit;
    }

    @Override
    public void setExhaustionInit(boolean value) {
        exhaustionInit = value;
    }

    @Override
    public float getLastExhaustion() {
        return lastExhaustion;
    }

    @Override
    public void setLastExhaustion(float value) {
        lastExhaustion = value;
    }

    @Override
    public boolean hasPreEatSnapshot() {
        return preEatSnapshot;
    }

    @Override
    public void setPreEatSnapshot(boolean value) {
        preEatSnapshot = value;
    }

    @Override
    public int getPreFood() {
        return preFood;
    }

    @Override
    public void setPreFood(int value) {
        preFood = value;
    }

    @Override
    public float getPreSaturation() {
        return preSaturation;
    }

    @Override
    public void setPreSaturation(float value) {
        preSaturation = value;
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("Unlocked", unlocked);
        tag.putBoolean("Active", active);
        tag.putBoolean("ExhaustionInit", exhaustionInit);
        tag.putFloat("LastExhaustion", lastExhaustion);

        // pre-eat snapshot is transient, but keeping it doesn't hurt
        tag.putBoolean("PreEatSnapshot", preEatSnapshot);
        tag.putInt("PreFood", preFood);
        tag.putFloat("PreSaturation", preSaturation);
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag nbt) {
        unlocked = nbt.getBoolean("Unlocked");
        active = nbt.getBoolean("Active");
        exhaustionInit = nbt.getBoolean("ExhaustionInit");
        lastExhaustion = nbt.getFloat("LastExhaustion");

        preEatSnapshot = nbt.getBoolean("PreEatSnapshot");
        preFood = nbt.getInt("PreFood");
        preSaturation = nbt.getFloat("PreSaturation");
    }
}
