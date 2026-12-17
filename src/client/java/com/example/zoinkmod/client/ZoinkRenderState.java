package com.example.zoinkmod.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class ZoinkRenderState extends LivingEntityRenderState {
	/** Какие части костюма надеты (битовая маска, см. ZoinkEntity). */
	public int costume;
}
