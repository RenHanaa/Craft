package com.fox.infinitygojo.logic;

import com.fox.infinitygojo.capability.InfinityCapability;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class InfinityLogic {
    public static final double OUTER_RADIUS = 1.5;
    public static final double INNER_RADIUS = 1.0;
    public static final double PUSH_RADIUS = 0.75;

    private static final double OUTER_SQR = OUTER_RADIUS * OUTER_RADIUS;
    private static final double INNER_SQR = INNER_RADIUS * INNER_RADIUS;
    private static final double PUSH_SQR = PUSH_RADIUS * PUSH_RADIUS;

    public static void tickLevel(Level level) {
        if (level.isClientSide) return;

        for (ServerPlayer player : level.players().stream().filter(p -> p instanceof ServerPlayer).map(p -> (ServerPlayer) p).toList()) {
            InfinityCapability.get(player).ifPresent(data -> {
                if (!data.isUnlocked() || !data.isActive()) return;
                applyInfinity((ServerLevel) level, player);
            });
        }
    }

    private static void applyInfinity(ServerLevel level, ServerPlayer player) {
        Vec3 center = player.position().add(0, player.getBbHeight() * 0.5, 0);
        AABB box = player.getBoundingBox().inflate(OUTER_RADIUS);

        List<Entity> entities = level.getEntities(player, box, e -> e.isAlive() && e != player);

        for (Entity e : entities) {
            double distSqr = e.position().distanceToSqr(player.position());
            if (distSqr > OUTER_SQR) continue;

            if (distSqr <= INNER_SQR) {
                freeze(e);

                // "если что-то подойдет ближе, то начнет отталкивать"
                if (distSqr <= PUSH_SQR) {
                    pushOut(player, e);
                }
            } else {
                slowStrong(e);
            }
        }

        // косметика: кольцо частиц
        if ((player.tickCount % 2) == 0) {
            spawnRing(level, player);
        }
    }

    private static void freeze(Entity e) {
        e.setDeltaMovement(Vec3.ZERO);
        e.hurtMarked = true;

        if (e instanceof LivingEntity living) {
            // 255 слоунесс практически стопит живых
            living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 2, 255, true, false, false));
            living.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 2, 3, true, false, false));
        } else if (e instanceof Projectile) {
            // projectile physics tries to move every tick, поэтому просто сбиваем скорость постоянно
            // этого достаточно, чтобы визуально "застыло"
        }
    }

    private static void slowStrong(Entity e) {
        if (e instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 6, 4, true, false, false));
            living.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 6, 1, true, false, false));
        } else {
            // для предметов, стрел и т.д.
            Vec3 v = e.getDeltaMovement();
            e.setDeltaMovement(v.x * 0.2, v.y * 0.2, v.z * 0.2);
            e.hurtMarked = true;
        }
    }

    private static void pushOut(ServerPlayer player, Entity e) {
        Vec3 dir = e.position().subtract(player.position());
        double len = dir.length();

        if (len < 1.0E-4) {
            // редкий случай, когда сущность почти в центре
            dir = new Vec3(0.0, 0.0, 1.0);
            len = 1.0;
        }

        Vec3 n = dir.scale(1.0 / len);

        double strength = 0.85;
        double up = 0.08;

        e.push(n.x * strength, up, n.z * strength);
        e.hurtMarked = true;
    }

    private static void spawnRing(ServerLevel level, ServerPlayer player) {
        double y = player.getY() + 0.9;
        double cx = player.getX();
        double cz = player.getZ();

        int points = 14;
        for (int i = 0; i < points; i++) {
            float a = (float) (i * (Math.PI * 2.0 / points));
            double x = cx + Mth.cos(a) * OUTER_RADIUS;
            double z = cz + Mth.sin(a) * OUTER_RADIUS;

            level.sendParticles(ParticleTypes.END_ROD, x, y, z, 1, 0, 0, 0, 0);
            if ((player.tickCount % 4) == 0) {
                level.sendParticles(ParticleTypes.REVERSE_PORTAL, x, y, z, 1, 0, 0, 0, 0.01);
            }
        }
    }

    private InfinityLogic() {}
}
