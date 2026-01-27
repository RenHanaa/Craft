package com.fox.infinitygojo.network;

import com.fox.infinitygojo.capability.InfinityCapability;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class ToggleInfinityPacket {
    public ToggleInfinityPacket() {}

    public static void encode(ToggleInfinityPacket msg, FriendlyByteBuf buf) {
        // no payload
    }

    public static ToggleInfinityPacket decode(FriendlyByteBuf buf) {
        return new ToggleInfinityPacket();
    }

    public static void handle(ToggleInfinityPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ServerPlayer player = ctx.getSender();
        if (player == null) {
            ctx.setPacketHandled(true);
            return;
        }

        ctx.enqueueWork(() -> {
            InfinityCapability.get(player).ifPresent(data -> {
                if (!data.isUnlocked()) {
                    player.sendSystemMessage(Component.literal("Сначала используй Активированную звезду незера."));
                    return;
                }

                data.setActive(!data.isActive());
                String state = data.isActive() ? "включена" : "выключена";
                player.sendSystemMessage(Component.literal("Infinity " + state + "."));
            });
        });
        ctx.setPacketHandled(true);
    }
}
