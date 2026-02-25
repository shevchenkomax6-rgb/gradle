package com.turbomod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundEvent;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class TurboModClient implements ClientModInitializer {

    // Turbo state (client-side)
    public static boolean isSpinning = false;
    public static float turboMultiplier = 1.0f;
    public static long lastSecondTime = 0;
    public static float shakeAmount = 0f;

    @Override
    public void onInitializeClient() {
        System.out.println("[TurboMod] Client initialized!");
    }
}
