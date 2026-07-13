package com.firewood.client;

import com.firewood.block.FirewoodPileBlock;
import com.firewood.block.entity.FirewoodPileBlockEntity;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;

/**
 * Renders the pile because {@link FirewoodPileBlock#getRenderShape} is {@code INVISIBLE}.
 * Per slot: {@link FirewoodBerPieceVisual} (UV chunk) + {@link FirewoodPiecePose}.
 */
public final class FirewoodPileRenderer implements BlockEntityRenderer<FirewoodPileBlockEntity, FirewoodPileRenderState> {

	private final BlockModelResolver blockModelResolver;
	private final BlockModelRenderState blockModelScratch = new BlockModelRenderState();

	public FirewoodPileRenderer(BlockEntityRendererProvider.Context context) {
		this.blockModelResolver = context.blockModelResolver();
	}

	@Override
	public FirewoodPileRenderState createRenderState() {
		return new FirewoodPileRenderState();
	}

	@Override
	public void extractRenderState(FirewoodPileBlockEntity blockEntity, FirewoodPileRenderState state, float tickProgress, Vec3 cameraPos, @Nullable ModelFeatureRenderer.CrumblingOverlay crumblingOverlay) {
		BlockEntityRenderer.super.extractRenderState(blockEntity, state, tickProgress, cameraPos, crumblingOverlay);
		state.setPos(blockEntity.getBlockPos());
		state.setPileState(blockEntity.getBlockState());
	}

	@Override
	public void submit(FirewoodPileRenderState state, PoseStack matrices, SubmitNodeCollector queue, CameraRenderState cameraState) {
		if (Minecraft.getInstance().level == null) {
			return;
		}
		BlockState pile = state.getPileState();
		if (!pile.is(ModBlocks.FIREWOOD_PILE) || !pile.hasProperty(FirewoodPileBlock.PIECES)) {
			return;
		}

		int pieces = pile.getValue(FirewoodPileBlock.PIECES);
		BlockPos pos = state.getPos();
		Direction facing = pile.hasProperty(FirewoodPileBlock.FACING)
				? pile.getValue(FirewoodPileBlock.FACING)
				: Direction.NORTH;

		matrices.pushPose();
		matrices.translate(0.5, 0.5, 0.5);
		matrices.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));
		matrices.translate(-0.5, -0.5, -0.5);

		for (int slot = 0; slot < pieces; slot++) {
			BlockState visual = FirewoodBerPieceVisual.stateForPileSlot(pile, pos, slot);
			RandomSource rng = RandomSource.create(FirewoodBerPieceVisual.poseSeedPile(pos, slot, pile));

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
