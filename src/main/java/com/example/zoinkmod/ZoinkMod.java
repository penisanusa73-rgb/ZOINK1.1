package com.example.zoinkmod;

import com.example.zoinkmod.entity.ZoinkEntity;
import com.example.zoinkmod.registry.ModBlocks;
import com.example.zoinkmod.registry.ModEntities;
import com.example.zoinkmod.registry.ModItems;
import com.example.zoinkmod.trade.ZoinkEggTrade;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.CreativeModeTabs;

public class ZoinkMod implements ModInitializer {
	public static final String MOD_ID = "zoinkmod";

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		ModBlocks.init();
		ModItems.init();
		ModEntities.init();

		FabricDefaultAttributeRegistry.register(ModEntities.ZOINK, ZoinkEntity.createAttributes());

		// Мясник в пустынной деревне: «Правое яйцо Зоинка» за 67 изумрудов.
		// Предложение попадает в общий набор сделок мясника, поэтому видно оно не у каждого.
		TradeOfferHelper.registerVillagerOffers(VillagerProfession.BUTCHER, 1, factories -> factories.add(new ZoinkEggTrade()));
		TradeOfferHelper.registerVillagerOffers(VillagerProfession.BUTCHER, 2, factories -> factories.add(new ZoinkEggTrade()));

		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS).register(entries -> {
			entries.accept(ModItems.ZOINK_EGG);
			entries.accept(ModItems.FURRY_HEAD);
			entries.accept(ModItems.FURRY_PAWS);
			entries.accept(ModItems.CAT_EAR_HEADPHONES);
		});
	}
}
