package com.example.zoinkmod.registry;

import com.example.zoinkmod.ZoinkMod;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;

/** Три части фурри-костюма и яйцо. Вся логика костюма в самом Зоинке. */
public final class ModItems {
	public static final Item FURRY_HEAD = register("furry_head");
	public static final Item FURRY_PAWS = register("furry_paws");
	public static final Item CAT_EAR_HEADPHONES = register("cat_ear_headphones");
	public static final Item ZOINK_EGG = registerEgg();

	private ModItems() {
	}

	private static Item register(String name) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, ZoinkMod.id(name));
		return Registry.register(BuiltInRegistries.ITEM, key, new Item(new Item.Properties().setId(key).stacksTo(1)));
	}

	private static Item registerEgg() {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, ZoinkMod.id("zoink_egg"));
		return Registry.register(BuiltInRegistries.ITEM, key, new BlockItem(ModBlocks.ZOINK_EGG, new Item.Properties().setId(key).stacksTo(16)));
	}

	public static void init() {
	}
}
