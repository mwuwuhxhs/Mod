package dev.mwuwuhxhs.visualcosmetics;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class WardrobeScreen extends Screen {
    private static final int PANEL_WIDTH = 280;
    private static final int PANEL_HEIGHT = 300;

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

        this.addRenderableWidget(Button.builder(jumpCircleLabel(), button -> {
            CosmeticSelection.jumpCircle = !CosmeticSelection.jumpCircle;
            CosmeticSelection.save();
            button.setMessage(jumpCircleLabel());
        }).bounds(left + 20, top + 145, 240, 22).build());

        this.addRenderableWidget(Button.builder(auraLabel(), button -> {
            CosmeticSelection.aura = !CosmeticSelection.aura;
            CosmeticSelection.save();
            button.setMessage(auraLabel());
        }).bounds(left + 20, top + 175, 240, 22).build());

        this.addRenderableWidget(Button.builder(Component.literal("Reset all"), button -> {
            CosmeticSelection.cape = CosmeticSelection.Cape.NONE;
            CosmeticSelection.wings = CosmeticSelection.Wings.NONE;
            CosmeticSelection.headwear = CosmeticSelection.Headwear.NONE;
            CosmeticSelection.aura = false;
            CosmeticSelection.save();
            this.rebuildWidgets();
        }).bounds(left + 20, top + 208, 115, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Close"), button -> this.onClose())
                .bounds(left + 145, top + 208, 115, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal(CosmeticUpdater.actionLabel()), button -> {
            if (CosmeticUpdater.actionLabel().equals("Download update")) CosmeticUpdater.installLatest();
            else CosmeticUpdater.checkForUpdates();
        }).bounds(left + 20, top + 240, 240, 22).build());
    }

    private static Component jumpCircleLabel() {
        return Component.literal("Jump Circle: " + (CosmeticSelection.jumpCircle ? "ON" : "OFF"));
    }

    private static Component auraLabel() {
        return Component.literal("Aura: " + (CosmeticSelection.aura ? "ON" : "OFF"));
    }

    private static Component capeLabel() {
        return Component.literal("Cape: " + switch (CosmeticSelection.cape) { case NONE -> "None"; case BLACK -> "Black"; case WHITE -> "White"; });
    }

    private static Component wingsLabel() {
        return Component.literal("Wings: " + switch (CosmeticSelection.wings) { case NONE -> "None"; case BLACK -> "Black"; case WHITE -> "White"; });
    }

    private static Component headwearLabel() {
        return Component.literal("Hat: " + switch (CosmeticSelection.headwear) { case NONE -> "None"; case STRAW_HAT -> "Chinese straw hat"; case ROYAL_CROWN -> "Golden royal crown"; });
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;
        graphics.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xE8202430);
        graphics.outline(left, top, PANEL_WIDTH, PANEL_HEIGHT, 0xFF8C9EFF);
        graphics.centeredText(this.font, this.title, this.width / 2, top + 17, 0xFFFFFFFF);
        graphics.centeredText(this.font, Component.literal("Selections are saved automatically"), this.width / 2, top + 34, 0xFFB8C2D8);
        graphics.centeredText(this.font, Component.literal(CosmeticUpdater.status()), this.width / 2, top + 280, 0xFFB8C2D8);
        for (var widget : this.children()) {
            if (widget instanceof Button button && button.getY() == top + 240) {
                button.setMessage(Component.literal(CosmeticUpdater.actionLabel()));
                button.active = !CosmeticUpdater.actionLabel().equals("Checking...")
                        && !CosmeticUpdater.actionLabel().equals("Downloading...");
            }
        }
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
