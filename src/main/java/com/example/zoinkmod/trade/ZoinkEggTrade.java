package com.example.zoinkmod.trade;

import java.util.Optional;

import com.example.zoinkmod.registry.ModItems;

import org.jspecify.annotations.Nullable;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerTrades;
import net.minecraft.world.entity.npc.villager.VillagerType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;

/**
 * Мясник из пустынной деревни продаёт «Правое яйцо Зоинка» за 67 изумрудов.
 * В стопку помещается 64, поэтому цена разбита на два слота: 64 + 3.
 * У мясников из других деревень вместо яйца обычная покупка угля, чтобы их торговля не оскудела.
 */
public class ZoinkEggTrade implements VillagerTrades.ItemListing {
	@Override
	public @Nullable MerchantOffer getOffer(ServerLevel level, Entity trader, RandomSource random) {
		if (trader instanceof Villager villager && villager.getVillagerData().type().is(VillagerType.DESERT)) {
			return new MerchantOffer(
					new ItemCost(Items.EMERALD, 64),
					Optional.of(new ItemCost(Items.EMERALD, 3)),
					new ItemStack(ModItems.ZOINK_EGG),
					2, 15, 0.0F);
		}
		return new MerchantOffer(new ItemCost(Items.COAL, 15), new ItemStack(Items.EMERALD), 16, 2, 0.05F);
	}
}
