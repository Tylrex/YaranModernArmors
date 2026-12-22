package io.github.tylrex.yaranmodernarmors.armor;

import java.util.function.Consumer;
import io.github.tylrex.yaranmodernarmors.client.render.UniformRenderer;
import net.minecraft.core.Holder;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantment;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

public final class UniformItem extends ArmorItem implements GeoItem {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    public final ArmorCatalog uniform;

    public UniformItem(Holder<ArmorMaterial> material, Type type, ArmorCatalog uniform) {
        super(material, type, new Properties().durability(type.getDurability(uniform.durability)));
        this.uniform = uniform;
    }

    @Override
    public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        return uniform == ArmorCatalog.OFFICER && super.supportsEnchantment(stack, enchantment);
    }

    @Override
    public boolean isBookEnchantable(ItemStack stack, ItemStack book) {
        return uniform == ArmorCatalog.OFFICER && super.isBookEnchantable(stack, book);
    }

    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        consumer.accept(new UniformRenderer(uniform));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        // Static equipment follows the wearer's posed humanoid bones.
    }
}
