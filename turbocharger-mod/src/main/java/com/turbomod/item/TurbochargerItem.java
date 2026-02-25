package com.turbomod.item;

import com.turbomod.TurboMod;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class TurbochargerItem extends Item {

    // These are tracked per-player on client side
    private static boolean active = false;
    private static float multiplier = 1.0f;
    private static long lastTickSecond = 0;
    private static int tickCounter = 0;
    private static float shakeOffset = 0f;
    private static boolean wasMoving = false;

    private static final float MAX_MULTIPLIER = 2.0f;
    private static final float MULTIPLIER_STEP = 0.1f;

    public TurbochargerItem(Settings settings) {
        super(settings);
        // Register client tick event for all turbo logic
        registerClientTick();
    }

    @Environment(EnvType.CLIENT)
    private void registerClientTick() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.world == null) return;
            PlayerEntity player = client.player;

            // Check if holding turbocharger and right mouse is pressed
            ItemStack mainHand = player.getMainHandStack();
            ItemStack offHand = player.getOffHandStack();
            boolean holdingTurbo = mainHand.getItem() instanceof TurbochargerItem
                || offHand.getItem() instanceof TurbochargerItem;

            boolean rightMouseHeld = client.options.useKey.isPressed();

            if (holdingTurbo && rightMouseHeld) {
                if (!active) {
                    active = true;
                    multiplier = 1.0f;
                    tickCounter = 0;
                }

                // Check if player is moving (exclude jumping — only horizontal movement)
                boolean moving = Math.abs(player.getVelocity().x) > 0.01
                        || Math.abs(player.getVelocity().z) > 0.01;

                if (moving) {
                    wasMoving = true;
                    tickCounter++;

                    // Every 20 ticks (1 second) increase multiplier
                    if (tickCounter >= 20) {
                        tickCounter = 0;
                        if (multiplier < MAX_MULTIPLIER) {
                            multiplier = Math.min(multiplier + MULTIPLIER_STEP, MAX_MULTIPLIER);
                        }
                    }

                    // Apply speed effect
                    int speedLevel = (int)((multiplier - 1.0f) * 10); // 0..10
                    player.addStatusEffect(new StatusEffectInstance(
                        StatusEffects.SPEED,
                        5,  // very short duration, refreshed each tick
                        speedLevel,
                        false,
                        false,
                        false
                    ));

                    // Play whistle sound with volume based on multiplier
                    if (client.world.getTime() % 8 == 0) {
                        float volume = 0.3f * multiplier;
                        float pitch = 0.5f + (multiplier - 1.0f) * 1.5f;
                        client.world.playSound(
                            player,
                            player.getBlockPos(),
                            SoundEvents.ENTITY_MINECART_RIDING,
                            SoundCategory.PLAYERS,
                            volume,
                            pitch
                        );
                    }

                    // Screen shake: apply camera tilt via shake
                    float shakeMagnitude = 0.5f * multiplier;
                    shakeOffset = (float)(Math.sin(client.world.getTime() * 0.8f) * shakeMagnitude);

                    // Apply screen shake by modifying the camera yaw slightly each tick
                    if (client.gameRenderer != null) {
                        float shakeStrength = shakeMagnitude * 0.4f;
                        player.setYaw(player.getYaw() + (float)(Math.random() - 0.5f) * shakeStrength);
                        player.setPitch(player.getPitch() + (float)(Math.random() - 0.5f) * shakeStrength * 0.3f);
                    }

                } else {
                    // Player stopped (not jumping = velocity.y could be non-zero but x/z near 0)
                    // Reset everything
                    if (wasMoving) {
                        resetTurbo(player);
                        wasMoving = false;
                    }
                }

            } else {
                // Not holding or not pressing RMB
                if (active) {
                    resetTurbo(player);
                }
                active = false;
            }
        });
    }

    private void resetTurbo(PlayerEntity player) {
        multiplier = 1.0f;
        tickCounter = 0;
        shakeOffset = 0f;
        active = false;
        // Remove speed effect
        player.removeStatusEffect(StatusEffects.SPEED);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        // Return success to trigger use animation, actual logic is in tick
        return TypedActionResult.success(user.getStackInHand(hand));
    }

    @Override
    public boolean isUsedOnRelease(ItemStack stack) {
        return false;
    }

    @Override
    public int getMaxUseTime(ItemStack stack) {
        return 72000; // allow holding indefinitely
    }

    // Expose multiplier for rendering info
    public static float getMultiplier() {
        return multiplier;
    }

    public static boolean isActive() {
        return active;
    }
}
