package io.github.tylrex.yaranmodernarmors.client.compat;

import dev.tr7zw.skinlayers.accessor.ModelPartInjector;
import dev.tr7zw.skinlayers.api.OffsetProvider;
import io.github.tylrex.yaranmodernarmors.armor.ArmorCatalog;
import io.github.tylrex.yaranmodernarmors.armor.UniformItem;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.world.entity.EquipmentSlot;

/** Keep the outer skin visible in gaps without moving the armor or its holsters. */
public final class SkinLayerFit {
    // The head mesh starts 0.6 px below the vanilla pivot. The narrowest beret
    // has 0.14 px clearance per side, so keep the skin within 0.08 px.
    private static final OffsetProvider HEAD = (pose, mesh) -> {
        pose.scale(1.02f, 1.01f, 1.02f);
        mesh.setPosition(0, -0.6f, 0);
    };
    private static final OffsetProvider JACKET = (pose, mesh) -> {
        pose.scale(1.025f, 1.01f, 1.05f);
        mesh.setPosition(0, -0.06f, 0);
    };
    private static final OffsetProvider PANTS = limb(0);
    private static final OffsetProvider LEFT = limb(1);
    private static final OffsetProvider RIGHT = limb(-1);
    private static final OffsetProvider SLIM_LEFT = limb(0.5f);
    private static final OffsetProvider SLIM_RIGHT = limb(-0.5f);

    private SkinLayerFit() {}

    public static boolean hasMesh(ModelPart part) {
        return (Object) part instanceof ModelPartInjector injector && injector.getInjectedMesh() != null;
    }

    private static OffsetProvider limb(float center) {
        return (pose, mesh) -> {
            pose.translate(center / 16, 0, 0);
            pose.scale(1.05f, 1.01f, 1.05f);
            mesh.setPosition(0, -0.05f, 0);
        };
    }

    public static void apply(AbstractClientPlayer player, PlayerModel<?> model) {
        if (player.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof UniformItem) {
            fit(model.hat, HEAD);
        }
        if (player.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof UniformItem chest) {
            fit(model.jacket, JACKET);
            if (chest.uniform != ArmorCatalog.OFFICER) {
                boolean slim = player.getSkin().model() == PlayerSkin.Model.SLIM;
                fit(model.leftSleeve, slim ? SLIM_LEFT : LEFT);
                fit(model.rightSleeve, slim ? SLIM_RIGHT : RIGHT);
            }
        }
        if (player.getItemBySlot(EquipmentSlot.LEGS).getItem() instanceof UniformItem
                || player.getItemBySlot(EquipmentSlot.FEET).getItem() instanceof UniformItem) {
            fit(model.leftPants, PANTS);
            fit(model.rightPants, PANTS);
        }
    }

    // Skin Layers resets these attachments in setModelProperties before every
    // player and first-person hand. Never change the shared mod configuration.
    private static void fit(ModelPart part, OffsetProvider offset) {
        if (part.visible && (Object) part instanceof ModelPartInjector injector) {
            var mesh = injector.getInjectedMesh();
            if (mesh != null) injector.setInjectedMesh(mesh, offset);
        }
    }
}
