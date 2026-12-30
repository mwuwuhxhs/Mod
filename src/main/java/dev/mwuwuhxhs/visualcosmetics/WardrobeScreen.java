package dev.mwuwuhxhs.visualcosmetics;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class WardrobeScreen extends Screen {
    private static final int PANEL_WIDTH = 320;
    private static final int PANEL_HEIGHT = 350;
    private Button updaterButton;

    public WardrobeScreen() {
        super(Component.literal("Visual Cosmetics"));
    }

    @Override
    protected void init() {
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;
        int x = left + 24;
        int w = PANEL_WIDTH - 48;

        this.addRenderableWidget(Button.builder(capeLabel(), button -> {
            CosmeticSelection.cape = CosmeticSelection.next(CosmeticSelection.cape);
            CosmeticSelection.save();
            button.setMessage(capeLabel());
        }).bounds(x, top + 64, w, 22).build());

        this.addRenderableWidget(Button.builder(wingsLabel(), button -> {
            CosmeticSelection.wings = CosmeticSelection.next(CosmeticSelection.wings);
            CosmeticSelection.save();
            button.setMessage(wingsLabel());
        }).bounds(x, top + 92, w, 22).build());

        this.addRenderableWidget(Button.builder(headwearLabel(), button -> {
            CosmeticSelection.headwear = CosmeticSelection.next(CosmeticSelection.headwear);
            CosmeticSelection.save();
            button.setMessage(headwearLabel());
        }).bounds(x, top + 120, w, 22).build());

        this.addRenderableWidget(Button.builder(maskLabel(), button -> {
            CosmeticSelection.mask = CosmeticSelection.next(CosmeticSelection.mask);
            CosmeticSelection.save();
            button.setMessage(maskLabel());
        }).bounds(x, top + 148, w, 22).build());

        this.addRenderableWidget(Button.builder(jumpCircleLabel(), button -> {
            CosmeticSelection.jumpCircle = !CosmeticSelection.jumpCircle;
            CosmeticSelection.save();
            button.setMessage(jumpCircleLabel());
        }).bounds(x, top + 176, w, 22).build());

        this.addRenderableWidget(Button.builder(auraLabel(), button -> {
            CosmeticSelection.aura = !CosmeticSelection.aura;
            CosmeticSelection.save();
            button.setMessage(auraLabel());
        }).bounds(x, top + 204, w, 22).build());

        this.addRenderableWidget(Button.builder(Component.literal("Сбросить"), button -> {
            CosmeticSelection.cape = CosmeticSelection.Cape.NONE;
            CosmeticSelection.wings = CosmeticSelection.Wings.NONE;
            CosmeticSelection.headwear = CosmeticSelection.Headwear.NONE;
            CosmeticSelection.mask = CosmeticSelection.Mask.NONE;
            CosmeticSelection.aura = false;
            CosmeticSelection.jumpCircle = false;
            CosmeticSelection.save();
            this.rebuildWidgets();
        }).bounds(x, top + 236, 130, 22).build());

        this.addRenderableWidget(Button.builder(Component.literal("Закрыть"), button -> this.onClose())
                .bounds(x + 142, top + 236, 130, 22).build());

        updaterButton = this.addRenderableWidget(Button.builder(
                Component.literal(CosmeticUpdater.actionLabel()), button -> {
                    if (CosmeticUpdater.actionLabel().contains("Установить")
                            || CosmeticUpdater.actionLabel().contains("Скачать")) {
                        CosmeticUpdater.installLatest();
                    } else {
                        CosmeticUpdater.checkForUpdates();
                    }
                }).bounds(x, top + 286, w, 24).build());
    }

    private static Component maskLabel() {
        return Component.literal("Маска: " + switch (CosmeticSelection.mask) {
            case NONE -> "Нет"; case BLACK -> "Чёрная"; case WHITE -> "Белая"; case RED -> "Красная";
        });
    }

    private static Component jumpCircleLabel() {
        return Component.literal("Круг приземления: " + (CosmeticSelection.jumpCircle ? "ВКЛ" : "ВЫКЛ"));
    }

    private static Component auraLabel() {
        return Component.literal("Аура: " + (CosmeticSelection.aura ? "ВКЛ" : "ВЫКЛ"));
    }

    private static Component capeLabel() {
        return Component.literal("Плащ: " + switch (CosmeticSelection.cape) {
            case NONE -> "Нет"; case BLACK -> "Чёрный"; case WHITE -> "Белый";
        });
    }

    private static Component wingsLabel() {
        return Component.literal("Крылья: " + switch (CosmeticSelection.wings) {
            case NONE -> "Нет"; case BLACK -> "Чёрные"; case WHITE -> "Белые";
        });
    }

    private static Component headwearLabel() {
        return Component.literal("Головной убор: " + switch (CosmeticSelection.headwear) {
            case NONE -> "Нет"; case STRAW_HAT -> "Соломенная шляпа"; case ROYAL_CROWN -> "Королевская корона"; case DEVIL_HORNS -> "Рога дьявола";
        });
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;
        int right = left + PANEL_WIDTH;
        graphics.fill(left - 2, top - 2, right + 2, top + PANEL_HEIGHT + 2, 0xC0101420);
        graphics.fill(left, top, right, top + PANEL_HEIGHT, 0xF01B2232);
        graphics.fill(left + 2, top + 2, right - 2, top + 46, 0xFF293750);
        graphics.outline(left, top, PANEL_WIDTH, PANEL_HEIGHT, 0xFF83CFFF);
        graphics.centeredText(this.font, Component.literal("VISUAL COSMETICS"), this.width / 2,
                top + 12, 0xFFFFFFFF);
        graphics.centeredText(this.font, Component.literal("ГАРДЕРОБ ПЕРСОНАЖА"), this.width / 2,
                top + 29, 0xFFBBD7F5);
        graphics.fill(left + 16, top + 52, right - 16, top + 229, 0x503B4D68);
        graphics.centeredText(this.font, Component.literal("КОСМЕТИКА"), this.width / 2,
                top + 53, 0xFF8CDBFF);
        graphics.fill(left + 16, top + 238, right - 16, top + 278, 0x503B4D68);
        graphics.centeredText(this.font, Component.literal("ОБНОВЛЕНИЕ МОДА"), this.width / 2,
                top + 241, 0xFF8CDBFF);
        graphics.centeredText(this.font, Component.literal(CosmeticUpdater.status()), this.width / 2,
                top + 266, 0xFFE0E8F5);
        if (updaterButton != null) {
            updaterButton.setMessage(Component.literal(CosmeticUpdater.actionLabel()));
            String action = CosmeticUpdater.actionLabel();
            updaterButton.active = !action.equals("Проверка...") && !action.equals("Загрузка...");
        }
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
