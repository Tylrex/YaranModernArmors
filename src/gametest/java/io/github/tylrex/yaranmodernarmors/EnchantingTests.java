package io.github.tylrex.yaranmodernarmors;

import java.util.stream.IntStream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(YaranModernArmors.ID)
@PrefixGameTestTemplate(false)
public class EnchantingTests {
    @GameTest(template = "empty")
    public static void equipmentMenus(GameTestHelper test) {
        var player = test.makeMockPlayer(GameType.SURVIVAL);
        var pos = new BlockPos(1, 1, 1);
        var access = ContainerLevelAccess.create(test.getLevel(), test.absolutePos(pos));
        var protection = player.registryAccess().registryOrThrow(Registries.ENCHANTMENT)
                .getHolderOrThrow(Enchantments.PROTECTION);
        var book = new ItemStack(Items.ENCHANTED_BOOK);
        book.enchant(protection, 1);

        for (String id : new String[]{"officer_helmet", "officer_chestplate", "modern_2_helmet", "visor_white"}) {
            boolean officer = id.startsWith("officer_");
            var piece = new ItemStack(BuiltInRegistries.ITEM.get(
                    ResourceLocation.fromNamespaceAndPath(YaranModernArmors.ID, id)));
            test.setBlock(pos, Blocks.ENCHANTING_TABLE);
            var table = new EnchantmentMenu(1, player.getInventory(), access);
            table.getSlot(0).set(piece.copy());
            int offer = IntStream.range(0, table.enchantClue.length)
                    .filter(i -> table.enchantClue[i] >= 0).findFirst().orElse(-1);
            test.assertTrue((offer >= 0) == officer, id + ": incorrect enchanting table offers");
            if (officer) {
                player.experienceLevel = 30;
                table.getSlot(1).set(new ItemStack(Items.LAPIS_LAZULI, 3));
                test.assertTrue(table.clickMenuButton(player, offer) && table.getSlot(0).getItem().isEnchanted(),
                        id + ": could not apply the table offer");
            }

            test.setBlock(pos, Blocks.ANVIL);
            var anvil = new AnvilMenu(2, player.getInventory(), access);
            anvil.getSlot(0).set(piece.copy());
            anvil.getSlot(1).set(book.copy());
            var output = anvil.getSlot(2).getItem();
            test.assertTrue(officer ? output.getEnchantmentLevel(protection) == 1 : output.isEmpty(),
                    id + ": incorrect Protection book result");

            piece.setDamageValue(20);
            anvil.getSlot(0).set(piece);
            anvil.getSlot(1).set(new ItemStack(Items.IRON_INGOT));
            var repaired = anvil.getSlot(2).getItem();
            test.assertTrue(repaired.is(piece.getItem()) && !repaired.isDamaged(), id + ": repair failed");
            anvil.getSlot(1).set(ItemStack.EMPTY);
            anvil.setItemName("Patrol");
            var renamed = anvil.getSlot(2).getItem();
            test.assertTrue(renamed.getDamageValue() == 20 && renamed.getHoverName().getString().equals("Patrol"),
                    id + ": rename failed or changed durability");
        }
        test.succeed();
    }
}
