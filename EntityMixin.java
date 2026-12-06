package com.galinhaimortal.mixin;

import com.galinhaimortal.CarryUtil;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * Normalmente um passageiro de jogador fica em cima da cabeça.
 * Aqui, quando o passageiro é uma galinha, ela fica à frente do peito (nos braços).
 * Roda no cliente e no servidor, então a posição é a mesma nos dois lados e fica suave.
 */
@Mixin(Entity.class)
public abstract class EntityMixin {

    @Inject(method = "getPassengerRidingPosition", at = @At("HEAD"), cancellable = true)
    private void galinhaimortal$carryPosition(Entity passenger, CallbackInfoReturnable<Vec3> cir) {
        Entity self = (Entity) (Object) this;
        if (self instanceof Player player && passenger instanceof Chicken) {
            CarryUtil.alignWithPlayer(player, passenger);
            cir.setReturnValue(CarryUtil.carryPosition(player));
        }
    }
}
