package com.example.tubboats;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.dispenser.BoatDispenseItemBehavior;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.item.BoatItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.DispenserBlock;

public class TubBoats implements ModInitializer {
    public static final String MOD_ID = "tubboats";
    public static final Map<String, EntityType<Boat>> TUBS = new LinkedHashMap<>();

    @Override
    public void onInitialize() {
        for (String color : new String[] {"blue", "red", "yellow", "green"}) {
            register(color + "_tub");
        }
    }

    private static void register(String name) {
        Identifier id = Identifier.fromNamespaceAndPath(MOD_ID, name);
        ResourceKey<EntityType<?>> entityKey = ResourceKey.create(Registries.ENTITY_TYPE, id);
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id);
        AtomicReference<Item> drop = new AtomicReference<>(Items.AIR);

        EntityType.EntityFactory<Boat> factory = (type, level) -> new Boat(type, level, drop::get);
        EntityType<Boat> entity = Registry.register(BuiltInRegistries.ENTITY_TYPE, entityKey,
                EntityType.Builder.of(factory, MobCategory.MISC)
                        .noLootTable()
                        .sized(1.375f, 0.5625f)
                        .eyeHeight(0.5625f)
                        .clientTrackingRange(10)
                        .build(entityKey));
        BoatItem item = Registry.register(BuiltInRegistries.ITEM, itemKey,
                new BoatItem(entity, new Item.Properties().stacksTo(1).setId(itemKey)));
        drop.set(item);

        DispenserBlock.registerBehavior(item, new BoatDispenseItemBehavior(entity));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
                .register(entries -> entries.accept(item));
        TUBS.put(name, entity);
    }
}
