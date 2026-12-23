package io.github.tylrex.yaranmodernarmors.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.tylrex.yaranmodernarmors.YaranModernArmors;
import io.github.tylrex.yaranmodernarmors.armor.*;
import io.github.tylrex.yaranmodernarmors.client.compat.SkinLayerFit;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

@EventBusSubscriber(modid = YaranModernArmors.ID, value = Dist.CLIENT)
public final class UniformRenderer implements GeoRenderProvider {
    // The 1.7.0 injector can set a mesh but cannot read the player's existing one.
    private static final boolean CAN_FIT_SKIN_LAYERS = ModList.get().getModContainerById("skinlayers3d")
            .map(mod -> mod.getModInfo().getVersion())
            .filter(v -> v.getMajorVersion() == 1 && (v.getMinorVersion() > 7
                    || v.getMinorVersion() == 7 && v.getIncrementalVersion() >= 1))
            .isPresent();
    private final GeoArmorRenderer<UniformItem> classic;
    private final GeoArmorRenderer<UniformItem> slim;

    public UniformRenderer(ArmorCatalog set) {
        classic = new GeoArmorRenderer<>(new Model(set.model, ""));
        slim = set.defense.get(ArmorItem.Type.LEGGINGS) > 0
                ? new GeoArmorRenderer<>(new Model(set.model, "_slim")) : classic;
    }

    @Override
    public <T extends LivingEntity> HumanoidModel<?> getGeoArmorRenderer(T wearer, ItemStack stack,
            EquipmentSlot slot, HumanoidModel<T> original) {
        return rendererFor(wearer);
    }

    private GeoArmorRenderer<UniformItem> rendererFor(LivingEntity wearer) {
        return wearer instanceof AbstractClientPlayer player && player.getSkin().model() == PlayerSkin.Model.SLIM
                ? slim : classic;
    }

    // GeckoLib reads visibility from the whole model. Give it just the arm being
    // drawn without changing the player's other arm or third-person pose.
    private static final class Arms {
        static final HumanoidModel<?> RIGHT = pose(true);
        static final HumanoidModel<?> LEFT = pose(false);

        private static HumanoidModel<?> pose(boolean right) {
            var root = HumanoidModel.createMesh(CubeDeformation.NONE, 0).getRoot().bake(64, 64);
            var model = new HumanoidModel<>(root);
            model.young = false;
            model.setAllVisible(false);
            var arm = right ? model.rightArm : model.leftArm;
            arm.visible = true;
            return model;
        }
    }

    public static void fitFlatHat(ModelPart hat) {
        if (!hat.visible || CAN_FIT_SKIN_LAYERS && SkinLayerFit.hasMesh(hat)) return;

        // A vanilla hat spans 9 pixels across and 8.5 above the neck pivot.
        // Leave a thin gap over the 8-pixel head without shrinking the head itself.
        hat.xScale *= 8.16f / 9;
        hat.zScale *= 8.16f / 9;
        hat.yScale *= 8.08f / 8.5f;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void fitSkinLayers(RenderPlayerEvent.Pre event) {
        if (CAN_FIT_SKIN_LAYERS && event.getEntity() instanceof AbstractClientPlayer player && !player.isSpectator()) {
            SkinLayerFit.apply(player, event.getRenderer().getModel());
        }
    }

    public static void renderSleeve(AbstractClientPlayer player, ModelPart arm, boolean right,
            PoseStack pose, MultiBufferSource buffers, int light) {
        var stack = player.getItemBySlot(EquipmentSlot.CHEST);
        if (!arm.visible || player.isInvisible() || player.isSpectator()
                || !(stack.getItem() instanceof UniformItem item)
                || item.uniform == ArmorCatalog.OFFICER
                || !(GeoRenderProvider.of(stack) instanceof UniformRenderer provider)) {
            return;
        }

        var renderer = provider.rendererFor(player);
        var model = right ? Arms.RIGHT : Arms.LEFT;
        var target = right ? model.rightArm : model.leftArm;
        target.copyFrom(arm);
        float partial = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true);
        renderer.prepForRender(player, stack, EquipmentSlot.CHEST, model, buffers, partial, 0, 0, 0, 0);
        renderer.defaultRender(pose, item, buffers, null, null, 0, partial, light);
    }

    private static final class Model extends GeoModel<UniformItem> {
        private final ResourceLocation geometry;
        private final ResourceLocation texture;
        private static final ResourceLocation STATIC = ResourceLocation.fromNamespaceAndPath(
                YaranModernArmors.ID, "animations/static.animation.json");

        Model(String name, String suffix) {
            geometry = ResourceLocation.fromNamespaceAndPath(YaranModernArmors.ID, "geo/armor/" + name + suffix + ".geo.json");
            texture = ResourceLocation.fromNamespaceAndPath(YaranModernArmors.ID, "textures/armor/" + name + ".png");
        }

        public ResourceLocation getModelResource(UniformItem item) { return geometry; }
        public ResourceLocation getTextureResource(UniformItem item) { return texture; }
        public ResourceLocation getAnimationResource(UniformItem item) { return STATIC; }
    }
}
