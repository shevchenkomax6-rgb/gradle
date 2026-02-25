package com.turbomod.mixin;

import com.turbomod.item.TurbochargerItem;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class InGameHudMixin {

    @Inject(at = @At("TAIL"), method = "render")
    private void renderTurboHud(MatrixStack matrices, float tickDelta, CallbackInfo ci) {
        if (!TurbochargerItem.isActive()) return;

        net.minecraft.client.MinecraftClient client = net.minecraft.client.MinecraftClient.getInstance();
        if (client.player == null) return;

        float mult = TurbochargerItem.getMultiplier();
        String text = String.format("§cТурбо: §e%.1fx", mult);

        // Draw turbo indicator top-center
        int screenWidth = client.getWindow().getScaledWidth();
        client.textRenderer.drawWithShadow(matrices, text,
            screenWidth / 2f - client.textRenderer.getWidth(text) / 2f,
            10, 0xFFFFFF);

        // Draw boost bar
        int barWidth = 100;
        int barX = screenWidth / 2 - barWidth / 2;
        int barY = 22;
        float fillPercent = (mult - 1.0f) / 1.0f; // 0..1 (multiplier 1..2)

        // Background
        net.minecraft.client.gui.DrawableHelper.fill(matrices, barX, barY, barX + barWidth, barY + 6, 0x88000000);
        // Fill
        int fillColor = mult >= 1.9f ? 0xFFFF3300 : (mult >= 1.5f ? 0xFFFFAA00 : 0xFF00FF44);
        net.minecraft.client.gui.DrawableHelper.fill(matrices, barX, barY, barX + (int)(barWidth * fillPercent), barY + 6, fillColor);
    }
}
