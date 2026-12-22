package io.github.tylrex.yaranmodernarmors.bench;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.tylrex.yaranmodernarmors.armor.UniformItem;
import io.github.tylrex.yaranmodernarmors.registry.ModBench;
import java.util.*;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

public record BenchRecipe(List<Cost> costs, Item output) implements Recipe<RecipeInput> {
    public record Cost(Ingredient ingredient, int count) {
        static final Codec<Cost> CODEC = RecordCodecBuilder.create(b -> b.group(
                Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(Cost::ingredient),
                Codec.intRange(1, 64).fieldOf("count").forGetter(Cost::count)
        ).apply(b, Cost::new));
    }

    public BenchRecipe {
        costs = List.copyOf(costs);
        if (!(output instanceof UniformItem)) throw new IllegalArgumentException("Expected Yaran armor");
    }

    public static final class Serializer implements RecipeSerializer<BenchRecipe> {
        private static final MapCodec<BenchRecipe> CODEC = RecordCodecBuilder.mapCodec(b -> b.group(
                Cost.CODEC.listOf(1, 9).fieldOf("costs").forGetter(BenchRecipe::costs),
                BuiltInRegistries.ITEM.byNameCodec().fieldOf("output").forGetter(BenchRecipe::output)
        ).apply(b, BenchRecipe::new));
        public MapCodec<BenchRecipe> codec() { return CODEC; }
        public StreamCodec<RegistryFriendlyByteBuf, BenchRecipe> streamCodec() {
            return ByteBufCodecs.fromCodecWithRegistries(CODEC.codec());
        }
    }

    // Reassign earlier reservations along an augmenting path when tags overlap.
    private boolean reserve(int cost, List<ItemStack> slots, int[][] used, int[] free, boolean[] visited) {
        if (visited[cost]) return false;
        visited[cost] = true;
        for (int s = 0; s < slots.size(); s++) {
            ItemStack stack = slots.get(s);
            if (stack.isEmpty() || stack.hasCraftingRemainingItem() || !costs.get(cost).ingredient.test(stack)) continue;
            if (free[s] > 0) {
                free[s]--;
                used[cost][s]++;
                return true;
            }
            for (int other = 0; other < costs.size(); other++) {
                if (used[other][s] > 0 && reserve(other, slots, used, free, visited)) {
                    used[other][s]--;
                    used[cost][s]++;
                    return true;
                }
            }
        }
        return false;
    }

    public int[] plan(List<ItemStack> slots) {
        int[] free = slots.stream().mapToInt(ItemStack::getCount).toArray();
        int[][] used = new int[costs.size()][slots.size()];
        for (int i = 0; i < costs.size(); i++) {
            for (int n = 0; n < costs.get(i).count; n++) {
                if (!reserve(i, slots, used, free, new boolean[costs.size()])) return null;
            }
        }
        for (int count : free) if (count == 0) return free;
        // Consolidate the payment in one compatible stack when all slots were occupied.
        for (int target = 0; target < slots.size(); target++) {
            int needed = free[target];
            int[] alternative = free.clone();
            for (int cost = 0; cost < costs.size() && needed > 0; cost++) {
                if (slots.get(target).hasCraftingRemainingItem() || !costs.get(cost).ingredient.test(slots.get(target))) continue;
                for (int source = 0; source < slots.size() && needed > 0; source++) {
                    if (source == target) continue;
                    int moved = Math.min(needed, used[cost][source]);
                    alternative[source] += moved;
                    needed -= moved;
                }
            }
            if (needed == 0) {
                alternative[target] = 0;
                return alternative;
            }
        }
        return null;
    }

    public boolean matches(RecipeInput input, Level level) {
        return plan(java.util.stream.IntStream.range(0, input.size()).mapToObj(input::getItem).toList()) != null;
    }
    public boolean isSpecial() { return true; }
    public boolean canCraftInDimensions(int width, int height) { return false; }
    public ItemStack assemble(RecipeInput input, HolderLookup.Provider registries) { return new ItemStack(output); }
    public ItemStack getResultItem(HolderLookup.Provider registries) { return new ItemStack(output); }
    public RecipeSerializer<?> getSerializer() { return ModBench.SERIALIZER.get(); }
    public RecipeType<?> getType() { return ModBench.TYPE.get(); }
}
