package com.turbomod;

import com.turbomod.item.TurbochargerItem;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class TurboMod implements ModInitializer {

    public static final String MOD_ID = "turbomod";

    public static final TurbochargerItem TURBOCHARGER = new TurbochargerItem(
        new FabricItemSettings().maxCount(1)
    );

    @Override
    public void onInitialize() {
        Registry.register(Registries.ITEM, new Identifier(MOD_ID, "turbocharger"), TURBOCHARGER);
        System.out.println("[TurboMod] Turbocharger loaded!");
    }
}
