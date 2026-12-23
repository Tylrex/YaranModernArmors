package io.github.tylrex.yaranmodernarmors;

import io.github.tylrex.yaranmodernarmors.armor.*;
import io.github.tylrex.yaranmodernarmors.config.ServerConfig;
import java.util.EnumMap;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(YaranModernArmors.ID)
public final class YaranModernArmors {
    public static final String ID = "yaranmodernarmors";
    private static final DeferredRegister<ArmorMaterial> MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);
    // Full uniform protection, including the Officer bonus, then standalone helmets.
    private static final List<ArmorCatalog> TAB_ORDER = List.of(
            ArmorCatalog.GHILLIE, ArmorCatalog.FIELD_1, ArmorCatalog.MODERN_1, ArmorCatalog.FIELD_2,
            ArmorCatalog.MODERN_2, ArmorCatalog.FLAME, ArmorCatalog.SPECIAL, ArmorCatalog.OFFICER,
            ArmorCatalog.HEAVY, ArmorCatalog.SLIT_WHITE, ArmorCatalog.SLIT_BLACK,
            ArmorCatalog.VISOR_WHITE, ArmorCatalog.VISOR_BLACK);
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
        var equipment = new EnumMap<ArmorCatalog, EnumMap<ArmorItem.Type, DeferredItem<UniformItem>>>(ArmorCatalog.class);
        for (ArmorCatalog set : ArmorCatalog.values()) {
            var material = MATERIALS.register(set.id, () -> new ArmorMaterial(set.defense,
                    set == ArmorCatalog.OFFICER ? 25 : 0, SoundEvents.ARMOR_EQUIP_IRON,
                    () -> Ingredient.of(Items.IRON_INGOT), List.of(new ArmorMaterial.Layer(
                    ResourceLocation.fromNamespaceAndPath(ID, set.id))), set.toughness, 0));
            // EnumMap keeps helmet-to-boots order even when the defense map iterates differently.
            var pieces = new EnumMap<ArmorItem.Type, DeferredItem<UniformItem>>(ArmorItem.Type.class);
            equipment.put(set, pieces);
            set.defense.forEach((type, points) -> {
                if (points > 0) pieces.put(type, ITEMS.register(set.itemId(type), () -> new UniformItem(material, type, set)));
            });
        }
        ITEMS.registerSimpleBlockItem(BENCH);
        TABS.register("equipment", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.yaranmodernarmors"))
                .icon(() -> equipment.get(ArmorCatalog.FLAME).get(ArmorItem.Type.HELMET).toStack())
                .displayItems((parameters, output) -> {
                    output.accept(BENCH.get());
                    TAB_ORDER.forEach(set -> equipment.get(set).values().forEach(output::accept));
                })
                .build());
        MATERIALS.register(bus);
        io.github.tylrex.yaranmodernarmors.registry.ModBench.register(bus);
        BLOCKS.register(bus);
        ITEMS.register(bus);
        TABS.register(bus);
    }
}
