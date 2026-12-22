package io.github.tylrex.yaranmodernarmors.registry;

import io.github.tylrex.yaranmodernarmors.bench.*;
import static io.github.tylrex.yaranmodernarmors.YaranModernArmors.ID;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.crafting.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.*;

public final class ModBench {
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, ID);
    private static final DeferredRegister<RecipeType<?>> TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, ID);
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, ID);
    public static final DeferredHolder<MenuType<?>, MenuType<BenchMenu>> MENU = MENUS.register("equipment",
            () -> IMenuTypeExtension.create((id, inv, buf) -> new BenchMenu(id, inv, buf.readBlockPos())));
    public static final DeferredHolder<RecipeType<?>, RecipeType<BenchRecipe>> TYPE = TYPES.register("equipment",
            () -> new RecipeType<BenchRecipe>() {});
    public static final DeferredHolder<RecipeSerializer<?>, BenchRecipe.Serializer> SERIALIZER =
            SERIALIZERS.register("equipment", BenchRecipe.Serializer::new);

    public static void register(IEventBus bus) {
        MENUS.register(bus);
        TYPES.register(bus);
        SERIALIZERS.register(bus);
    }
}
