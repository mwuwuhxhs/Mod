package dev.mwuwuhxhs.visualcosmetics;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class WardrobeScreen extends Screen {
    private static final int PANEL_WIDTH = 260;
    private static final int PANEL_HEIGHT = 190;

    public WardrobeScreen() {
        super(Component.literal("Visual Cosmetics"));
    }

    @Override
    protected void init() {
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;

        this.addRenderableWidget(Button.builder(capeLabel(), button -> {
            CosmeticSelection.cape = CosmeticSelection.next(CosmeticSelection.cape);
            button.setMessage(capeLabel());
        }).bounds(left + 20, top + 42, 220, 22).build());

        this.addRenderableWidget(Button.builder(wingsLabel(), button -> {
            CosmeticSelection.wings = CosmeticSelection.next(CosmeticSelection.wings);
            button.setMessage(wingsLabel());
        }).bounds(left + 20, top + 72, 220, 22).build());

        this.addRenderableWidget(Button.builder(headwearLabel(), button -> {
            CosmeticSelection.headwear = CosmeticSelection.next(CosmeticSelection.headwear);
            button.setMessage(headwearLabel());
        }).bounds(left + 20, top + 102, 220, 22).build());

        this.addRenderableWidget(Button.builder(Component.literal("Close"), button -> this.onClose())
                .bounds(left + 20, top + 145, 220, 20).build());
    }

    private static Component capeLabel() {
        return Component.literal("Cape: " + CosmeticSelection.cape.name());
    }

    private static Component wingsLabel() {
        return Component.literal("Wings: " + CosmeticSelection.wings.name());
    }

    private static Component headwearLabel() {
        return Component.literal("Headwear: " + CosmeticSelection.headwear.name());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;
        graphics.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xE8202430);
        graphics.renderOutline(left, top, PANEL_WIDTH, PANEL_HEIGHT, 0xFF8C9EFF);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, top + 14, 0xFFFFFFFF);
        graphics.drawCenteredString(this.font, "Choose a cosmetic style", this.width / 2, top + 28, 0xFFB8C2D8);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
