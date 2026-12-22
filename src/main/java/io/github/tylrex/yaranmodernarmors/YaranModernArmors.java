package io.github.tylrex.yaranmodernarmors;

import io.github.tylrex.yaranmodernarmors.armor.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import io.github.tylrex.yaranmodernarmors.config.ServerConfig;
import java.util.List;

@Mod(YaranModernArmors.ID)
public final class YaranModernArmors {
    public static final String ID = "yaranmodernarmors";
    private static final DeferredRegister<ArmorMaterial> MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ID);
    public static final net.neoforged.neoforge.registries.DeferredBlock<BenchBlock> BENCH = BLOCKS.register("yara_workbench",
            () -> new BenchBlock(BlockBehaviour.Properties.of().strength(3).noOcclusion().requiresCorrectToolForDrops()));

    public YaranModernArmors(IEventBus bus, net.neoforged.fml.ModContainer container) {
        container.registerConfig(net.neoforged.fml.config.ModConfig.Type.SERVER, ServerConfig.SPEC);
        bus.addListener(ServerConfig::changed);
        bus.addListener(io.github.tylrex.yaranmodernarmors.network.BalanceView::register);
        bus.addListener(io.github.tylrex.yaranmodernarmors.network.HolsterView::register);
        if (net.neoforged.fml.ModList.get().isLoaded("tacz")) {
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.register(new io.github.tylrex.yaranmodernarmors.compat.tacz.HolsterTracker());
        }
        for (ArmorCatalog set : ArmorCatalog.values()) {
            var material = MATERIALS.register(set.id, () -> new ArmorMaterial(set.defense,
                    set == ArmorCatalog.OFFICER ? 25 : 0, SoundEvents.ARMOR_EQUIP_IRON,
                    () -> Ingredient.of(Items.IRON_INGOT), List.of(new ArmorMaterial.Layer(
                    ResourceLocation.fromNamespaceAndPath(ID, set.id))), set.toughness, 0));
            set.defense.forEach((type, points) -> {
                if (points > 0) ITEMS.register(set.itemId(type), () -> new UniformItem(material, type, set));
            });
        }
        ITEMS.registerSimpleBlockItem(BENCH);
        MATERIALS.register(bus);
        io.github.tylrex.yaranmodernarmors.registry.ModBench.register(bus);
        BLOCKS.register(bus);
        ITEMS.register(bus);
        bus.addListener(YaranModernArmors::creativeTab);
    }

    private static void creativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            ITEMS.getEntries().forEach(item -> {
                if (item.get() instanceof UniformItem) event.accept(item.get());
            });
        } else if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) event.accept(BENCH.get());
    }
}
