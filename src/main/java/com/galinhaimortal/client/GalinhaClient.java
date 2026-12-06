package com.galinhaimortal.client;

import com.galinhaimortal.CarryActionPayload;
import com.galinhaimortal.CarryConfig;
import com.galinhaimortal.CarryUtil;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

/**
 * Lado do cliente: o servidor não "enxerga" teclas, então aqui detectamos
 * o duplo ESPAÇO e os cliques, e avisamos o servidor.
 */
public class GalinhaClient implements ClientModInitializer {
    private static boolean prevJump;
    private static boolean prevAttack;
    private static boolean prevUse;
    private static boolean gliding;
    private static int ticksSinceJump = 100;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(GalinhaClient::tick);
    }

    private static void tick(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) {
            gliding = false;
            prevJump = prevAttack = prevUse = false;
            ticksSinceJump = 100;
            return;
        }

        Options options = mc.options;
        boolean jump = options.keyJump.isDown();
        boolean attack = options.keyAttack.isDown();
        boolean use = options.keyUse.isDown();

        // "Pressionou agora" = estava solto no tick anterior.
        boolean jumpPressed = jump && !prevJump;
        boolean clickPressed = (attack && !prevAttack) || (use && !prevUse);
        prevJump = jump;
        prevAttack = attack;
        prevUse = use;

        if (ticksSinceJump < 100) {
            ticksSinceJump++;
        }

        if (!CarryUtil.isCarryingChicken(player)) {
            gliding = false;
            return;
        }
        if (mc.screen != null || player.isSpectator()) {
            return;
        }

        // Clique esquerdo ou direito: arremessa.
        if (clickPressed) {
            gliding = false;
            ClientPlayNetworking.send(new CarryActionPayload(CarryActionPayload.THROW));
            return;
        }

        // ESPAÇO duas vezes (no ar) começa a planar.
        if (jumpPressed) {
            if (!gliding && canGlideHere(player) && ticksSinceJump <= CarryConfig.DOUBLE_TAP_TICKS) {
                gliding = true;
                ClientPlayNetworking.send(new CarryActionPayload(CarryActionPayload.GLIDE_START));
            }
            ticksSinceJump = 0;
        }

        if (gliding) {
            if (!canGlideHere(player)) {
                gliding = false;
                ClientPlayNetworking.send(new CarryActionPayload(CarryActionPayload.GLIDE_STOP));
            } else {
                applyGlide(player);
            }
        }
    }

    private static boolean canGlideHere(LocalPlayer player) {
        return !player.onGround()
                && !player.isInWater()
                && !player.isInLava()
                && !player.onClimbable()
                && !player.isFallFlying()
                && !player.getAbilities().flying;
    }

    /** Queda lenta + leve impulso para onde o jogador olha. */
    private static void applyGlide(LocalPlayer player) {
        Vec3 velocity = player.getDeltaMovement();
        double vy = Math.max(velocity.y, -CarryConfig.GLIDE_MAX_FALL_SPEED);
        double vx = velocity.x;
        double vz = velocity.z;

        if (Math.hypot(vx, vz) < CarryConfig.GLIDE_MAX_HORIZONTAL_SPEED) {
            double yaw = Math.toRadians(player.getYRot());
            vx += -Math.sin(yaw) * CarryConfig.GLIDE_FORWARD_ACCEL;
            vz += Math.cos(yaw) * CarryConfig.GLIDE_FORWARD_ACCEL;
        }

        player.setDeltaMovement(vx, vy, vz);
        player.resetFallDistance();
    }
}
