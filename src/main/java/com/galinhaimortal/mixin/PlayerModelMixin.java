package com.galinhaimortal.mixin;

import com.galinhaimortal.CarryConfig;
import com.galinhaimortal.CarryUtil;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** Pose dos braços: esticados para frente, palmas para cima, segurando a galinha. */
@Mixin(PlayerModel.class)
public abstract class PlayerModelMixin<T extends LivingEntity> extends HumanoidModel<T> {
    @Shadow @Final public ModelPart leftSleeve;
    @Shadow @Final public ModelPart rightSleeve;

    protected PlayerModelMixin(ModelPart root) {
        super(root);
    }

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void galinhaimortal$carryPose(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                                          float netHeadYaw, float headPitch, CallbackInfo ci) {
        if (!(entity instanceof Player player) || !CarryUtil.isCarryingChicken(player)) {
            return;
        }
        if (entity.isFallFlying() || entity.isSleeping()) {
            return;
        }

        this.rightArm.xRot = CarryConfig.ARM_PITCH;
        this.leftArm.xRot = CarryConfig.ARM_PITCH;
        this.rightArm.yRot = -CarryConfig.ARM_INWARD;
        this.leftArm.yRot = CarryConfig.ARM_INWARD;
        this.rightArm.zRot = -CarryConfig.ARM_ROLL;
        this.leftArm.zRot = CarryConfig.ARM_ROLL;

        // A manga (camada externa) precisa acompanhar o braço.
        this.rightSleeve.copyFrom(this.rightArm);
        this.leftSleeve.copyFrom(this.leftArm);
    }
}
