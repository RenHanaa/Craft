package com.fox.infinitygojo.client;

import com.fox.infinitygojo.InfinityGojo;
import com.fox.infinitygojo.network.ModNetworking;
import com.fox.infinitygojo.network.ToggleInfinityPacket;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = InfinityGojo.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ClientForgeEvents {
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        while (Keybinds.TOGGLE_INFINITY.consumeClick()) {
            ModNetworking.CHANNEL.sendToServer(new ToggleInfinityPacket());
        }
    }
}
