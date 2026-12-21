package de.xxfab.autodroppage;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import de.xxfab.autodroppage.mixin.ContainerScreenAccessor;

import java.util.Locale;

public final class AutoDropPageClient implements ClientModInitializer {
    private static boolean enabled = true;
    private static int cooldown;
    private static boolean clickNoticeSent;

    @Override public void onInitializeClient() {
        KeyMapping toggle = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.autodroppage.toggle", InputConstants.Type.KEYSYM, InputConstants.KEY_P,
                KeyMapping.Category.register(Identifier.fromNamespaceAndPath("autodroppage", "general"))));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggle.consumeClick()) toggleFromScreen(client);
            if (!enabled) return;
            if (client.screen instanceof AbstractContainerScreen<?> screen && isStorageMenu(screen)) {
                if (cooldown-- <= 0) {
                    cooldown = 2;
                    clickDropButton(client, screen);
                }
            } else {
                cooldown = 0;
                clickNoticeSent = false;
            }
        });
    }

    public static boolean isEnabled() { return enabled; }

    public static void toggleFromScreen(Minecraft client) {
        enabled = !enabled;
        cooldown = 0;
        clickNoticeSent = false;
        if (client.player != null) {
            client.player.displayClientMessage(Component.literal("[AutoDropPage] Auto Drop Page: " + (enabled ? "ON" : "OFF")), true);
        }
    }

    public static boolean isStorageMenu(AbstractContainerScreen<?> screen) {
        return screen.getTitle().getString().toLowerCase(Locale.ROOT).contains("spawner storage");
    }

    private static void clickDropButton(Minecraft client, AbstractContainerScreen<?> screen) {
        if (client.player == null || client.gameMode == null || screen.getMenu().slots.size() <= 49) return;
        // Row 6, slot 5 (one-based) is container slot 49 when the menu has six rows.
        Slot menuSlot = screen.getMenu().slots.get(49);
        String itemName = menuSlot.hasItem() ? menuSlot.getItem().getHoverName().getString() : "leer";
        if (menuSlot.container != client.player.getInventory()) {
            client.gameMode.handleInventoryMouseClick(screen.getMenu().containerId, menuSlot.index, 0,
                    ClickType.PICKUP, client.player);
        } else {
            // Some server menus draw row six as a GUI button instead of a real slot.
            Slot lastContentSlot = screen.getMenu().slots.get(44);
            ContainerScreenAccessor position = (ContainerScreenAccessor) screen;
            double x = position.autodrop$getLeftPos() + lastContentSlot.x - 4 * 18 + 8;
            double y = position.autodrop$getTopPos() + lastContentSlot.y + 18 + 8;
            screen.mouseClicked(new MouseButtonEvent(x, y, new MouseButtonInfo(0, 0)), false);
        }
        if (!clickNoticeSent) {
            client.player.displayClientMessage(Component.literal("[AutoDropPage] Klicke Reihe 6/Slot 5: "
                    + itemName + " | Menü-Slots=" + screen.getMenu().slots.size()
                    + " | direkter Slot=" + (menuSlot.container != client.player.getInventory())), false);
            clickNoticeSent = true;
        }
    }
}
