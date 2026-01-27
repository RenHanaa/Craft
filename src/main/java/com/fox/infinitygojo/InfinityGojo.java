package com.fox.infinitygojo;

import com.fox.infinitygojo.network.ModNetworking;
import com.fox.infinitygojo.registry.ModItems;
import com.fox.infinitygojo.capability.InfinityCapability;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(InfinityGojo.MODID)
public class InfinityGojo {
    public static final String MODID = "infinitygojo";

    public InfinityGojo() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModItems.ITEMS.register(modBus);

        modBus.addListener(ModNetworking::onCommonSetup);
        modBus.addListener(InfinityCapability::onRegisterCapabilities);
    }
}
