package com.example.zoinkmod.client;

import com.example.zoinkmod.ZoinkMod;
import com.example.zoinkmod.entity.ZoinkEntity;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class ZoinkRenderer extends MobRenderer<ZoinkEntity, ZoinkRenderState, ZoinkModel> {
	private static final Identifier TEXTURE = ZoinkMod.id("textures/entity/zoink.png");

	public ZoinkRenderer(EntityRendererProvider.Context context) {
		super(context, new ZoinkModel(context.bakeLayer(ZoinkModel.LAYER)), 0.7F);
	}

	@Override
	public Identifier getTextureLocation(ZoinkRenderState state) {
		return TEXTURE;
	}

	@Override
	public ZoinkRenderState createRenderState() {
		return new ZoinkRenderState();
	}

	@Override
	public void extractRenderState(ZoinkEntity entity, ZoinkRenderState state, float partialTick) {
		super.extractRenderState(entity, state, partialTick);
		state.costume = entity.getCostume();
	}
}
