package com.fox.infinitygojo.event;

import com.fox.infinitygojo.InfinityGojo;
import com.fox.infinitygojo.capability.InfinityCapability;
import com.fox.infinitygojo.capability.InfinityProvider;
import com.fox.infinitygojo.logic.InfinityLogic;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = InfinityGojo.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class CommonEvents {

    @SubscribeEvent
    public static void onAttachCapabilities(AttachCapabilitiesEvent<net.minecraft.world.entity.Entity> event) {
        if (event.getObject() instanceof ServerPlayer) {
            InfinityProvider provider = new InfinityProvider();
            event.addCapability(InfinityProvider.ID, provider);
            event.addListener(provider::invalidate);
        }
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (!(event.getEntity() instanceof ServerPlayer newPlayer)) return;
        if (!(event.getOriginal() instanceof ServerPlayer oldPlayer)) return;

        oldPlayer.reviveCaps();
        oldPlayer.getCapability(InfinityCapability.INFINITY_CAP).ifPresent(oldData -> {
            newPlayer.getCapability(InfinityCapability.INFINITY_CAP).ifPresent(newData -> {
                newData.deserializeNBT(oldData.serializeNBT());
            });
        });
        oldPlayer.invalidateCaps();
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        InfinityLogic.tickLevel(event.level);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!(event.player instanceof ServerPlayer sp)) return;

        InfinityCapability.get(sp).ifPresent(data -> {
            if (!data.isUnlocked() || !data.isActive()) {
                data.setPreEatSnapshot(false);
                return;
            }

            FoodData food = sp.getFoodData();

            // Инициализация трекинга exhaustion, чтобы не было скачка на первом тике
            if (!data.isExhaustionInit()) {
                data.setExhaustionInit(true);
                data.setLastExhaustion(food.getExhaustionLevel());
                return;
            }

            float before = data.getLastExhaustion();
            float now = food.getExhaustionLevel();
            float delta = now - before;

            // Увеличиваем потерю голода на 1.5x, добавляя +50% к exhaustion, которая появилась за тик
            if (delta > 0.0f) {
                sp.causeFoodExhaustion(delta * 0.5f);
            }

            data.setLastExhaustion(food.getExhaustionLevel());
        });
    }

    @SubscribeEvent
    public static void onEatStart(LivingEntityUseItemEvent.Start event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;

        ItemStack stack = event.getItem();
        if (!stack.isEdible()) return;

        InfinityCapability.get(sp).ifPresent(data -> {
            if (!data.isUnlocked() || !data.isActive()) return;

            data.setPreEatSnapshot(true);
            data.setPreFood(sp.getFoodData().getFoodLevel());
            data.setPreSaturation(sp.getFoodData().getSaturationLevel());
        });
    }

    @SubscribeEvent
    public static void onEatFinish(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;

        ItemStack stack = event.getItem();
        if (!stack.isEdible()) return;

        InfinityCapability.get(sp).ifPresent(data -> {
            if (!data.isUnlocked() || !data.isActive()) {
                data.setPreEatSnapshot(false);
                return;
            }

            if (!data.hasPreEatSnapshot()) return;

            FoodData food = sp.getFoodData();
            int preFood = data.getPreFood();
            float preSat = data.getPreSaturation();

            int afterFood = food.getFoodLevel();
            float afterSat = food.getSaturationLevel();

            int gainedFood = Math.max(0, afterFood - preFood);
            float gainedSat = Math.max(0.0f, afterSat - preSat);

            // "еда регенит сытость в 2 раза меньше"
            int targetFood = preFood + Math.max(0, Math.round(gainedFood * 0.5f));
            float targetSat = preSat + gainedSat * 0.5f;

            targetFood = Math.min(20, Math.max(0, targetFood));
            targetSat = Math.max(0.0f, targetSat);

            food.setFoodLevel(targetFood);
            food.setSaturation(Math.min(targetFood, targetSat));

            data.setPreEatSnapshot(false);
        });
    }
}
