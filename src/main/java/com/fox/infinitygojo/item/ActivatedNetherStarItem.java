package com.fox.infinitygojo.item;

import com.fox.infinitygojo.capability.InfinityCapability;
import com.fox.infinitygojo.capability.IInfinityData;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ActivatedNetherStarItem extends Item {
    public ActivatedNetherStarItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, net.minecraft.world.entity.player.Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            InfinityCapability.get(sp).ifPresent(data -> {
                if (!data.isUnlocked()) {
                    data.setUnlocked(true);
                    data.setActive(false);

                    if (!sp.getAbilities().instabuild) {
                        stack.shrink(1);
                    }

                    if (level instanceof ServerLevel sl) {
                        sl.sendParticles(ParticleTypes.END_ROD, sp.getX(), sp.getY() + 1.0, sp.getZ(),
                                48, 0.35, 0.6, 0.35, 0.02);
                        sl.sendParticles(ParticleTypes.REVERSE_PORTAL, sp.getX(), sp.getY() + 1.0, sp.getZ(),
                                24, 0.35, 0.6, 0.35, 0.03);
                    }

                    sp.sendSystemMessage(Component.literal("Infinity разблокирована. Shift + H чтобы включать и выключать."));
                } else {
                    sp.sendSystemMessage(Component.literal("Infinity уже разблокирована."));
                }
            });
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
