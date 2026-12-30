package dev.mwuwuhxhs.visualcosmetics;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class WardrobeScreen extends Screen {
    private static final int PANEL_WIDTH = 440;
    private static final int PANEL_HEIGHT = 310;
    private Button updaterButton;

    public WardrobeScreen() {
        super(Component.literal("Visual Cosmetics"));
    }

    @Override
    protected void init() {
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;
        int cosmeticX = left + 18;
        int cosmeticWidth = 238;
        int sideX = left + 270;
        int sideWidth = 152;

        this.addRenderableWidget(Button.builder(capeLabel(), button -> {
            CosmeticSelection.cape = CosmeticSelection.next(CosmeticSelection.cape);
            CosmeticSelection.save();
            button.setMessage(capeLabel());
        }).bounds(cosmeticX, top + 56, cosmeticWidth, 18).build());

        this.addRenderableWidget(Button.builder(wingsLabel(), button -> {
            CosmeticSelection.wings = CosmeticSelection.next(CosmeticSelection.wings);
            CosmeticSelection.save();
            button.setMessage(wingsLabel());
        }).bounds(cosmeticX, top + 78, cosmeticWidth, 18).build());

        this.addRenderableWidget(Button.builder(headwearLabel(), button -> {
            CosmeticSelection.headwear = CosmeticSelection.next(CosmeticSelection.headwear);
            CosmeticSelection.save();
            button.setMessage(headwearLabel());
        }).bounds(cosmeticX, top + 100, cosmeticWidth, 18).build());

        this.addRenderableWidget(Button.builder(maskLabel(), button -> {
            CosmeticSelection.mask = CosmeticSelection.next(CosmeticSelection.mask);
            CosmeticSelection.save();
            button.setMessage(maskLabel());
        }).bounds(cosmeticX, top + 122, cosmeticWidth, 18).build());

        this.addRenderableWidget(Button.builder(jumpCircleLabel(), button -> {
            CosmeticSelection.jumpCircle = !CosmeticSelection.jumpCircle;
            CosmeticSelection.save();
            button.setMessage(jumpCircleLabel());
        }).bounds(cosmeticX, top + 144, cosmeticWidth, 18).build());

        this.addRenderableWidget(Button.builder(auraLabel(), button -> {
            CosmeticSelection.aura = !CosmeticSelection.aura;
            CosmeticSelection.save();
            button.setMessage(auraLabel());
        }).bounds(cosmeticX, top + 166, cosmeticWidth, 18).build());

        this.addRenderableWidget(Button.builder(jumpColorLabel(), button -> {
            CosmeticSelection.jumpCircleColor = CosmeticSelection.next(CosmeticSelection.jumpCircleColor);
            CosmeticSelection.save();
            button.setMessage(jumpColorLabel());
        }).bounds(cosmeticX, top + 188, cosmeticWidth, 18).build());

        this.addRenderableWidget(Button.builder(auraColorLabel(), button -> {
            CosmeticSelection.auraColor = CosmeticSelection.next(CosmeticSelection.auraColor);
            CosmeticSelection.save();
            button.setMessage(auraColorLabel());
        }).bounds(cosmeticX, top + 210, cosmeticWidth, 18).build());

        this.addRenderableWidget(Button.builder(Component.literal("Сбросить косметику"), button -> {
            CosmeticSelection.cape = CosmeticSelection.Cape.NONE;
            CosmeticSelection.wings = CosmeticSelection.Wings.NONE;
            CosmeticSelection.headwear = CosmeticSelection.Headwear.NONE;
            CosmeticSelection.mask = CosmeticSelection.Mask.NONE;
            CosmeticSelection.aura = false;
            CosmeticSelection.jumpCircle = false;
            CosmeticSelection.auraColor = CosmeticSelection.Color.CYAN;
            CosmeticSelection.jumpCircleColor = CosmeticSelection.Color.CYAN;
            CosmeticSelection.save();
            this.rebuildWidgets();
        }).bounds(cosmeticX, top + 232, cosmeticWidth, 18).build());

        // Keep updater and close controls in a separate right-hand column.
        updaterButton = this.addRenderableWidget(Button.builder(
                Component.literal(CosmeticUpdater.actionLabel()), button -> CosmeticUpdater.performAction())
                .bounds(sideX, top + 130, sideWidth, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Закрыть"), button -> this.onClose())
                .bounds(sideX, top + 232, sideWidth, 18).build());
    }

    private static Component maskLabel() {
        return Component.literal("Маска на всё лицо: " + switch (CosmeticSelection.mask) {
            case NONE -> "Нет"; case BLACK -> "Чёрная"; case WHITE -> "Белая"; case RED -> "Красная";
        });
    }

    private static Component jumpCircleLabel() {
        return Component.literal("Круг приземления: " + (CosmeticSelection.jumpCircle ? "ВКЛ" : "ВЫКЛ"));
    }

    private static Component jumpColorLabel() {
        return Component.literal("Цвет круга приземления: " + CosmeticSelection.jumpCircleColor.label);
    }

    private static Component auraColorLabel() {
        return Component.literal("Цвет ауры: " + CosmeticSelection.auraColor.label);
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
            case NONE -> "Нет";
            case STRAW_HAT -> "Соломенная шляпа";
            case ROYAL_CROWN -> "Королевская корона";
            case DEVIL_HORNS -> "Рога дьявола";
        });
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;
        int right = left + PANEL_WIDTH;
        int sideCenter = left + 350;

        graphics.fill(left - 2, top - 2, right + 2, top + PANEL_HEIGHT + 2, 0xC0101420);
        graphics.fill(left, top, right, top + PANEL_HEIGHT, 0xF01B2232);
        graphics.fill(left + 2, top + 2, right - 2, top + 46, 0xFF293750);
        graphics.outline(left, top, PANEL_WIDTH, PANEL_HEIGHT, 0xFF83CFFF);
        graphics.centeredText(this.font, Component.literal("VISUAL COSMETICS"), this.width / 2,
                top + 12, 0xFFFFFFFF);
        graphics.centeredText(this.font, Component.literal("ГАРДЕРОБ ПЕРСОНАЖА"), this.width / 2,
                top + 29, 0xFFBBD7F5);

        graphics.fill(left + 12, top + 48, left + 266, top + 260, 0x503B4D68);
        graphics.centeredText(this.font, Component.literal("КОСМЕТИКА"), left + 139,
                top + 50, 0xFF8CDBFF);

        graphics.fill(left + 274, top + 48, right - 12, top + 260, 0x503B4D68);
        graphics.centeredText(this.font, Component.literal("ОБНОВЛЕНИЕ"), sideCenter,
                top + 90, 0xFF8CDBFF);
        String updateStatus = CosmeticUpdater.status();
        graphics.centeredText(this.font, Component.literal(updateStatus), sideCenter,
                top + 166, 0xFFE0E8F5);
        graphics.centeredText(this.font, Component.literal("Кнопки управления"), sideCenter,
                top + 218, 0xFFBBD7F5);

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
