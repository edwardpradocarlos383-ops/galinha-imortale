package com.galinhaimortal;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * /galinha invocar        -> cria a galinha e dá a bússola a todos
 * /galinha nome <nome>    -> muda o nome (sempre verde, fonte especial)
 */
public final class GalinhaCommand {
    /** 0 = qualquer jogador usa. Use 2 para só operadores. */
    private static final int PERMISSION_LEVEL = 0;

    private GalinhaCommand() {}

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(Commands.literal("galinha")
                        .requires(source -> source.hasPermission(PERMISSION_LEVEL))
                        .then(Commands.literal("invocar").executes(GalinhaCommand::invocar))
                        .then(Commands.literal("nome")
                                .then(Commands.argument("nome", StringArgumentType.greedyString())
                                        .executes(GalinhaCommand::nome)))));
    }

    private static int invocar(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        GalinhaManager.spawnFor(player);
        context.getSource().sendSuccess(
                () -> Component.literal("A galinha imortal apareceu! Todos os jogadores receberam uma bússola apontando para ela."),
                true);
        return 1;
    }

    private static int nome(CommandContext<CommandSourceStack> context) {
        String name = StringArgumentType.getString(context, "nome").replace("§", "").trim();
        if (name.isEmpty()) {
            context.getSource().sendFailure(Component.literal("O nome não pode ficar vazio."));
            return 0;
        }
        if (name.length() > 48) {
            name = name.substring(0, 48);
        }

        if (!GalinhaManager.rename(context.getSource().getServer(), name)) {
            context.getSource().sendFailure(Component.literal("Ainda não existe galinha. Use /galinha invocar primeiro."));
            return 0;
        }

        context.getSource().sendSuccess(() -> Component.literal("Nome da galinha atualizado."), true);
        return 1;
    }
}
