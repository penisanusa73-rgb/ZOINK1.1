package com.example.zoinkmod.client;

import com.example.zoinkmod.ZoinkMod;
import com.example.zoinkmod.entity.ZoinkEntity;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * Модель Зоинка: полая голубая рамка-куб (12 балок) и маленький белый куб, парящий в центре.
 * Части костюма добавляются к белому кубу.
 *
 * Текстура 128x64 (разметка разворотов боксов):
 *   (0,0)..(63,31)  голубая рамка (3 вида балок)
 *   (0,32)          обычный белый куб 10x10x10
 *   (64,32)         куб с мордой фурри
 *   (64,0)..(103,21) лапы, морда, наушники, уши
 */
public class ZoinkModel extends EntityModel<ZoinkRenderState> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(ZoinkMod.id("zoink"), "main");

	/** Центр рамки и куба: 14 пикселей над ногами (на ножку 24 вниз, значит Y = 24 - 14). */
	private static final float CENTER_Y = 10.0F;

	private final ModelPart group;
	private final ModelPart corePlain;
	private final ModelPart coreFurry;
	private final ModelPart snout;
	private final ModelPart paws;
	private final ModelPart headphones;

	public ZoinkModel(ModelPart root) {
		super(root);
		this.group = root.getChild("core_group");
		this.corePlain = this.group.getChild("core_plain");
		this.coreFurry = this.group.getChild("core_furry");
		this.snout = this.group.getChild("snout");
		this.paws = this.group.getChild("paws");
		this.headphones = this.group.getChild("headphones");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		// Рамка 28x28x28 пикселей (1,75 блока), балки по 4 пикселя. У каждого вида балок свой разворот текстуры.
		root.addOrReplaceChild("frame", CubeListBuilder.create()
				// 4 вертикальные стойки
				.texOffs(0, 0)
				.addBox(-14, -28, -14, 4, 28, 4)
				.addBox(10, -28, -14, 4, 28, 4)
				.addBox(-14, -28, 10, 4, 28, 4)
				.addBox(10, -28, 10, 4, 28, 4)
				// верх и низ вдоль X (спереди и сзади)
				.texOffs(16, 0)
				.addBox(-10, -28, -14, 20, 4, 4)
				.addBox(-10, -28, 10, 20, 4, 4)
				.addBox(-10, -4, -14, 20, 4, 4)
				.addBox(-10, -4, 10, 20, 4, 4)
				// верх и низ вдоль Z (слева и справа)
				.texOffs(16, 8)
				.addBox(-14, -28, -10, 4, 4, 20)
				.addBox(10, -28, -10, 4, 4, 20)
				.addBox(-14, -4, -10, 4, 4, 20)
				.addBox(10, -4, -10, 4, 4, 20),
				PartPose.offset(0, 24, 0));

		PartDefinition group = root.addOrReplaceChild("core_group", CubeListBuilder.create(), PartPose.offset(0, CENTER_Y, 0));

		// Белый куб 10x10x10 (чуть больше полублока)
		group.addOrReplaceChild("core_plain", CubeListBuilder.create().texOffs(0, 32)
				.addBox(-5, -5, -5, 10, 10, 10), PartPose.ZERO);

		// Тот же куб с мордой фурри (показывается вместо обычного) и мордочка
		group.addOrReplaceChild("core_furry", CubeListBuilder.create().texOffs(64, 32)
				.addBox(-5, -5, -5, 10, 10, 10), PartPose.ZERO);
		group.addOrReplaceChild("snout", CubeListBuilder.create().texOffs(74, 0)
				.addBox(-2, 0, -7, 4, 3, 2), PartPose.ZERO);

		// Лапы: две подушечки спереди внизу
		group.addOrReplaceChild("paws", CubeListBuilder.create().texOffs(64, 0)
				.addBox(-5, 2, -7, 3, 3, 2)
				.addBox(2, 2, -7, 3, 3, 2), PartPose.ZERO);

		// Наушники с кошачьими ушками: дужка, стойки, чашки, уши
		group.addOrReplaceChild("headphones", CubeListBuilder.create()
				.texOffs(64, 6).addBox(-7, -7, -1, 14, 2, 2)
				.texOffs(96, 6).addBox(-7, -7, -1, 2, 5, 2)
				.texOffs(96, 6).addBox(5, -7, -1, 2, 5, 2)
				.texOffs(64, 11).addBox(-7, -2, -3, 2, 5, 6)
				.texOffs(64, 11).addBox(5, -2, -3, 2, 5, 6)
				.texOffs(80, 11).addBox(-5, -9, -0.5F, 3, 2, 1)
				.texOffs(80, 11).addBox(2, -9, -0.5F, 3, 2, 1)
				.texOffs(88, 11).addBox(-4, -11, -0.5F, 2, 2, 1)
				.texOffs(88, 11).addBox(2, -11, -0.5F, 2, 2, 1),
				PartPose.ZERO);

		return LayerDefinition.create(mesh, 128, 64);
	}

	@Override
	public void setupAnim(ZoinkRenderState state) {
		super.setupAnim(state);

		// Куб левитирует: плавно покачивается вверх и вниз.
		this.group.y = CENTER_Y + Mth.sin(state.ageInTicks * 0.1F) * 1.5F;

		boolean head = (state.costume & ZoinkEntity.HEAD) != 0;
		this.corePlain.visible = !head;
		this.coreFurry.visible = head;
		this.snout.visible = head;
		this.paws.visible = (state.costume & ZoinkEntity.PAWS) != 0;
		this.headphones.visible = (state.costume & ZoinkEntity.HEADPHONES) != 0;
	}
}
