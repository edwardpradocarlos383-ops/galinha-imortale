package com.galinhaimortal;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Funções usadas nos dois lados (cliente e servidor). */
public final class CarryUtil {
    private CarryUtil() {}

    /** O jogador está com uma galinha nos braços? (a galinha vira "passageira" do jogador) */
    public static boolean isCarryingChicken(Player player) {
        return player.getFirstPassenger() instanceof Chicken;
    }

    /** Posição (pés da galinha) quando ela está nos braços: à frente do peito do jogador. */
    public static Vec3 carryPosition(Player player) {
        double yaw = Math.toRadians(player.getYRot());
        return new Vec3(
                player.getX() - Math.sin(yaw) * CarryConfig.CARRY_FORWARD,
                player.getY() + CarryConfig.CARRY_HEIGHT,
                player.getZ() + Math.cos(yaw) * CarryConfig.CARRY_FORWARD);
    }

    /** Faz a galinha olhar para a mesma direção do jogador. */
    public static void alignWithPlayer(Player player, Entity chicken) {
        float yaw = player.getYRot();
        chicken.setYRot(yaw);
        chicken.setXRot(0.0F);
        chicken.setYHeadRot(yaw);
        if (chicken instanceof LivingEntity living) {
            living.yBodyRot = yaw;
        }
    }
}
