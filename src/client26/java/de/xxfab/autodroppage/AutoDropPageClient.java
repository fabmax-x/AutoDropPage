package de.xxfab.autodroppage;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.ContainerInput;
import java.util.Locale;

public final class AutoDropPageClient implements ClientModInitializer {
    private boolean enabled = true;
    private int cooldown;
    private boolean announced;

    @Override public void onInitializeClient() {
        KeyMapping toggle = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.autodroppage.toggle", InputConstants.Type.KEYBOARD, InputConstants.KEY_P,
                KeyMapping.Category.register(Identifier.fromNamespaceAndPath("autodroppage", "general"))));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggle.consumeClick()) {
                enabled = !enabled;
                cooldown = 0;
                announced = false;
                if (client.player != null) {
                    client.player.sendOverlayMessage(Component.literal("[AutoDropPage] " + (enabled ? "ON" : "OFF")));
                }
            }
            if (!enabled) return;
            if (!(client.gui.screen() instanceof AbstractContainerScreen<?> screen)
                    || client.player == null || client.gameMode == null
                    || !screen.getTitle().getString().toLowerCase(Locale.ROOT).contains("spawner storage")) {
                cooldown = 0;
                announced = false;
                return;
            }
            if (cooldown-- <= 0) {
                cooldown = 1;
                client.gameMode.handleContainerInput(screen.getMenu().containerId, 49, 0,
                        ContainerInput.PICKUP, client.player);
                if (!announced) {
                    client.player.sendOverlayMessage(Component.literal("[AutoDropPage] Reihe 6 / Slot 5 wird geklickt"));
                    announced = true;
                }
            }
        });
    }
}
