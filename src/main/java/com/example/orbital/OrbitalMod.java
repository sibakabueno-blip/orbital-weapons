package com.example.orbital;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class OrbitalMod implements ModInitializer {
    public static final String MOD_ID = "orbitalweapons";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final RegistryKey<Item> RADIO_KEY = RegistryKey.of(
        RegistryKeys.ITEM,
        Identifier.of(MOD_ID, "orbital_radio")
    );

    public static final Item ORBITAL_RADIO = Registry.register(
        Registries.ITEM,
        RADIO_KEY,
        new RadioItem(new Item.Settings().registryKey(RADIO_KEY).maxCount(1))
    );

    public static final RegistryKey<ItemGroup> ITEM_GROUP = RegistryKey.of(
        RegistryKeys.ITEM_GROUP,
        Identifier.of(MOD_ID, "group")
    );

    @Override
    public void onInitialize() {
        LOGGER.info("Initializing Orbital Weapons Mod for Minecraft 1.21.4 Fabric");

        Registry.register(Registries.ITEM_GROUP, ITEM_GROUP, FabricItemGroup.builder()
            .icon(() -> new ItemStack(ORBITAL_RADIO))
            .displayName(Text.translatable("itemGroup.orbitalweapons.group"))
            .entries((displayContext, entries) -> entries.add(ORBITAL_RADIO))
            .build());

        Network.register();
        ServerTickEvents.END_SERVER_TICK.register(Scheduler::tick);
    }
}
