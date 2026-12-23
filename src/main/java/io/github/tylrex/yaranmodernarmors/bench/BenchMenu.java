package io.github.tylrex.yaranmodernarmors.bench;

import io.github.tylrex.yaranmodernarmors.YaranModernArmors;
import io.github.tylrex.yaranmodernarmors.registry.ModBench;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;

public final class BenchMenu extends AbstractContainerMenu {
    public final List<RecipeHolder<BenchRecipe>> recipes;
    private final Inventory inventory;
    private final BlockPos pos;
    private final Level level;
    private long lastCraft = Long.MIN_VALUE;

    public BenchMenu(int id, Inventory inventory, BlockPos pos) {
        super(ModBench.MENU.get(), id);
        this.inventory = inventory;
        this.pos = pos;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, 9 + row * 9 + col, 104 + col * 18, 113 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col, 104 + col * 18, 171));
        level = inventory.player.level();
        recipes = catalog(level);
        if (!recipes.isEmpty()) io.github.tylrex.yaranmodernarmors.EquipmentAdvancements.award(inventory.player, "root");
    }

    // JEI must show only the recipes that the menu can address by button index.
    public static List<RecipeHolder<BenchRecipe>> catalog(Level level) {
        var list = level.getRecipeManager().getAllRecipesFor(ModBench.TYPE.get()).stream()
                .sorted(Comparator.comparing(r -> r.id().toString())).toList();
        if (list.size() > 128) {
            com.mojang.logging.LogUtils.getLogger().error("Too many equipment recipes: {} (maximum 128)", list.size());
            return List.of();
        }
        return list;
    }

    public boolean at(BlockPos location) { return pos.equals(location); }

    @Override
    public boolean stillValid(Player player) {
        return player == inventory.player && player.level() == level && level.getBlockState(pos).is(YaranModernArmors.BENCH.get())
                && player.distanceToSqr(pos.getCenter()) <= 64 && !recipes.isEmpty()
                && level.getRecipeManager().byKey(recipes.getFirst().id()).orElse(null) == recipes.getFirst();
    }

    @Override
    public boolean clickMenuButton(Player player, int index) {
        if (level.isClientSide || player.containerMenu != this || !stillValid(player) || player.isSpectator() || !getCarried().isEmpty()
                || index < 0 || index >= recipes.size() || lastCraft == level.getGameTime()) return false;
        var holder = recipes.get(index);
        if (level.getRecipeManager().byKey(holder.id()).orElse(null) != holder) return false;
        var before = inventory.items.stream().map(ItemStack::copy).toList();
        var counts = holder.value().plan(before);
        if (counts == null) return false;
        for (int i = 0; i < counts.length; i++) {
            if (!ItemStack.matches(before.get(i), inventory.getItem(i))) return false;
        }
        lastCraft = level.getGameTime();
        boolean inserted = false;
        for (int i = 0; i < counts.length; i++) {
            if (!inserted && counts[i] == 0) {
                inventory.setItem(i, new ItemStack(holder.value().output()));
                inserted = true;
            } else if (counts[i] != before.get(i).getCount()) {
                inventory.setItem(i, before.get(i).copyWithCount(counts[i]));
            }
        }
        inventory.setChanged();
        io.github.tylrex.yaranmodernarmors.EquipmentAdvancements.award(player, "first");
        broadcastChanges();
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        ItemStack stack = slot.getItem();
        if (stack.isEmpty()) return ItemStack.EMPTY;
        ItemStack original = stack.copy();
        if (!moveItemStackTo(stack, index < 27 ? 27 : 0, index < 27 ? 36 : 27, false)) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        slot.onTake(player, stack);
        return original;
    }
}
