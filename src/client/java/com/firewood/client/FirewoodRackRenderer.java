package com.firewood.client;

import com.firewood.block.FirewoodRackBlock;
import com.firewood.block.entity.FirewoodRackBlockEntity;
import com.firewood.registry.ModBlocks;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;

/**
 * Like {@link FirewoodPileRenderer}: {@code submit} reads live block state + BE each frame,
 * not cached stacks from {@code extractRenderState} (26.1 section cache keeps stale BER data otherwise).
 */
public final class FirewoodRackRenderer implements BlockEntityRenderer<FirewoodRackBlockEntity, FirewoodRackRenderState> {

	private final BlockModelResolver blockModelResolver;
	private final BlockModelRenderState blockModelScratch = new BlockModelRenderState();

	public FirewoodRackRenderer(BlockEntityRendererProvider.Context context) {
		this.blockModelResolver = context.blockModelResolver();
	}

	@Override
	public FirewoodRackRenderState createRenderState() {
		return new FirewoodRackRenderState();
	}

	@Override
	public void extractRenderState(FirewoodRackBlockEntity blockEntity, FirewoodRackRenderState state, float tickProgress, Vec3 cameraPos, @Nullable ModelFeatureRenderer.CrumblingOverlay crumblingOverlay) {
		BlockEntityRenderer.super.extractRenderState(blockEntity, state, tickProgress, cameraPos, crumblingOverlay);
		state.setPos(blockEntity.getBlockPos());
		state.setRackState(blockEntity.getBlockState());
	}

	@Override
	public void submit(FirewoodRackRenderState state, PoseStack matrices, SubmitNodeCollector queue, CameraRenderState cameraState) {
		if (Minecraft.getInstance().level == null) {
			return;
		}
		BlockPos pos = state.getPos();
		BlockState rackState = Minecraft.getInstance().level.getBlockState(pos);
		if (!rackState.is(ModBlocks.FIREWOOD_RACK) || !rackState.hasProperty(FirewoodRackBlock.FILLED)) {
			return;
		}
		int filled = rackState.getValue(FirewoodRackBlock.FILLED);
		if (filled <= 0) {
			return;
		}
		BlockEntity blockEntity = Minecraft.getInstance().level.getBlockEntity(pos);
		if (!(blockEntity instanceof FirewoodRackBlockEntity rack)) {
			return;
		}
		Direction facing = rackState.hasProperty(FirewoodRackBlock.FACING)
				? rackState.getValue(FirewoodRackBlock.FACING)
				: Direction.NORTH;

		matrices.pushPose();
		matrices.translate(0.5, 0.5, 0.5);
		matrices.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));
		matrices.translate(-0.5, -0.5, -0.5);

		int slotsToDraw = Math.min(filled, FirewoodRackBlockEntity.SLOT_COUNT);
		for (int slot = 0; slot < slotsToDraw; slot++) {
			ItemStack stack = rack.getItem(slot);
			if (stack.isEmpty()) {
				continue;
			}
			BlockState visual = FirewoodBerPieceVisual.stateForRackSlot(pos, slot, stack);
			RandomSource rng = RandomSource.create(FirewoodBerPieceVisual.poseSeedRack(pos, slot, stack));

			matrices.pushPose();
			FirewoodPiecePose.translateToCell(matrices, slot);
			FirewoodPiecePose.applyPieceVariation(matrices, rng, slot);

			blockModelScratch.clear();
			blockModelResolver.update(blockModelScratch, visual, BlockDisplayContext.create());
			blockModelScratch.submitWithZOffset(matrices, queue, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);

			matrices.popPose();
		}

		matrices.popPose();
	}
}
