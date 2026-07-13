package com.firewood.client;

import com.firewood.block.FirewoodStoveBlock;
import com.firewood.block.entity.FirewoodStoveBlockEntity;
import com.firewood.registry.ModBlocks;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;

/**
 * Rack-style fuel logs ({@code submit} reads live BE + {@code FILLED}); campfire-style food
 * ({@code extractRenderState} snapshots stacks and per-state {@link ItemStackRenderState}).
 */
public final class FirewoodStoveRenderer implements BlockEntityRenderer<FirewoodStoveBlockEntity, FirewoodStoveRenderState> {
	private final BlockModelResolver blockModelResolver;
	private final ItemModelResolver itemModelResolver;
	private final BlockModelRenderState blockModelScratch = new BlockModelRenderState();

	public FirewoodStoveRenderer(BlockEntityRendererProvider.Context context) {
		this.blockModelResolver = context.blockModelResolver();
		this.itemModelResolver = context.itemModelResolver();
	}

	@Override
	public FirewoodStoveRenderState createRenderState() {
		return new FirewoodStoveRenderState();
	}

	@Override
	public void extractRenderState(FirewoodStoveBlockEntity blockEntity, FirewoodStoveRenderState state, float tickProgress, Vec3 cameraPos, @Nullable ModelFeatureRenderer.CrumblingOverlay crumblingOverlay) {
		BlockEntityRenderer.super.extractRenderState(blockEntity, state, tickProgress, cameraPos, crumblingOverlay);
		state.setPos(blockEntity.getBlockPos());
		state.setStoveState(blockEntity.getBlockState());
		Level level = blockEntity.getLevel();
		if (level == null) {
			return;
		}
		BlockPos pos = blockEntity.getBlockPos();
		for (int i = 0; i < FirewoodStoveBlockEntity.FOOD_SLOTS; i++) {
			int slot = FirewoodStoveBlockEntity.FOOD_SLOT_START + i;
			ItemStack food = blockEntity.getItem(slot);
			state.setFoodItem(i, food);
			ItemStackRenderState foodRender = state.getFoodRenderState(i);
			foodRender.clear();
			if (!food.isEmpty()) {
				itemModelResolver.updateForTopItem(
						foodRender,
						food,
						ItemDisplayContext.FIXED,
						level,
						blockEntity,
						foodRenderSeed(pos, slot, food)
				);
			}
		}
	}

	@Override
	public void submit(FirewoodStoveRenderState state, PoseStack matrices, SubmitNodeCollector queue, CameraRenderState cameraState) {
		if (Minecraft.getInstance().level == null) {
			return;
		}
		BlockPos pos = state.getPos();
		BlockState stoveState = Minecraft.getInstance().level.getBlockState(pos);
		if (!stoveState.is(ModBlocks.FIREWOOD_STOVE)) {
			return;
		}
		BlockEntity blockEntity = Minecraft.getInstance().level.getBlockEntity(pos);
		if (!(blockEntity instanceof FirewoodStoveBlockEntity stove)) {
			return;
		}
		Direction facing = stoveState.hasProperty(FirewoodStoveBlock.FACING)
				? stoveState.getValue(FirewoodStoveBlock.FACING)
				: Direction.NORTH;

		matrices.pushPose();
		matrices.translate(0.5, 0.5, 0.5);
		matrices.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));
		matrices.translate(-0.5, -0.5, -0.5);

		int filled = stoveState.hasProperty(FirewoodStoveBlock.FILLED)
				? stoveState.getValue(FirewoodStoveBlock.FILLED)
				: stove.countFirewood();
		int logsToDraw = Math.min(filled, FirewoodStoveBlockEntity.FUEL_SLOTS);
		for (int slot = 0; slot < logsToDraw; slot++) {
			ItemStack stack = stove.getItem(slot);
			if (stack.isEmpty()) {
				continue;
			}
			int pileSlot = FirewoodStovePiecePose.pileReferenceSlotForRender(slot);
			BlockState visual = FirewoodBerPieceVisual.stateForRackSlot(pos, pileSlot, stack);
			RandomSource rng = RandomSource.create(FirewoodBerPieceVisual.poseSeedRack(pos, pileSlot, stack));

			matrices.pushPose();
			FirewoodStovePiecePose.translateToStoveCell(matrices, slot);
			FirewoodStovePiecePose.applyStoveLogPose(matrices, rng, slot);

			blockModelScratch.clear();
			blockModelResolver.update(blockModelScratch, visual, BlockDisplayContext.create());
			blockModelScratch.submitWithZOffset(matrices, queue, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
			matrices.popPose();
		}

		for (int i = 0; i < FirewoodStoveBlockEntity.FOOD_SLOTS; i++) {
			if (state.getFoodItem(i).isEmpty()) {
				continue;
			}
			matrices.pushPose();
			FirewoodStovePiecePose.translateToFoodSlot(matrices, i);
			int foodLight = LevelRenderer.getLightCoords(Minecraft.getInstance().level, pos.above());
			state.getFoodRenderState(i).submit(matrices, queue, foodLight, OverlayTexture.NO_OVERLAY, 0);
			matrices.popPose();
		}

		matrices.popPose();
	}

	private static int foodRenderSeed(BlockPos pos, int slot, ItemStack stack) {
		int seed = pos.hashCode();
		seed = 31 * seed + slot;
		seed = 31 * seed + BuiltInRegistries.ITEM.getId(stack.getItem());
		return seed;
	}
}
