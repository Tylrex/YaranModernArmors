package io.github.tylrex.yaranmodernarmors.client.mixin;

import io.github.tylrex.yaranmodernarmors.armor.UniformItem;
import io.github.tylrex.yaranmodernarmors.client.render.UniformRenderer;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerModel.class)
abstract class PlayerModelMixin {
    // The pre-render event is too early: setupAnim copies the head pose and
    // scale onto the hat every frame, including the next player without armor.
    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("RETURN"))
    private void yaranmodernarmors$fitHat(LivingEntity entity, float walk, float stride, float age,
                                          float yaw, float pitch, CallbackInfo ci) {
        if (entity instanceof AbstractClientPlayer player && !player.isSpectator()
                && player.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof UniformItem) {
            UniformRenderer.fitFlatHat(((PlayerModel<?>) (Object) this).hat);
        }
    }
}
