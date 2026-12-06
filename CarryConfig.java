package com.galinhaimortal;

/**
 * Todos os números "ajustáveis" do mod ficam aqui.
 * Mexa nestes valores se algo parecer fora do lugar quando você testar no jogo.
 */
public final class CarryConfig {
    private CarryConfig() {}

    // ---------- Galinha nos braços ----------
    /** Distância (em blocos) da galinha à frente do jogador. */
    public static final double CARRY_FORWARD = 0.60;
    /** Altura dos pés da galinha em relação aos pés do jogador. */
    public static final double CARRY_HEIGHT = 0.80;

    // ---------- Pose dos braços (só visual, cliente) ----------
    /** Inclinação dos braços para frente (-1.57 = totalmente na horizontal). */
    public static final float ARM_PITCH = -1.15f;
    /** Quanto os braços "fecham" um em direção ao outro. */
    public static final float ARM_INWARD = 0.12f;
    /** Giro dos braços para as palmas ficarem viradas para cima. Se ficar para baixo, inverta o sinal. */
    public static final float ARM_ROLL = (float) (Math.PI / 2.0);

    // ---------- Arremesso ----------
    /** Velocidade horizontal inicial (blocos/tick). 0.50 + 0.35 vertical ≈ 5 a 6 blocos em terreno plano. */
    public static final double THROW_HORIZONTAL = 0.50;
    /** Velocidade vertical inicial (blocos/tick). */
    public static final double THROW_VERTICAL = 0.35;

    // ---------- Planar ----------
    /** Janela (em ticks, 20 = 1 s) para apertar ESPAÇO duas vezes. */
    public static final int DOUBLE_TAP_TICKS = 8;
    /** Velocidade máxima de queda enquanto planando (blocos/tick). */
    public static final double GLIDE_MAX_FALL_SPEED = 0.10;
    /** Impulso para frente enquanto planando. */
    public static final double GLIDE_FORWARD_ACCEL = 0.02;
    /** Velocidade horizontal máxima ao planar. */
    public static final double GLIDE_MAX_HORIZONTAL_SPEED = 0.35;

    // ---------- Comportamento da galinha ----------
    /** Raio em que ela passeia ao redor do jogador mais próximo. */
    public static final int WANDER_RADIUS = 10;
    /** Se ficar mais longe que isso, ela anda até o jogador. */
    public static final float FOLLOW_DISTANCE = 14.0f;
    /** Se ficar mais longe que isso, ela é teleportada para perto do jogador. */
    public static final float TELEPORT_DISTANCE = 40.0f;
    /** Ticks sem achar a galinha antes de ela ser recriada (100 = 5 s). */
    public static final int LOST_TICKS_BEFORE_RESPAWN = 100;
}
