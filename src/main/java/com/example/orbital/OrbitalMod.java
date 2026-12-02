package com.example.orbital;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

public class OrbitalMod implements ModInitializer {
    public static final String MOD_ID = "orbitalweapons";

    public static final ResourceLocation RADIO_ID = ResourceLocation.fromNamespaceAndPath(MOD_ID, "orbital_radio");
    public static final ResourceKey<Item> RADIO_KEY = ResourceKey.create(Registries.ITEM, RADIO_ID);

    public static final Item ORBITAL_RADIO = Registry.register(
            BuiltInRegistries.ITEM,
            RADIO_KEY,
            new RadioItem(new Item.Properties().setId(RADIO_KEY).stacksTo(1))
    );

    @Override
    public void onInitialize() {
        Network.register();

        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(entries -> {
            entries.accept(ORBITAL_RADIO);
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            Scheduler.serverTick(server.overworld());
        });
    }
}
