package com.firewood.client;

import com.firewood.block.ChoppingBlock;
import com.firewood.block.entity.ChoppingBlockEntity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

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
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;

public final class ChoppingBlockRenderer implements BlockEntityRenderer<ChoppingBlockEntity, ChoppingBlockRenderState> {
	private final BlockModelResolver blockModelResolver;
	private final BlockModelRenderState blockModelScratch = new BlockModelRenderState();

	public ChoppingBlockRenderer(BlockEntityRendererProvider.Context context) {
		this.blockModelResolver = context.blockModelResolver();
	}

	@Override
	public ChoppingBlockRenderState createRenderState() {
		return new ChoppingBlockRenderState();
	}

	@Override
	public void extractRenderState(ChoppingBlockEntity blockEntity, ChoppingBlockRenderState state, float tickProgress, Vec3 cameraPos, @Nullable ModelFeatureRenderer.CrumblingOverlay crumblingOverlay) {
		BlockEntityRenderer.super.extractRenderState(blockEntity, state, tickProgress, cameraPos, crumblingOverlay);
		BlockState blockState = blockEntity.getBlockState();
		ItemStack logs = blockEntity.getLogStack();
		state.setPos(blockEntity.getBlockPos());
		int countFromState = blockState.hasProperty(ChoppingBlock.STORED_LOGS) ? blockState.getValue(ChoppingBlock.STORED_LOGS) : logs.getCount();
		state.setLogCount(countFromState);
		state.setLogStack(logs.isEmpty() ? ItemStack.EMPTY : logs.copyWithCount(1));
	}

	@Override
	public void submit(ChoppingBlockRenderState state, PoseStack matrices, SubmitNodeCollector queue, CameraRenderState cameraState) {
		if (state.getLogCount() <= 0 || state.getLogStack().isEmpty()) {
			return;
		}
		BlockState sourceLogState = resolveLogBlockState(state.getLogStack());
		if (sourceLogState == null) {
			return;
		}
		long seed = mixSeed(state.getPos(), 0, sourceLogState);
		BlockState visualState = orientVerticalLog(sourceLogState);
		RandomSource rng = RandomSource.create(seed);

		matrices.pushPose();
		translateToTopCenter(matrices);
		applySingleMiniLogVariation(matrices, rng);
		blockModelScratch.clear();
		blockModelResolver.update(blockModelScratch, visualState, BlockDisplayContext.create());
		blockModelScratch.submitWithZOffset(matrices, queue, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
		matrices.popPose();
	}

	private static @Nullable BlockState resolveLogBlockState(ItemStack stack) {
		if (!(stack.getItem() instanceof BlockItem blockItem)) {
			return null;
		}
		BlockState logState = blockItem.getBlock().defaultBlockState();
		return logState.is(BlockTags.LOGS) ? logState : null;
	}

	private static void translateToTopCenter(PoseStack matrices) {
		matrices.translate(0.21, 0.285, 0.21);
	}

	private static void applySingleMiniLogVariation(PoseStack matrices, RandomSource rng) {
		matrices.translate(0.5, 0.5, 0.5);
		matrices.mulPose(Axis.YP.rotationDegrees((rng.nextFloat() - 0.5f) * 5.0f));
		matrices.mulPose(Axis.XP.rotationDegrees((rng.nextFloat() - 0.5f) * 2.0f));
		matrices.mulPose(Axis.ZP.rotationDegrees((rng.nextFloat() - 0.5f) * 2.0f));
		matrices.translate(-0.5, -0.5, -0.5);
		matrices.scale(0.62f, 0.62f, 0.62f);
	}

	private static BlockState orientVerticalLog(BlockState sourceLogState) {
		if (!sourceLogState.hasProperty(RotatedPillarBlock.AXIS)) {
			return sourceLogState;
		}
		return sourceLogState.setValue(RotatedPillarBlock.AXIS, net.minecraft.core.Direction.Axis.Y);
	}

	private static long mixSeed(BlockPos pos, int slot, BlockState sourceLogState) {
		long seed = pos.asLong() ^ ((long) slot * 1099511628211L);
		seed ^= (long) Block.getId(sourceLogState) * 0x100000001b3L;
		return seed;
	}
}
