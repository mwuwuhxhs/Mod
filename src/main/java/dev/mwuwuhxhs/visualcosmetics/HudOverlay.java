package dev.mwuwuhxhs.visualcosmetics;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class HudOverlay {
    private static boolean editing;
    private static boolean wasMouseDown;
    private static int dragging = -1;
    private static double dragOffsetX, dragOffsetY;
    private static final int PANEL_WIDTH = 190;
    private static final int PANEL_HEIGHT = 18;

    private HudOverlay() {}

    public static void toggleEditing() { editing = !editing; dragging = -1; }

    public static void register() {
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("visualcosmetics", "overlay"),
                HudOverlay::render);
    }

    private static void render(GuiGraphicsExtractor graphics, DeltaTracker tickCounter) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.options.hideGui) return;
        String cosmetics = currentCosmetics();
        drawPanel(graphics, client, "Visual Cosmetics", CosmeticSelection.hudTitleX,
                CosmeticSelection.hudTitleY, 0, editing);
        drawPanel(graphics, client, cosmetics, CosmeticSelection.hudCosmeticsX,
                CosmeticSelection.hudCosmeticsY, 1, editing);
        if (editing) {
            graphics.text(client.font, Component.literal("F8 — выход из настройки HUD"),
                    8, client.getWindow().getGuiScaledHeight() - 18, 0xFFE7F4FF);
        }
    }

    private static void drawPanel(GuiGraphicsExtractor graphics, Minecraft client, String text,
                                  int x, int y, int id, boolean edit) {
        int width = Math.max(PANEL_WIDTH, client.font.width(text) + 12);
        graphics.fill(x, y, x + width, y + PANEL_HEIGHT, 0xB8141D2B);
        graphics.fill(x, y, x + 2, y + PANEL_HEIGHT, 0xFF73DFFF);
        if (edit) graphics.outline(x, y, width, PANEL_HEIGHT, 0xFFB5EFFF);
        graphics.text(client.font, Component.literal(text), x + 7, y + 5, 0xFFF2F8FF);
    }

    public static void tick(Minecraft client) {
        if (client.player == null || client.screen != null) {
            wasMouseDown = false;
            dragging = -1;
            return;
        }
        long window = client.getWindow().handle();
        boolean mouseDown = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        double[] cursorX = new double[1], cursorY = new double[1];
        GLFW.glfwGetCursorPos(window, cursorX, cursorY);
        double scaleX = (double) client.getWindow().getGuiScaledWidth() / client.getWindow().getScreenWidth();
        double scaleY = (double) client.getWindow().getGuiScaledHeight() / client.getWindow().getScreenHeight();
        double mx = cursorX[0] * scaleX, my = cursorY[0] * scaleY;

        if (editing && mouseDown && !wasMouseDown) {
            if (inside(mx, my, CosmeticSelection.hudTitleX, CosmeticSelection.hudTitleY)) {
                dragging = 0;
                dragOffsetX = mx - CosmeticSelection.hudTitleX;
                dragOffsetY = my - CosmeticSelection.hudTitleY;
            } else if (inside(mx, my, CosmeticSelection.hudCosmeticsX, CosmeticSelection.hudCosmeticsY)) {
                dragging = 1;
                dragOffsetX = mx - CosmeticSelection.hudCosmeticsX;
                dragOffsetY = my - CosmeticSelection.hudCosmeticsY;
            }
        }
        if (editing && mouseDown && dragging >= 0) {
            int x = Math.max(0, Math.min(client.getWindow().getGuiScaledWidth() - PANEL_WIDTH, (int)(mx - dragOffsetX)));
            int y = Math.max(0, Math.min(client.getWindow().getGuiScaledHeight() - PANEL_HEIGHT, (int)(my - dragOffsetY)));
            if (dragging == 0) { CosmeticSelection.hudTitleX = x; CosmeticSelection.hudTitleY = y; }
            else { CosmeticSelection.hudCosmeticsX = x; CosmeticSelection.hudCosmeticsY = y; }
        }
        if (wasMouseDown && !mouseDown && dragging >= 0) {
            CosmeticSelection.save();
            dragging = -1;
        }
        wasMouseDown = mouseDown;
    }

    private static boolean inside(double x, double y, int px, int py) {
        return x >= px && x <= px + PANEL_WIDTH && y >= py && y <= py + PANEL_HEIGHT;
    }

    private static String currentCosmetics() {
        StringBuilder result = new StringBuilder("Косметика: ");
        boolean any = false;
        if (CosmeticSelection.cape != CosmeticSelection.Cape.NONE) { result.append("Плащ "); any = true; }
        if (CosmeticSelection.wings != CosmeticSelection.Wings.NONE) { result.append("Крылья "); any = true; }
        if (CosmeticSelection.headwear != CosmeticSelection.Headwear.NONE) {
            result.append(switch (CosmeticSelection.headwear) {
                case STRAW_HAT -> "Соломенная шляпа ";
                case ROYAL_CROWN -> "Корона ";
                case DEVIL_HORNS -> "Рога ";
                default -> "";
            });
            any = true;
        }
        if (CosmeticSelection.mask != CosmeticSelection.Mask.NONE) { result.append("Маска "); any = true; }
        if (CosmeticSelection.aura) { result.append("Аура "); any = true; }
        if (CosmeticSelection.jumpCircle) { result.append("Круг прыжка "); any = true; }
        return any ? result.toString().trim() : "Косметика: не выбрана";
    }
}
