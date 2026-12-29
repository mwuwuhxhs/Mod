package dev.mwuwuhxhs.visualcosmetics;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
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

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (OPEN_WARDROBE.consumeClick()) {
                if (client.screen == null) {
                    client.setScreen(new WardrobeScreen());
                }
            }
        });
    }
}
