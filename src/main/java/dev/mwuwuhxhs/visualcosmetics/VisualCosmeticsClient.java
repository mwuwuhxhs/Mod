package dev.mwuwuhxhs.visualcosmetics;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import java.lang.reflect.Method;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.core.particles.DustParticleOptions;

public final class VisualCosmeticsClient implements ClientModInitializer {
    private Button mainMenuUpdateButton;
    private Button resourcePackUpdateButton;
    private Button modStatusButton;
    private Button packStatusButton;
    private boolean wasOnGround = true;
    private boolean jumpStarted = false;
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("visualcosmetics", "main")
    );

    private static final KeyMapping OPEN_WARDROBE = KeyMappingHelper.registerKeyMapping(
            new KeyMapping("key.visualcosmetics.open_wardrobe", InputConstants.Type.KEYSYM,
                    InputConstants.KEY_O, CATEGORY)
    );

    @Override
    public void onInitializeClient() {
        CosmeticSelection.load();
        CosmeticRenderLayer.register();

        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof TitleScreen) {
                int updateX = screen.width - 248;
                mainMenuUpdateButton = addWidget(screen, Button.builder(
                        Component.literal(CosmeticUpdater.actionLabel()), button -> {
                            if (CosmeticUpdater.actionLabel().equals("Download update")) {
                                CosmeticUpdater.installLatest();
                            } else {
                                CosmeticUpdater.checkForUpdates();
                            }
                            button.setMessage(Component.literal(CosmeticUpdater.actionLabel()));
                        }).bounds(updateX, 8, 240, 20).build());
                resourcePackUpdateButton = addWidget(screen, Button.builder(
                        Component.literal(ResourcePackUpdater.actionLabel()), button -> {
                            if (ResourcePackUpdater.actionLabel().equals("Скачать Vanilla Touch")) {
                                ResourcePackUpdater.installLatest();
                            } else {
                                ResourcePackUpdater.checkForUpdates();
                            }
                            button.setMessage(Component.literal(ResourcePackUpdater.actionLabel()));
                        }).bounds(updateX, 32, 240, 20).build());
                modStatusButton = addWidget(screen, Button.builder(Component.literal(CosmeticUpdater.status()), button -> {}).bounds(updateX, 56, 240, 20).build());
                packStatusButton = addWidget(screen, Button.builder(Component.literal(ResourcePackUpdater.status()), button -> {}).bounds(updateX, 80, 240, 20).build());
                modStatusButton.active = false;
                packStatusButton.active = false;
            } else {
                mainMenuUpdateButton = null;
                resourcePackUpdateButton = null;
                modStatusButton = null;
                packStatusButton = null;
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.screen instanceof TitleScreen && mainMenuUpdateButton != null) {
                mainMenuUpdateButton.setMessage(Component.literal(CosmeticUpdater.actionLabel()));
                if (modStatusButton != null) modStatusButton.setMessage(Component.literal(CosmeticUpdater.status()));
                if (packStatusButton != null) packStatusButton.setMessage(Component.literal(ResourcePackUpdater.status()));
                mainMenuUpdateButton.active = !CosmeticUpdater.actionLabel().equals("Checking...")
                        && !CosmeticUpdater.actionLabel().equals("Downloading...");
                if (resourcePackUpdateButton != null) {
                    resourcePackUpdateButton.setMessage(Component.literal(ResourcePackUpdater.actionLabel()));
                    resourcePackUpdateButton.active = !ResourcePackUpdater.actionLabel().equals("Проверка Vanilla Touch...")
                            && !ResourcePackUpdater.actionLabel().equals("Загрузка Vanilla Touch...");
                }
            }
            while (OPEN_WARDROBE.consumeClick()) {
                if (client.screen == null) client.setScreen(new WardrobeScreen());
            }

            var player = client.player;
            if (player == null || client.level == null) {
                wasOnGround = true;
                jumpStarted = false;
                return;
            }

            if (CosmeticSelection.aura) {
                spawnAura(client, player.getX(), player.getY(), player.getZ(),
                        client.level.getGameTime());
            }

            boolean onGround = player.onGround();
            if (!onGround && wasOnGround && player.getDeltaMovement().y > 0.0) {
                jumpStarted = true;
            }
            if (onGround && !wasOnGround && jumpStarted && CosmeticSelection.jumpCircle) {
                spawnJumpCircle(client, player.getX(), player.getY() + 0.025, player.getZ());
            }
            if (onGround) jumpStarted = false;
            wasOnGround = onGround;
        });
    }

    @SuppressWarnings("unchecked")
    private static <T extends GuiEventListener> T addWidget(Screen screen, T widget) {
        try {
            for (Method method : Screen.class.getDeclaredMethods()) {
                if (method.getName().equals("addRenderableWidget")
                        && method.getParameterCount() == 1
                        && method.getParameterTypes()[0].isAssignableFrom(widget.getClass())) {
                    method.setAccessible(true);
                    return (T) method.invoke(screen, widget);
                }
            }
            throw new NoSuchMethodException("Screen.addRenderableWidget");
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Could not add Visual Cosmetics menu button", e);
        }
    }

    private static void spawnAura(net.minecraft.client.Minecraft client,
                                  double x, double y, double z, long tick) {
        var level = client.level;
        if (level == null) return;

        DustParticleOptions cyan = new DustParticleOptions(0x55DDFB, 0.82F);
        DustParticleOptions pale = new DustParticleOptions(0xDCEBFF, 0.62F);
        for (int i = 0; i < 3; i++) {
            double angle = tick * 0.105 + i * (Math.PI * 2.0 / 3.0);
            double radius = 0.68 + 0.06 * Math.sin(tick * 0.08 + i);
            double px = x + Math.cos(angle) * radius;
            double pz = z + Math.sin(angle) * radius;
            double py = y + 0.25 + i * 0.48 + 0.12 * Math.sin(tick * 0.12 + i * 1.7);
            double tangentX = -Math.sin(angle) * 0.018;
            double tangentZ = Math.cos(angle) * 0.018;
            level.addParticle(i == 1 ? pale : cyan, px, py, pz,
                    tangentX, 0.012, tangentZ);
        }
    }

    private static void spawnJumpCircle(net.minecraft.client.Minecraft client, double x, double y, double z) {
        var level = client.level;
        if (level == null) return;

        DustParticleOptions dust = new DustParticleOptions(0xDCEBFF, 1.05F);
        int points = 80;
        for (int i = 0; i < points; i++) {
            double angle = (Math.PI * 2.0 * i) / points;
            double dx = Math.cos(angle);
            double dz = Math.sin(angle);
            double startRadius = 0.42;
            level.addParticle(dust, x + dx * startRadius, y, z + dz * startRadius,
                    dx * 0.145, 0.012, dz * 0.145);
        }
    }
}
