package io.github.tylrex.yaranmodernarmors.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.tylrex.yaranmodernarmors.client.render.UniformRenderer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerRenderer.class)
abstract class PlayerRendererMixin {
    // RenderArmEvent runs before setupAnim. Wait for the actual first-person pose,
    // including changes made by animation packs, and skip cancelled arm passes.
    @Inject(method = "renderHand", at = @At("TAIL"))
    private void yaranmodernarmors$renderSleeve(PoseStack pose, MultiBufferSource buffers,
            int light, AbstractClientPlayer player, ModelPart arm, ModelPart sleeve, CallbackInfo ci) {
        var model = ((PlayerRenderer) (Object) this).getModel();
        UniformRenderer.renderSleeve(player, arm, arm == model.rightArm, pose, buffers, light);
    }
}
