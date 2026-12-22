package io.github.tylrex.yaranmodernarmors;

import io.github.tylrex.yaranmodernarmors.bench.*;
import io.github.tylrex.yaranmodernarmors.config.ServerConfig.Rules;
import io.github.tylrex.yaranmodernarmors.network.BalanceView;
import io.github.tylrex.yaranmodernarmors.network.HolsterView;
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
    public static void balance(GameTestHelper test) {
        var rules = new Rules(.11, .12, -.13, -.14, -.15, -.16, 55, 66, 2.5, .77, .88, false);
        var buffer = new net.minecraft.network.RegistryFriendlyByteBuf(
                io.netty.buffer.Unpooled.buffer(), test.getLevel().registryAccess());
        try {
            BalanceView.CODEC.encode(buffer, new BalanceView(rules));
            test.assertTrue(rules.equals(BalanceView.CODEC.decode(buffer).rules()) && !buffer.isReadable(),
                    "Tooltip rules changed in transit");
            buffer.readerIndex(0);
            buffer.setDouble(0, Double.NaN);
            try {
                BalanceView.CODEC.decode(buffer);
                test.fail("Non-finite mobility accepted");
            } catch (IllegalArgumentException expected) {
                test.assertTrue(expected.getMessage().contains("mobility.modern_1"), "Unexpected validation error");
            }
        } finally {
            buffer.release();
        }
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void holsters(GameTestHelper test) {
        var player = test.makeMockPlayer(GameType.SURVIVAL);
        var level = test.getLevel();
        var id = net.minecraft.resources.ResourceLocation.parse("tacz:glock_17");
        var view = new HolsterView(player.getId(), player.getUUID(), HolsterView.Anchor.RIGHT_THIGH, id);
        var buffer = new net.minecraft.network.RegistryFriendlyByteBuf(io.netty.buffer.Unpooled.buffer(), level.registryAccess());
        try {
            var codec = HolsterView.CODEC;
            var empty = new HolsterView(player.getId(), player.getUUID(), HolsterView.Anchor.NONE, null);
            codec.encode(buffer, empty);
            codec.encode(buffer, view);
            test.assertTrue(empty.equals(codec.decode(buffer)) && view.equals(codec.decode(buffer))
                    && !buffer.isReadable(), "Holster snapshots changed in transit");
            buffer.clear();
            buffer.writeVarInt(player.getId());
            buffer.writeUUID(player.getUUID());
            buffer.writeVarInt(HolsterView.Anchor.values().length);
            try {
                codec.decode(buffer);
                test.fail("Unknown holster anchor accepted");
            } catch (ArrayIndexOutOfBoundsException expected) {
                // FriendlyByteBuf.readEnum rejects an unknown ordinal.
            }
            buffer.clear();
            buffer.writeVarInt(player.getId());
            buffer.writeUUID(player.getUUID());
            buffer.writeEnum(HolsterView.Anchor.BELT);
            buffer.writeUtf("tacz:" + "a".repeat(252));
            try {
                codec.decode(buffer);
                test.fail("Oversized gun ID accepted");
            } catch (io.netty.handler.codec.DecoderException expected) {
                // The ID exceeds the protocol limit by one character.
            }
        } finally {
            buffer.release();
        }
        if (net.neoforged.fml.ModList.get().isLoaded("tacz")) TaczCheck.verify(test, player, id);
        test.succeed();
    }

    private static class TaczCheck {
        static void verify(GameTestHelper test, net.minecraft.world.entity.player.Player player,
                           net.minecraft.resources.ResourceLocation id) {
            var gun = com.tacz.guns.api.item.builder.GunItemBuilder.create().setId(id).setAmmoCount(5).build(player.registryAccess());
            var rifle = com.tacz.guns.api.item.builder.GunItemBuilder.create()
                    .setId(net.minecraft.resources.ResourceLocation.parse("tacz:ak47")).build(player.registryAccess());
            var before = gun.copy();
            player.getInventory().setItem(1, rifle);
            player.getInventory().setItem(2, gun);
            test.assertTrue(id.equals(io.github.tylrex.yaranmodernarmors.compat.tacz.TaczPistols.select(player)), "Pistol selection failed");
            player.getInventory().selected = 2;
            test.assertTrue(io.github.tylrex.yaranmodernarmors.compat.tacz.TaczPistols.select(player) == null, "Drawn pistol still visible");
            test.assertTrue(ItemStack.matches(before, player.getInventory().getItem(2)), "Pistol changed");
        }
    }

    @GameTest(template = "empty")
    public static void craftEveryUniformPiece(GameTestHelper test) {
        BlockPos pos = new BlockPos(1, 1, 1);
        test.setBlock(pos, YaranModernArmors.BENCH.get());
        var player = test.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(test.absolutePos(pos).getCenter());
        var inv = player.getInventory();
        var menu = new BenchMenu(1, inv, test.absolutePos(pos));
        player.containerMenu = menu;
        test.assertTrue(menu.recipes.size() == 38, "Missing equipment recipes");
        // Use the same menu throughout, with one request per server tick.
        var sequence = test.startSequence();
        for (var holder : menu.recipes) {
            sequence.thenExecuteAfter(1, () -> {
                inv.clearContent();
                int slot = 0;
                for (var cost : holder.value().costs()) {
                    var choices = cost.ingredient().getItems();
                    test.assertTrue(choices.length > 0, "Unresolved ingredient in " + holder.id());
                    inv.setItem(slot++, choices[0].copyWithCount(cost.count()));
                }
                test.assertTrue(menu.clickMenuButton(player, menu.recipes.indexOf(holder)), "Cannot craft " + holder.id());
                var remaining = inv.items.stream().filter(stack -> !stack.isEmpty()).toList();
                test.assertTrue(remaining.size() == 1 && remaining.getFirst().getCount() == 1
                        && remaining.getFirst().is(holder.value().output()), "Incorrect transaction for " + holder.id());
            });
        }
        sequence.thenSucceed();
    }

    @GameTest(template = "empty")
    public static void equipment(GameTestHelper test) {
        BlockPos pos = new BlockPos(1, 1, 1);
        test.setBlock(pos, YaranModernArmors.BENCH.get());
        var player = test.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(test.absolutePos(pos).getCenter());
        var inv = player.getInventory();
        var menu = new BenchMenu(1, inv, test.absolutePos(pos));
        player.containerMenu = menu;
        var holder = menu.recipes.stream().filter(r -> r.id().getPath().equals("bench/modern_1_helmet")).findFirst().orElseThrow();
        var recipe = holder.value();
        int index = menu.recipes.indexOf(holder);
        inv.setItem(0, new ItemStack(Items.RED_WOOL, 4));
        inv.setItem(1, new ItemStack(Items.LEATHER, 4));
        test.assertTrue(!menu.clickMenuButton(player, index) && inv.countItem(Items.RED_WOOL) == 4, "Incomplete payment");
        inv.setItem(2, new ItemStack(Items.GOLD_INGOT, 2));
        test.assertTrue(menu.clickMenuButton(player, index) && !menu.clickMenuButton(player, index), "Duplicate craft");
        test.assertTrue(inv.countItem(recipe.output()) == 1 && inv.countItem(Items.GOLD_INGOT) == 1, "Incorrect payment");
        // A second viewer has independent payment and cooldown state at the same block.
        var other = test.makeMockPlayer(GameType.SURVIVAL);
        other.setPos(player.position());
        var second = other.getInventory();
        second.setItem(0, new ItemStack(Items.RED_WOOL, 2));
        second.setItem(1, new ItemStack(Items.LEATHER, 2));
        second.setItem(2, new ItemStack(Items.GOLD_INGOT));
        var stale = new BenchMenu(2, second, test.absolutePos(pos));
        var current = new BenchMenu(3, second, test.absolutePos(pos));
        other.containerMenu = current;
        test.assertTrue(!stale.clickMenuButton(other, index) && current.clickMenuButton(other, index),
                "Reopening the bench did not isolate the active menu");
        test.assertTrue(second.countItem(recipe.output()) == 1 && second.countItem(Items.GOLD_INGOT) == 0
                && inv.countItem(Items.GOLD_INGOT) == 1, "Viewers shared inventory state");
        var overlap = new BenchRecipe(List.of(new BenchRecipe.Cost(Ingredient.of(Items.RED_WOOL, Items.WHITE_WOOL), 1),
                new BenchRecipe.Cost(Ingredient.of(Items.RED_WOOL), 1)), recipe.output());
        test.assertTrue(overlap.plan(List.of(new ItemStack(Items.RED_WOOL), new ItemStack(Items.WHITE_WOOL))) != null,
                "Generic ingredient consumed the only exact match");
        test.assertTrue(overlap.plan(List.of(new ItemStack(Items.RED_WOOL))) == null, "Double reservation");
        var full = List.of(new ItemStack(Items.RED_WOOL, 64), new ItemStack(Items.LEATHER, 64),
                new ItemStack(Items.GOLD_INGOT, 64));
        test.assertTrue(recipe.plan(full) == null, "Output has no free slot");
        var split = new java.util.ArrayList<>(full);
        split.add(new ItemStack(Items.LEATHER, 2));
        int[] plan = recipe.plan(split);
        test.assertTrue(plan != null && plan[3] == 0 && plan[1] == 64, "Small stack could free an output slot");
        test.assertTrue(menu.slots.size() == 36, "Recipe previews cannot be real slots");
        menu.quickMoveStack(player, 27);
        test.assertTrue(inv.getItem(0).isEmpty() && inv.countItem(Items.RED_WOOL) == 2, "Shift-click lost inventory");
        test.setBlock(pos, net.minecraft.world.level.block.Blocks.AIR);
        test.assertTrue(!menu.stillValid(player) && !current.stillValid(other), "Removed bench remained active");
        test.succeed();
    }
}
