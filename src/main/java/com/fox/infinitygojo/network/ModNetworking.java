package com.fox.infinitygojo.network;

import com.fox.infinitygojo.InfinityGojo;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class ModNetworking {
    private static final String PROTOCOL = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            ResourceLocation.fromNamespaceAndPath(InfinityGojo.MODID, "main"),
            () -> PROTOCOL,
            PROTOCOL::equals,
            PROTOCOL::equals
    );

    private static int id = 0;

    public static void registerPackets() {
        CHANNEL.messageBuilder(ToggleInfinityPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(ToggleInfinityPacket::encode)
                .decoder(ToggleInfinityPacket::decode)
                .consumerMainThread(ToggleInfinityPacket::handle)
                .add();
    }

    public static void onCommonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(ModNetworking::registerPackets);
    }

    private ModNetworking() {}
}
