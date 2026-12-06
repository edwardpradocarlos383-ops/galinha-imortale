package com.galinhaimortal;

/**
 * Marca extra no "render state" do jogador (a foto do jogador que o renderizador usa a cada quadro).
 * No 1.21.11 o modelo não enxerga mais o jogador, só esse render state, então a informação
 * "está carregando a galinha" precisa viajar dentro dele.
 */
public interface CarryRenderState {
    boolean galinhaimortal$isCarrying();

    void galinhaimortal$setCarrying(boolean carrying);
}
