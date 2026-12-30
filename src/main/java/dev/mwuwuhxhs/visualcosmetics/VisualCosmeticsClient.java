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

            if (client.player == null || client.level == null
                    || client.options.getCameraType() == CameraType.FIRST_PERSON
                    || CosmeticSelection.wings == CosmeticSelection.Wings.NONE) return;

            // A small cluster rather than one isolated particle every few ticks.
            if (client.player.tickCount % 2 == 0) {
                var player = client.player;
                double yaw = Math.toRadians(player.getYRot());
                double backX = Math.sin(yaw);
                double backZ = -Math.cos(yaw);
                double sideX = Math.cos(yaw);
                double sideZ = Math.sin(yaw);
                for (int i = 0; i < 3; i++) {
                    double side = (i - 1) * 0.22;
                    double lift = 0.92 + i * 0.16;
                    double x = player.getX() + backX * 0.38 + sideX * side;
                    double z = player.getZ() + backZ * 0.38 + sideZ * side;
                    client.level.addParticle(ParticleTypes.END_ROD,
                            x, player.getY() + lift, z,
                            backX * 0.008, 0.012 + i * 0.002, backZ * 0.008);
                }
            }
        });
    }
}
