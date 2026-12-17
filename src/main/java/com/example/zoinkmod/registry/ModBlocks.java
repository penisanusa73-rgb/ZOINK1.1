package com.example.zoinkmod.registry;

import com.example.zoinkmod.ZoinkMod;
import com.example.zoinkmod.block.ZoinkEggBlock;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class ModBlocks {
	public static final ResourceKey<Block> ZOINK_EGG_KEY = ResourceKey.create(Registries.BLOCK, ZoinkMod.id("zoink_egg"));

	public static final Block ZOINK_EGG = Registry.register(
			BuiltInRegistries.BLOCK,
			ZOINK_EGG_KEY,
			new ZoinkEggBlock(BlockBehaviour.Properties.of()
					.setId(ZOINK_EGG_KEY)
					.mapColor(MapColor.COLOR_CYAN)
					.strength(0.5F)
					.sound(SoundType.GLASS)
					.noOcclusion()));

	private ModBlocks() {
	}

	public static void init() {
	}
}
