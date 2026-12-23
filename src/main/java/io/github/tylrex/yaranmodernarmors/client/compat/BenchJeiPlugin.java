package io.github.tylrex.yaranmodernarmors.client.compat;

import io.github.tylrex.yaranmodernarmors.YaranModernArmors;
import io.github.tylrex.yaranmodernarmors.bench.BenchMenu;
import io.github.tylrex.yaranmodernarmors.bench.BenchRecipe;
import io.github.tylrex.yaranmodernarmors.client.BenchScreen;
import io.github.tylrex.yaranmodernarmors.registry.ModBench;
import java.util.Arrays;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeHolder;

/** Discovered by JEI on the client. The bench crafts directly from inventory, so it has no transfer slots. */
@JeiPlugin
public final class BenchJeiPlugin implements IModPlugin {
    private static final RecipeType<RecipeHolder<BenchRecipe>> TYPE =
            RecipeType.createRecipeHolderType(ModBench.TYPE.getId());

    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(YaranModernArmors.ID, "bench");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new Category(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalysts(TYPE, YaranModernArmors.BENCH.get());
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        var level = Minecraft.getInstance().level;
        if (level != null) {
            registration.addRecipes(TYPE, BenchMenu.catalog(level));
        }
    }

    private static final class Category extends AbstractRecipeCategory<RecipeHolder<BenchRecipe>> {
        Category(IGuiHelper gui) {
            super(TYPE, YaranModernArmors.BENCH.get().getName(),
                    gui.createDrawableItemLike(YaranModernArmors.BENCH.get()), 116, 54);
        }

        @Override
        public void setRecipe(IRecipeLayoutBuilder layout, RecipeHolder<BenchRecipe> holder, IFocusGroup focuses) {
            var recipe = holder.value();
            var costs = recipe.costs();
            for (int i = 0; i < costs.size(); i++) {
                var cost = costs.get(i);
                int cell = BenchScreen.ingredientCell(i, costs.size());
                var choices = Arrays.stream(cost.ingredient().getItems())
                        .map(stack -> stack.copyWithCount(cost.count()))
                        .toList();
                layout.addInputSlot(1 + cell % 3 * 18, 1 + cell / 3 * 18)
                        .setStandardSlotBackground().addItemStacks(choices);
            }
            layout.addOutputSlot(95, 19).setOutputSlotBackground()
                    .addItemStack(recipe.output().getDefaultInstance());
        }

        @Override
        public void createRecipeExtras(IRecipeExtrasBuilder extras, RecipeHolder<BenchRecipe> recipe,
                                       IFocusGroup focuses) {
            extras.addRecipeArrow().setPosition(60, 19);
        }
    }
}
