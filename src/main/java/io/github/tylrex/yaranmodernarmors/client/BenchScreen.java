package io.github.tylrex.yaranmodernarmors.client;

import io.github.tylrex.yaranmodernarmors.YaranModernArmors;
import io.github.tylrex.yaranmodernarmors.bench.BenchMenu;
import io.github.tylrex.yaranmodernarmors.registry.ModBench;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = YaranModernArmors.ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class BenchScreen extends AbstractContainerScreen<BenchMenu> {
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
        imageWidth = 260;
        imageHeight = 196;
    }

    @Override
    protected void init() {
        super.init();
        craft = addRenderableWidget(Button.builder(Component.translatable("gui.yaranmodernarmors.craft"),
                button -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, selected))
                .bounds(leftPos + 124, topPos + 168, 124, 20).build());
        containerTick();
    }

    @Override
    protected void containerTick() {
        craft.active = selected < menu.recipes.size() && menu.recipes.get(selected).value().plan(inventory.items) != null;
    }

    @Override
    protected void renderBg(GuiGraphics g, float tick, int mouseX, int mouseY) {
        g.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xff091b20);
        g.fill(leftPos + 2, topPos + 2, leftPos + 258, topPos + 194, 0xff18363b);
        g.fill(leftPos + 115, topPos + 24, leftPos + 255, topPos + 192, 0xff102629);
        g.fill(leftPos + 6, topPos + 6, leftPos + 10, topPos + 18, 0xffec5437);
    }

    private int cell(double x, double y) {
        int col = (int)Math.floor((x - 7) / 21), row = (int)Math.floor((y - 24) / 21);
        return col < 0 || col >= 5 || row < 0 || row >= 8 ? -1 : (row + firstRow) * 5 + col;
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, 15, 8, 0xfff4df, false);
        if (menu.recipes.isEmpty()) return;
        int hovered = cell(mouseX - leftPos, mouseY - topPos);
        for (int i = 0; i < 40 && i + firstRow * 5 < menu.recipes.size(); i++) {
            int index = i + firstRow * 5, x = 7 + i % 5 * 21, y = 24 + i / 5 * 21;
            g.fill(x, y, x + 20, y + 20, selected == index ? 0xffffba50 : hovered == index ? 0xff8ab9ad : 0xff456267);
            g.fill(x + 1, y + 1, x + 19, y + 19, selected == index ? 0xff916137 : 0xff29464c);
            g.renderItem(menu.recipes.get(index).value().output().getDefaultInstance(), x + 2, y + 2);
        }
        var recipe = menu.recipes.get(selected).value();
        g.pose().pushPose();
        g.pose().translate(161, 28, 0);
        g.pose().scale(3, 3, 1);
        g.renderItem(recipe.output().getDefaultInstance(), 0, 0);
        g.pose().popPose();
        int y = 79;
        for (var line : font.split(recipe.output().getDescription(), 134)) {
            g.drawCenteredString(font, line, 185, y, 0xffffce78);
            y += 10;
        }
        for (int i = 0; i < recipe.costs().size(); i++) {
            var cost = recipe.costs().get(i);
            int x = 118 + i % 3 * 46, top = 105 + i / 3 * 20;
            var options = cost.ingredient().getItems();
            if (options.length == 0) continue;
            ItemStack stack = options[0];
            int count = inventory.items.stream().filter(cost.ingredient()).mapToInt(ItemStack::getCount).sum();
            g.renderItem(stack, x, top);
            g.drawString(font, Math.min(99, count) + "/" + cost.count(), x + 16, top + 5,
                    count >= cost.count() ? 0xffacdfbf : 0xffff8872, false);
        }
    }

    @Override
    public void render(GuiGraphics g, int x, int y, float tick) {
        super.render(g, x, y, tick);
        int index = cell(x - leftPos, y - topPos);
        if (index >= 0 && index < menu.recipes.size()) {
            g.renderTooltip(font, menu.recipes.get(index).value().output().getDefaultInstance(), x, y);
        }
    }

    @Override
    public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        firstRow = Math.clamp(firstRow - (int)Math.signum(vertical), 0, Math.max(0, (menu.recipes.size() + 4) / 5 - 8));
        return true;
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        int index = cell(x - leftPos, y - topPos);
        if (button == 0 && index >= 0 && index < menu.recipes.size()) {
            selected = index;
            containerTick();
            return true;
        }
        return super.mouseClicked(x, y, button);
    }
}
