package com.galinhaimortal;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;

/** Estilo do nome da galinha: sempre verde e com fonte diferente da padrão. */
public final class GalinhaStyle {
    private GalinhaStyle() {}

    /**
     * Fonte usada no nome. "minecraft:uniform" é a fonte Unifont que já vem no jogo,
     * então funciona sem precisar de resource pack.
     * Outras opções nativas: "minecraft:alt" (mesa de encantamento) e "minecraft:illageralt" (runas).
     */
    public static final FontDescription FONT = new FontDescription.Resource(Identifier.withDefaultNamespace("uniform"));

    public static final Style STYLE = Style.EMPTY
            .withColor(ChatFormatting.GREEN)
            .withFont(FONT);

    public static MutableComponent text(String text) {
        return Component.literal(text).withStyle(STYLE);
    }
}
