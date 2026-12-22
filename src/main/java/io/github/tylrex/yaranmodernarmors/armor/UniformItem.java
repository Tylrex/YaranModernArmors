package io.github.tylrex.yaranmodernarmors.armor;

import java.util.function.Consumer;
import java.util.List;
import java.math.BigDecimal;
import io.github.tylrex.yaranmodernarmors.network.BalanceView;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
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

    private static String number(double value) {
        return BigDecimal.valueOf(value).setScale(2, java.math.RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flags) {
        super.appendHoverText(stack, context, lines, flags);
        var rules = BalanceView.tooltipRules();
        double penalty = Loadout.penalty(uniform, rules);
        if (penalty < 0) lines.add(Component.translatable("tooltip.yaranmodernarmors.penalty", number(-100 * penalty)).withStyle(ChatFormatting.RED));
        var bonus = switch (uniform) {
            case MODERN_1, MODERN_2 -> Component.translatable("tooltip.yaranmodernarmors.speed",
                    number(100 * (uniform == ArmorCatalog.MODERN_1 ? rules.modern1() : rules.modern2())));
            case HEAVY, SPECIAL -> Component.translatable("tooltip.yaranmodernarmors.recovery",
                    number(rules.health()), number(rules.delay() / 20.0), number(rules.interval() / 20.0));
            case GHILLIE -> Component.translatable("tooltip.yaranmodernarmors.stealth", number(100 * (1 - rules.detection())));
            case FLAME -> Component.translatable("tooltip.yaranmodernarmors.heat", number(100 * (1 - rules.heat())));
            case OFFICER -> Component.translatable("tooltip.yaranmodernarmors.officer");
            default -> null;
        };
        if (bonus != null) lines.add(bonus.withStyle(ChatFormatting.AQUA));
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return uniform == ArmorCatalog.OFFICER && super.isEnchantable(stack);
    }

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
