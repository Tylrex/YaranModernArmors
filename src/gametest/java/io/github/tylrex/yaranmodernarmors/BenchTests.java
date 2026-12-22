package io.github.tylrex.yaranmodernarmors;

import io.github.tylrex.yaranmodernarmors.bench.*;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder(YaranModernArmors.ID)
@PrefixGameTestTemplate(false)
public class BenchTests {
    @GameTest(template = "empty")
    public static void equipment(GameTestHelper test) {
        BlockPos pos = new BlockPos(1, 1, 1);
        test.setBlock(pos, YaranModernArmors.BENCH.get());
        var player = test.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(test.absolutePos(pos).getCenter());
        var inv = player.getInventory();
        var menu = new BenchMenu(1, inv, test.absolutePos(pos));
        player.containerMenu = menu;
        test.assertTrue(menu.recipes.size() == 38, "Missing equipment recipes");
        var holder = menu.recipes.stream().filter(r -> r.id().getPath().equals("bench/modern_1_helmet")).findFirst().orElseThrow();
        var recipe = holder.value();
        int index = menu.recipes.indexOf(holder);
        inv.setItem(0, new ItemStack(Items.RED_WOOL, 4));
        inv.setItem(1, new ItemStack(Items.LEATHER, 4));
        test.assertTrue(!menu.clickMenuButton(player, index) && inv.countItem(Items.RED_WOOL) == 4, "Incomplete payment");
        inv.setItem(2, new ItemStack(Items.GOLD_INGOT, 2));
        test.assertTrue(menu.clickMenuButton(player, index) && !menu.clickMenuButton(player, index), "Duplicate craft");
        test.assertTrue(inv.countItem(recipe.output()) == 1 && inv.countItem(Items.GOLD_INGOT) == 1, "Incorrect payment");
        var overlap = new BenchRecipe(List.of(new BenchRecipe.Cost(Ingredient.of(Items.RED_WOOL, Items.WHITE_WOOL), 1),
                new BenchRecipe.Cost(Ingredient.of(Items.RED_WOOL), 1)), recipe.output());
        test.assertTrue(overlap.plan(List.of(new ItemStack(Items.RED_WOOL), new ItemStack(Items.WHITE_WOOL))) != null,
                "Generic ingredient consumed the only exact match");
        test.assertTrue(overlap.plan(List.of(new ItemStack(Items.RED_WOOL))) == null, "Double reservation");
        test.succeed();
    }
}
