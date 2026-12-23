package io.github.tylrex.yaranmodernarmors.client;

import io.github.tylrex.yaranmodernarmors.YaranModernArmors;
import io.github.tylrex.yaranmodernarmors.bench.BenchMenu;
import io.github.tylrex.yaranmodernarmors.registry.ModBench;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = YaranModernArmors.ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class BenchScreen extends AbstractContainerScreen<BenchMenu> {
    @SubscribeEvent
    public static void addLayers(net.neoforged.neoforge.client.event.EntityRenderersEvent.AddLayers event) {
        if (net.neoforged.fml.ModList.get().isLoaded("tacz")) {
            io.github.tylrex.yaranmodernarmors.client.compat.HolsterLayer.install(event);
        }
    }

    private final Inventory inventory;
    private int selected;
    private int firstRow;
    private Button craft;

    @SubscribeEvent
    public static void register(RegisterMenuScreensEvent event) {
        event.register(ModBench.MENU.get(), BenchScreen::new);
    }

    public BenchScreen(BenchMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.inventory = inventory;
        imageWidth = 272;
        imageHeight = 196;
    }

    private static final ResourceLocation PANEL = ResourceLocation.fromNamespaceAndPath(
            YaranModernArmors.ID, "textures/gui/yara_workbench.png");
    private static final ResourceLocation SLIDER = ResourceLocation.withDefaultNamespace("container/stonecutter/scroller");
    private boolean dragging;

    @Override
    protected void init() {
        super.init();
        craft = addRenderableWidget(Button.builder(Component.translatable("gui.yaranmodernarmors.craft"),
                button -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, selected))
                .bounds(leftPos + 184, topPos + 73, 80, 20).build());
        containerTick();
    }

    @Override
    protected void containerTick() {
        craft.active = selected < menu.recipes.size() && menu.getCarried().isEmpty()
                && menu.recipes.get(selected).value().plan(inventory.items) != null;
    }

    private int maxRow() { return Math.max(0, (menu.recipes.size() + 3) / 4 - 9); }

    @Override
    protected void renderBg(GuiGraphics g, float tick, int mouseX, int mouseY) {
        g.blit(PANEL, leftPos, topPos, 0, 0, imageWidth, imageHeight, imageWidth, imageHeight);
        int offset = maxRow() == 0 ? 0 : firstRow * 149 / maxRow();
        g.blitSprite(SLIDER, leftPos + 79, topPos + 21 + offset, 12, 15);
    }

    private int cell(double x, double y) {
        if (x < 7 || x >= 79 || y < 22 || y >= 184) return -1;
        return ((int)(y - 22) / 18 + firstRow) * 4 + (int)(x - 7) / 18;
    }

    // Center small counted recipes, keeping all nine cells available to data packs.
    public static int ingredientCell(int i, int size) {
        return switch (size) {
            case 1 -> 4;
            case 2 -> 3 + i * 2;
            case 3 -> 3 + i;
            case 4 -> i * 2 + 1;
            default -> i;
        };
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, Component.translatable("gui.yaranmodernarmors.recipes"), 8, 8, 0x404040, false);
        g.drawString(font, title, 104, 8, 0x404040, false);
        g.drawString(font, playerInventoryTitle, 104, 101, 0x404040, false);
        if (menu.recipes.isEmpty()) return;
        int hovered = cell(mouseX - leftPos, mouseY - topPos);
        for (int i = 0; i < 36; i++) {
            int index = i + firstRow * 4, x = 7 + i % 4 * 18, y = 22 + i / 4 * 18;
            if (index >= menu.recipes.size()) break;
            if (index == selected) {
                g.fill(x, y, x + 18, y + 18, 0xff58261f);
                g.fill(x + 1, y + 1, x + 17, y + 17, 0xffd78971);
            }
            if (index == hovered) g.fill(x, y, x + 18, y + 18, 0x80ffffff);
            g.renderItem(menu.recipes.get(index).value().output().getDefaultInstance(), x + 1, y + 1);
        }
        var recipe = menu.recipes.get(selected).value();
        g.renderItem(recipe.output().getDefaultInstance(), 216, 42);
        for (int i = 0; i < recipe.costs().size(); i++) {
            var cost = recipe.costs().get(i);
            int pos = ingredientCell(i, recipe.costs().size());
            int x = 113 + pos % 3 * 18, y = 24 + pos / 3 * 18;
            var options = cost.ingredient().getItems();
            if (options.length == 0) continue;
            var stack = options[(inventory.player.tickCount / 30) % options.length].copyWithCount(cost.count());
            boolean missing = owned(cost) < cost.count();
            if (missing) g.fill(x, y, x + 16, y + 16, 0xffb65b54);
            g.renderItem(stack, x, y);
            g.renderItemDecorations(font, stack, x, y);
        }
    }

    private int owned(io.github.tylrex.yaranmodernarmors.bench.BenchRecipe.Cost cost) {
        return inventory.items.stream().filter(s -> !s.isEmpty() && !s.hasCraftingRemainingItem() && cost.ingredient().test(s))
                .mapToInt(ItemStack::getCount).sum();
    }

    @Override
    public void render(GuiGraphics g, int x, int y, float tick) {
        super.render(g, x, y, tick);
        renderTooltip(g, x, y);
        if (menu.recipes.isEmpty() || !menu.getCarried().isEmpty()) return;
        int dx = x - leftPos, dy = y - topPos;
        int index = cell(dx, dy);
        if (dx >= 210 && dx < 238 && dy >= 36 && dy < 64) index = selected;
        if (index >= 0 && index < menu.recipes.size()) {
            g.renderTooltip(font, menu.recipes.get(index).value().output().getDefaultInstance(), x, y);
        }
        if (dx < 112 || dx >= 166 || dy < 23 || dy >= 77) return;
        var costs = menu.recipes.get(selected).value().costs();
        for (int i = 0; i < costs.size(); i++) {
            if (ingredientCell(i, costs.size()) != (dx - 112) / 18 + (dy - 23) / 18 * 3) continue;
            var cost = costs.get(i);
            var options = cost.ingredient().getItems();
            if (options.length == 0) return;
            int count = owned(cost);
            var label = Component.literal(count + " / " + cost.count()).withStyle(count < cost.count() ? ChatFormatting.RED : ChatFormatting.GREEN);
            g.renderComponentTooltip(font, List.of(options[(inventory.player.tickCount / 30) % options.length].getHoverName(), label), x, y);
        }
    }

    @Override
    public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        firstRow = Math.clamp(firstRow - (int)Math.signum(vertical), 0, maxRow());
        return true;
    }

    private void scrollTo(double y) {
        firstRow = Math.clamp(Math.round((y - topPos - 28.5) * maxRow() / 149), 0, maxRow());
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        if (!dragging) return super.mouseDragged(x, y, button, dx, dy);
        scrollTo(y);
        return true;
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        dragging = false;
        return super.mouseReleased(x, y, button);
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (button == 0 && x >= leftPos + 79 && x < leftPos + 91 && y >= topPos + 21 && y < topPos + 185) {
            dragging = true;
            scrollTo(y);
            return true;
        }
        int index = cell(x - leftPos, y - topPos);
        if (button == 0 && index >= 0 && index < menu.recipes.size()) {
            selected = index;
            containerTick();
            return true;
        }
        return super.mouseClicked(x, y, button);
    }
}
