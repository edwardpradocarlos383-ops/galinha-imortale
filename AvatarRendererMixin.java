package com.galinhaimortal.mixin.client;

import com.galinhaimortal.CarryRenderState;
import com.galinhaimortal.CarryUtil;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.player.Player;

/** Copia "está carregando a galinha" do jogador para o render state, uma vez por quadro. */
@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMixin {

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",
            at = @At("TAIL"))
    private void galinhaimortal$extract(Avatar avatar, AvatarRenderState state, float partialTick, CallbackInfo ci) {
        boolean carrying = avatar instanceof Player player && CarryUtil.isCarryingChicken(player);
        ((CarryRenderState) (Object) state).galinhaimortal$setCarrying(carrying);
    }
}
