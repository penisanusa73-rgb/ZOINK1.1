package com.example.zoinkmod.registry;

import com.example.zoinkmod.ZoinkMod;
import com.example.zoinkmod.entity.ZoinkEntity;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class ModEntities {
	public static final ResourceKey<EntityType<?>> ZOINK_KEY = ResourceKey.create(Registries.ENTITY_TYPE, ZoinkMod.id("zoink"));

	/** Хитбокс 1,75 x 1,75: голубая рамка. Белый куб (1 блок) парит внутри неё. */
	public static final EntityType<ZoinkEntity> ZOINK = Registry.register(
			BuiltInRegistries.ENTITY_TYPE,
			ZOINK_KEY,
			EntityType.Builder.<ZoinkEntity>of(ZoinkEntity::new, MobCategory.CREATURE)
					.sized(1.75F, 1.75F)
					.clientTrackingRange(8)
					.build(ZOINK_KEY));

	private ModEntities() {
	}

	public static void init() {
	}
}
