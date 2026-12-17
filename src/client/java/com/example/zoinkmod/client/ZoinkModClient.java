package com.example.zoinkmod.client;

import com.example.zoinkmod.registry.ModEntities;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class ZoinkModClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		EntityModelLayerRegistry.registerModelLayer(ZoinkModel.LAYER, ZoinkModel::createBodyLayer);
		EntityRendererRegistry.register(ModEntities.ZOINK, ZoinkRenderer::new);
	}
}
