package com.galinhaimortal.mixin.client;

import com.galinhaimortal.CarryConfig;
import com.galinhaimortal.CarryRenderState;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;

/**
 * Pose dos braços: esticados para frente, palmas para cima, segurando a galinha.
 * Fica em HumanoidModel (e não em PlayerModel) para a armadura do jogador acompanhar os braços.
 */
@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin<T extends HumanoidRenderState> {
    @Shadow @Final public ModelPart rightArm;
    @Shadow @Final public ModelPart leftArm;

    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("TAIL"))
    private void galinhaimortal$carryPose(T state, CallbackInfo ci) {
        if (!(((Object) state) instanceof CarryRenderState carry) || !carry.galinhaimortal$isCarrying()) {
            return;
        }

        this.rightArm.xRot = CarryConfig.ARM_PITCH;
        this.leftArm.xRot = CarryConfig.ARM_PITCH;
        this.rightArm.yRot = -CarryConfig.ARM_INWARD;
        this.leftArm.yRot = CarryConfig.ARM_INWARD;
        this.rightArm.zRot = -CarryConfig.ARM_ROLL;
        this.leftArm.zRot = CarryConfig.ARM_ROLL;
    }
}
