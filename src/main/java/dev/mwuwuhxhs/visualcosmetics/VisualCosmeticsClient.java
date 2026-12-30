package dev.mwuwuhxhs.visualcosmetics;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;

public final class VisualCosmeticsClient implements ClientModInitializer {
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("visualcosmetics", "main")
    );

    private static final KeyMapping OPEN_WARDROBE = KeyMappingHelper.registerKeyMapping(
            new KeyMapping(
                    "key.visualcosmetics.open_wardrobe",
                    InputConstants.Type.KEYSYM,
                    InputConstants.KEY_O,
                    CATEGORY
            )
    );

    @Override
    public void onInitializeClient() {
        CosmeticSelection.load();
        CosmeticRenderLayer.register();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (OPEN_WARDROBE.consumeClick()) {
                if (client.screen == null) {
                    client.setScreen(new WardrobeScreen());
                }
            }

            // Keep cosmetic particles out of first-person view.
            if (client.player != null && client.level != null
                    && client.options.getCameraType() != CameraType.FIRST_PERSON
                    && CosmeticSelection.wings != CosmeticSelection.Wings.NONE
                    && client.player.tickCount % 4 == 0) {
                var player = client.player;
                double back = player.getYRot() * (Math.PI / 180.0);
                double x = player.getX() + Math.sin(back) * 0.28;
                double z = player.getZ() - Math.cos(back) * 0.28;
                client.level.addParticle(ParticleTypes.END_ROD,
                        x, player.getY() + 1.15, z,
                        0.0, 0.012, 0.0);
            }
        });
    }
}
