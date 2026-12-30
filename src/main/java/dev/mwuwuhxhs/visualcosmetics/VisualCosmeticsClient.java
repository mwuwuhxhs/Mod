package dev.mwuwuhxhs.visualcosmetics;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.core.particles.DustParticleOptions;

public final class VisualCosmeticsClient implements ClientModInitializer {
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

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (OPEN_WARDROBE.consumeClick()) {
                if (client.screen == null) client.setScreen(new WardrobeScreen());
            }

            var player = client.player;
            if (player == null || client.level == null) {
                wasOnGround = true;
                jumpStarted = false;
                return;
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
