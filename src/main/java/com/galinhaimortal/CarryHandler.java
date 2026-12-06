package com.galinhaimortal;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Lado do servidor: pegar a galinha, arremessar, planar. */
public final class CarryHandler {
    /** Jogadores planando agora -> ticks desde que começaram. */
    private static final Map<UUID, Integer> GLIDERS = new HashMap<>();

    private CarryHandler() {}

    public static void register() {
        // Pegar: botão direito na galinha com a mão vazia.
        UseEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (CarryUtil.isCarryingChicken(player)) {
                return InteractionResult.FAIL;
            }
            if (level.isClientSide() || hand != InteractionHand.MAIN_HAND) {
                return InteractionResult.PASS;
            }
            if (!(player instanceof ServerPlayer serverPlayer) || player.isSpectator()) {
                return InteractionResult.PASS;
            }
            if (!GalinhaManager.isGalinha(entity) || entity.isPassenger() || !player.getMainHandItem().isEmpty()) {
                return InteractionResult.PASS;
            }
            pickUp(serverPlayer, (Chicken) entity);
            return InteractionResult.SUCCESS;
        });

        // Com a galinha nos braços, clicar serve para arremessar, então cancelamos as ações normais do clique.
        AttackBlockCallback.EVENT.register((player, level, hand, pos, direction) ->
                CarryUtil.isCarryingChicken(player) ? InteractionResult.FAIL : InteractionResult.PASS);
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) ->
                CarryUtil.isCarryingChicken(player) ? InteractionResult.FAIL : InteractionResult.PASS);
        UseBlockCallback.EVENT.register((player, level, hand, hit) ->
                CarryUtil.isCarryingChicken(player) ? InteractionResult.FAIL : InteractionResult.PASS);
        UseItemCallback.EVENT.register((player, level, hand) ->
                CarryUtil.isCarryingChicken(player)
                        ? InteractionResultHolder.fail(player.getItemInHand(hand))
                        : InteractionResultHolder.pass(player.getItemInHand(hand)));

        ServerPlayNetworking.registerGlobalReceiver(CarryActionPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            switch (payload.action()) {
                case CarryActionPayload.GLIDE_START -> {
                    if (CarryUtil.isCarryingChicken(player)) {
                        GLIDERS.put(player.getUUID(), 0);
                    }
                }
                case CarryActionPayload.GLIDE_STOP -> GLIDERS.remove(player.getUUID());
                case CarryActionPayload.THROW -> throwChicken(player);
                default -> { }
            }
        });

        ServerTickEvents.END_SERVER_TICK.register(CarryHandler::tickGliders);

        // Se o jogador sair do servidor carregando a galinha, solta ela antes.
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> release(handler.getPlayer()));

        ServerLifecycleEvents.SERVER_STOPPED.register(server -> GLIDERS.clear());
    }

    private static void pickUp(ServerPlayer player, Chicken chicken) {
        chicken.getNavigation().stop();
        chicken.setNoAi(true);   // enquanto está nos braços ela não tenta andar sozinha
        if (!chicken.startRiding(player, true)) {
            chicken.setNoAi(false);
            return;
        }
        chicken.resetFallDistance();
    }

    /** Solta a galinha sem arremessar. */
    public static void release(ServerPlayer player) {
        if (player.getFirstPassenger() instanceof Chicken chicken) {
            chicken.stopRiding();
            chicken.setNoAi(false);
        }
        GLIDERS.remove(player.getUUID());
    }

    /** Arremessa a galinha para frente: cai a uns 5 a 6 blocos em terreno plano. */
    public static void throwChicken(ServerPlayer player) {
        if (!(player.getFirstPassenger() instanceof Chicken chicken)) {
            return;
        }
        chicken.stopRiding();
        chicken.setNoAi(false);   // precisa voltar ao normal ANTES de receber a velocidade

        Vec3 look = player.getLookAngle();
        Vec3 flat = new Vec3(look.x, 0.0, look.z);
        flat = flat.lengthSqr() < 1.0E-6 ? Vec3.ZERO : flat.normalize();

        chicken.setDeltaMovement(
                flat.x * CarryConfig.THROW_HORIZONTAL,
                CarryConfig.THROW_VERTICAL,
                flat.z * CarryConfig.THROW_HORIZONTAL);
        chicken.hurtMarked = true;   // força o envio da velocidade aos clientes
        chicken.resetFallDistance();

        GLIDERS.remove(player.getUUID());
    }

    /** Enquanto planando, zera a distância de queda para não levar dano ao pousar. */
    private static void tickGliders(MinecraftServer server) {
        Iterator<Map.Entry<UUID, Integer>> it = GLIDERS.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Integer> entry = it.next();
            ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
            int age = entry.getValue() + 1;
            entry.setValue(age);

            boolean landed = player != null && player.onGround() && age > 5;   // pequena folga p/ latência
            if (player == null
                    || !CarryUtil.isCarryingChicken(player)
                    || landed
                    || player.isInWater()
                    || player.isInLava()
                    || player.getAbilities().flying) {
                it.remove();
                continue;
            }
            player.resetFallDistance();
        }
    }
}
