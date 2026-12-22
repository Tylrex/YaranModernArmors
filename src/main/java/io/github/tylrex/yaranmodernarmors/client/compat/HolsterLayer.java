package io.github.tylrex.yaranmodernarmors.client.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.builder.GunItemBuilder;
import io.github.tylrex.yaranmodernarmors.network.HolsterView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class HolsterLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private HolsterView cached;
    private ItemStack visual = ItemStack.EMPTY;

    private HolsterLayer(PlayerRenderer renderer) { super(renderer); }

    public static void install(EntityRenderersEvent.AddLayers event) {
        for (var skin : event.getSkins()) {
            PlayerRenderer renderer = event.getSkin(skin);
            if (renderer != null) renderer.addLayer(new HolsterLayer(renderer));
        }
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player,
                       float walk, float stride, float partial, float age, float yaw, float pitch) {
        var view = HolsterView.forPlayer(player);
        if (view == null || player.isInvisible() || player.isSpectator() || view.anchor() != HolsterView.anchorFor(player)
                || TimelessAPI.getClientGunIndex(view.gun()).isEmpty()) return;
        if (!view.equals(cached)) {
            visual = GunItemBuilder.create().setId(view.gun()).build(player.registryAccess());
            cached = view;
        }
        if (visual.isEmpty()) return;
        pose.pushPose();
        try {
            // TaCZ's fixed pivot sits off the slide centerline. Seat it just inside
            // the outer wall, measured from the right leg or the torso in model pixels.
            if (view.anchor() == HolsterView.Anchor.RIGHT_THIGH) {
                getParentModel().rightLeg.translateAndRotate(pose);
                pose.translate(-2.4 / 16, -.1 / 16, .1 / 16);
            } else {
                getParentModel().body.translateAndRotate(pose);
                pose.translate(-4.12 / 16, 11.0 / 16, -.2 / 16);
                // The Officer pouch tilts back from the belt.
                pose.mulPose(Axis.XP.rotationDegrees(9));
            }
            pose.mulPose(Axis.YP.rotationDegrees(90));
            // TaCZ's FIXED view needs a quarter turn to put the muzzle down and grip behind.
            pose.mulPose(Axis.ZP.rotationDegrees(-90));
            pose.scale(.43f, .43f, .43f);
            Minecraft.getInstance().getItemRenderer().renderStatic(visual, ItemDisplayContext.FIXED, light,
                    OverlayTexture.NO_OVERLAY, pose, buffers, player.level(), player.getId());
        } finally {
            pose.popPose();
        }
    }
}
