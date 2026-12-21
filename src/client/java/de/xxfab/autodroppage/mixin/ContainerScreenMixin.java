package de.xxfab.autodroppage.mixin;

import de.xxfab.autodroppage.AutoDropPageClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerScreen.class)
public abstract class ContainerScreenMixin {
    @Shadow protected int leftPos;
    @Shadow protected int imageWidth;
    @Shadow protected int topPos;

    @Inject(method = "render", at = @At("TAIL"))
    private void autodrop$renderToggle(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        int x = leftPos + imageWidth + 4;
        int y = topPos + 8;
        graphics.fill(x, y, x + 82, y + 20, 0xFF202020);
        graphics.fill(x + 1, y + 1, x + 81, y + 19, AutoDropPageClient.isEnabled() ? 0xFF287A35 : 0xFF8A3030);
        graphics.drawCenteredString(Minecraft.getInstance().font,
                Component.literal(AutoDropPageClient.isEnabled() ? "DROP: ON" : "DROP: OFF"),
                x + 41, y + 6, 0xFFFFFFFF);
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void autodrop$clickToggle(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
        if (event.button() != 0) return;
        int x = leftPos + imageWidth + 4;
        int y = topPos + 8;
        if (event.x() >= x && event.x() < x + 82 && event.y() >= y && event.y() < y + 20) {
            AutoDropPageClient.toggleFromScreen(Minecraft.getInstance());
            cir.setReturnValue(true);
        }
    }
}
