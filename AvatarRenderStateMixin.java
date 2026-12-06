package com.galinhaimortal.mixin.client;

import com.galinhaimortal.CarryRenderState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import net.minecraft.client.renderer.entity.state.AvatarRenderState;

/** Dá ao render state do jogador um campo "está carregando a galinha". */
@Mixin(AvatarRenderState.class)
public abstract class AvatarRenderStateMixin implements CarryRenderState {
    @Unique
    private boolean galinhaimortal$carrying;

    @Override
    public boolean galinhaimortal$isCarrying() {
        return this.galinhaimortal$carrying;
    }

    @Override
    public void galinhaimortal$setCarrying(boolean carrying) {
        this.galinhaimortal$carrying = carrying;
    }
}
