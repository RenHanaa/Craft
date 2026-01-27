package com.fox.infinitygojo.capability;

import com.fox.infinitygojo.InfinityGojo;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.common.util.LazyOptional;

import java.util.Optional;

public class InfinityCapability {
    public static final Capability<IInfinityData> INFINITY_CAP = CapabilityManager.get(new CapabilityToken<>(){});

    public static Optional<IInfinityData> get(ServerPlayer player) {
        LazyOptional<IInfinityData> opt = player.getCapability(INFINITY_CAP);
        return opt.resolve();
    }

    public static void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
        event.register(IInfinityData.class);
    }

    private InfinityCapability() {}
}
