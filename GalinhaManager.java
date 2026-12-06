package com.galinhaimortal;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.phys.Vec3;

/**
 * Guarda qual é "a" galinha, mantém ela imortal, perto dos jogadores,
 * e mantém as bússolas apontando para ela.
 */
public final class GalinhaManager {
    public static final String CHICKEN_TAG = "galinhaimortal_galinha";
    public static final String COMPASS_KEY = "galinhaimortal_bussola";
    public static final String DEFAULT_NAME = "Galinha";

    private static UUID chickenId;
    private static String chickenName = DEFAULT_NAME;
    private static UUID anchorPlayerId;
    private static int tickCounter;
    private static int lostTicks;

    private GalinhaManager() {}

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(GalinhaManager::onServerTick);
        ServerEntityEvents.ENTITY_LOAD.register(GalinhaManager::onEntityLoad);

        // Imortal: bloqueia qualquer dano (queda, fogo, vazio, /kill, jogador criativo...) e qualquer morte.
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> !isGalinha(entity));
        ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, amount) -> !isGalinha(entity));

        // Quem entrar depois que a galinha existe também ganha a bússola.
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            if (chickenId != null) {
                giveCompass(handler.getPlayer());
            }
        });

        ServerLifecycleEvents.SERVER_STOPPED.register(server -> reset());
    }

    private static void reset() {
        chickenId = null;
        chickenName = DEFAULT_NAME;
        anchorPlayerId = null;
        tickCounter = 0;
        lostTicks = 0;
    }

    // ------------------------------------------------------------------
    // Identificação
    // ------------------------------------------------------------------

    public static boolean isGalinha(Entity entity) {
        return entity instanceof Chicken && entity.getTags().contains(CHICKEN_TAG);
    }

    /** Procura a galinha nos mundos carregados. Retorna null se ela não estiver carregada. */
    public static Chicken find(MinecraftServer server) {
        if (chickenId == null || server == null) {
            return null;
        }
        for (ServerLevel level : server.getAllLevels()) {
            Entity entity = level.getEntity(chickenId);
            if (entity instanceof Chicken chicken && !chicken.isRemoved()) {
                return chicken;
            }
        }
        return null;
    }

    private static void onEntityLoad(Entity entity, ServerLevel level) {
        if (!isGalinha(entity)) {
            return;
        }
        if (chickenId == null) {
            // Servidor reiniciou: adota a galinha que já existia no mundo.
            chickenId = entity.getUUID();
            if (entity.getCustomName() != null) {
                chickenName = entity.getCustomName().getString();
            }
        } else if (!entity.getUUID().equals(chickenId)) {
            // Uma galinha antiga reapareceu depois de ter sido recriada: só pode existir uma.
            entity.discard();
        }
    }

    // ------------------------------------------------------------------
    // Comandos
    // ------------------------------------------------------------------

    /** Cria a galinha perto do jogador (apaga a anterior, se houver) e dá bússola a todos. */
    public static Chicken spawnFor(ServerPlayer player) {
        ServerLevel level = (ServerLevel) player.level();
        MinecraftServer server = level.getServer();

        Chicken old = find(server);
        if (old != null) {
            old.discard();
        }

        Chicken chicken = EntityType.CHICKEN.create(level, EntitySpawnReason.COMMAND);
        double yaw = Math.toRadians(player.getYRot());
        chicken.snapTo(
                player.getX() - Math.sin(yaw) * 1.5,
                player.getY(),
                player.getZ() + Math.cos(yaw) * 1.5,
                player.getYRot() + 180.0F,
                0.0F);
        if (!level.noCollision(chicken)) {
            chicken.snapTo(player.getX(), player.getY(), player.getZ(), player.getYRot() + 180.0F, 0.0F);
        }

        chicken.addTag(CHICKEN_TAG);
        maintain(chicken);
        applyName(chicken);

        chickenId = chicken.getUUID();   // antes de adicionar, para o ENTITY_LOAD não descartar
        anchorPlayerId = player.getUUID();
        lostTicks = 0;
        level.addFreshEntity(chicken);

        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            giveCompass(p);
        }
        updateCompasses(server, chicken);
        return chicken;
    }

    /** Muda o nome. Retorna false se ainda não existe galinha. */
    public static boolean rename(MinecraftServer server, String name) {
        if (chickenId == null) {
            return false;
        }
        chickenName = name;
        Chicken chicken = find(server);
        if (chicken != null) {
            applyName(chicken);
        }
        return true;
    }

    private static void applyName(Chicken chicken) {
        chicken.setCustomName(GalinhaStyle.text(chickenName));
        chicken.setCustomNameVisible(true);
    }

    private static void maintain(Chicken chicken) {
        chicken.setInvulnerable(true);
        chicken.setPersistenceRequired();
        chicken.clearFire();
        chicken.setAirSupply(chicken.getMaxAirSupply());
    }

    // ------------------------------------------------------------------
    // Tick (a cada 10 ticks = 0,5 s)
    // ------------------------------------------------------------------

    private static void onServerTick(MinecraftServer server) {
        if (chickenId == null || ++tickCounter % 10 != 0) {
            return;
        }

        List<ServerPlayer> players = server.getPlayerList().getPlayers();
        Chicken chicken = find(server);

        if (chicken == null) {
            lostTicks += 10;
            if (lostTicks >= CarryConfig.LOST_TICKS_BEFORE_RESPAWN && !players.isEmpty()) {
                respawnNear(players);
            }
            return;
        }

        maintain(chicken);
        if (chicken.getCustomName() == null) {
            applyName(chicken);
        }

        if (chicken.isPassenger()) {
            lostTicks = 0;   // está nos braços de alguém
        } else {
            if (chicken.isNoAi()) {
                chicken.setNoAi(false);   // sobra de quando foi carregada e o jogador saiu
            }
            keepNearPlayers(server, chicken, players);
        }

        updateCompasses(server, chicken);
    }

    private static void respawnNear(List<ServerPlayer> players) {
        ServerPlayer target = players.get(0);
        for (ServerPlayer p : players) {
            if (p.getUUID().equals(anchorPlayerId)) {
                target = p;
                break;
            }
        }
        spawnFor(target);
    }

    private static void keepNearPlayers(MinecraftServer server, Chicken chicken, List<ServerPlayer> players) {
        if (!(chicken.level() instanceof ServerLevel level)) {
            return;
        }

        Player nearest = level.getNearestPlayer(chicken, -1.0D);
        if (nearest == null) {
            // Nenhum jogador na dimensão da galinha: depois de uns segundos ela é recriada perto de alguém.
            lostTicks += 10;
            if (lostTicks >= CarryConfig.LOST_TICKS_BEFORE_RESPAWN && !players.isEmpty()) {
                respawnNear(players);
            }
            return;
        }
        lostTicks = 0;

        // Passeia só ao redor do jogador.
        chicken.restrictTo(nearest.blockPosition(), CarryConfig.WANDER_RADIUS);

        float distance = chicken.distanceTo(nearest);
        boolean fellOutOfWorld = chicken.getY() < level.getMinY() - 8;

        if (distance > CarryConfig.TELEPORT_DISTANCE || fellOutOfWorld) {
            teleportNear(level, chicken, nearest);
        } else if (distance > CarryConfig.FOLLOW_DISTANCE) {
            chicken.getNavigation().moveTo(nearest, 1.2D);
        }
    }

    private static void teleportNear(ServerLevel level, Chicken chicken, Player player) {
        double angle = chicken.getRandom().nextDouble() * Math.PI * 2.0;
        double radius = 3.0 + chicken.getRandom().nextDouble() * 2.0;
        chicken.getNavigation().stop();
        chicken.snapTo(
                player.getX() + Math.cos(angle) * radius,
                player.getY(),
                player.getZ() + Math.sin(angle) * radius,
                chicken.getYRot(),
                0.0F);
        if (!level.noCollision(chicken)) {
            chicken.snapTo(player.getX(), player.getY(), player.getZ(), chicken.getYRot(), 0.0F);
        }
        chicken.setDeltaMovement(Vec3.ZERO);
        chicken.resetFallDistance();
    }

    // ------------------------------------------------------------------
    // Bússolas
    // ------------------------------------------------------------------

    public static boolean isGalinhaCompass(ItemStack stack) {
        if (!stack.is(Items.COMPASS)) {
            return false;
        }
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data != null && data.copyTag().contains(COMPASS_KEY);
    }

    /** Dá a bússola da galinha ao jogador, se ele ainda não tiver uma. */
    public static void giveCompass(ServerPlayer player) {
        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            if (isGalinhaCompass(inventory.getItem(i))) {
                return;
            }
        }

        ItemStack compass = new ItemStack(Items.COMPASS);
        compass.set(DataComponents.ITEM_NAME, GalinhaStyle.text("Bússola da Galinha"));
        CustomData.update(DataComponents.CUSTOM_DATA, compass, tag -> tag.putBoolean(COMPASS_KEY, true));

        Chicken chicken = find(((ServerLevel) player.level()).getServer());
        if (chicken != null) {
            setTarget(compass, GlobalPos.of(chicken.level().dimension(), chicken.blockPosition()));
        }

        if (!inventory.add(compass)) {
            player.drop(compass, false);
        }
    }

    private static void updateCompasses(MinecraftServer server, Chicken chicken) {
        GlobalPos target = GlobalPos.of(chicken.level().dimension(), chicken.blockPosition());
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            Inventory inventory = player.getInventory();
            for (int i = 0; i < inventory.getContainerSize(); i++) {
                ItemStack stack = inventory.getItem(i);
                if (isGalinhaCompass(stack)) {
                    setTarget(stack, target);
                }
            }
        }
    }

    /** "tracked = false" faz a bússola apontar para a posição sem exigir um ímã (lodestone) no local. */
    private static void setTarget(ItemStack compass, GlobalPos target) {
        LodestoneTracker current = compass.get(DataComponents.LODESTONE_TRACKER);
        if (current != null && current.target().isPresent() && current.target().get().equals(target)) {
            return;   // não mudou: evita reenviar o item à toa
        }
        compass.set(DataComponents.LODESTONE_TRACKER, new LodestoneTracker(Optional.of(target), false));
    }
}
