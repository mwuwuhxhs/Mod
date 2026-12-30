package dev.mwuwuhxhs.visualcosmetics;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class WardrobeScreen extends Screen {
    private static final int PANEL_WIDTH = 280;
    private static final int PANEL_HEIGHT = 240;

    public WardrobeScreen() {
        super(Component.literal("Visual Cosmetics"));
    }

    @Override
    protected void init() {
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;

        this.addRenderableWidget(Button.builder(capeLabel(), button -> {
            CosmeticSelection.cape = CosmeticSelection.next(CosmeticSelection.cape);
            CosmeticSelection.save();
            button.setMessage(capeLabel());
        }).bounds(left + 20, top + 55, 240, 22).build());

        this.addRenderableWidget(Button.builder(wingsLabel(), button -> {
            CosmeticSelection.wings = CosmeticSelection.next(CosmeticSelection.wings);
            CosmeticSelection.save();
            button.setMessage(wingsLabel());
        }).bounds(left + 20, top + 85, 240, 22).build());

        this.addRenderableWidget(Button.builder(headwearLabel(), button -> {
            CosmeticSelection.headwear = CosmeticSelection.next(CosmeticSelection.headwear);
            CosmeticSelection.save();
            button.setMessage(headwearLabel());
        }).bounds(left + 20, top + 115, 240, 22).build());

        this.addRenderableWidget(Button.builder(Component.literal("Reset all"), button -> {
            CosmeticSelection.cape = CosmeticSelection.Cape.NONE;
            CosmeticSelection.wings = CosmeticSelection.Wings.NONE;
            CosmeticSelection.headwear = CosmeticSelection.Headwear.NONE;
            CosmeticSelection.save();
            this.rebuildWidgets();
        }).bounds(left + 20, top + 155, 115, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Close"), button -> this.onClose())
                .bounds(left + 145, top + 155, 115, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Check / install update"), button -> {
            CosmeticUpdater.installLatest();
            button.setMessage(Component.literal("Downloading..."));
        }).bounds(left + 20, top + 188, 240, 22).build());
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
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        // Do not call extractBackground here: it requests a blur pass, which can
        // conflict with other screen/rendering mods and crash with "Can only blur once per frame".
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;
        graphics.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xE8202430);
        graphics.outline(left, top, PANEL_WIDTH, PANEL_HEIGHT, 0xFF8C9EFF);
        graphics.centeredText(this.font, this.title, this.width / 2, top + 17, 0xFFFFFFFF);
        graphics.centeredText(this.font, Component.literal("Selections are saved automatically"), this.width / 2, top + 34, 0xFFB8C2D8);
        graphics.centeredText(this.font, Component.literal(CosmeticUpdater.status()), this.width / 2, top + 220, 0xFFB8C2D8);
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
