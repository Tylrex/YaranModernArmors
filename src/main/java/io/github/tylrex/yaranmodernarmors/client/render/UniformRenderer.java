package io.github.tylrex.yaranmodernarmors.client.render;

import io.github.tylrex.yaranmodernarmors.YaranModernArmors;
import io.github.tylrex.yaranmodernarmors.armor.*;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public final class UniformRenderer implements GeoRenderProvider {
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
        return wearer instanceof AbstractClientPlayer player && player.getSkin().model() == PlayerSkin.Model.SLIM
                ? slim : classic;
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
