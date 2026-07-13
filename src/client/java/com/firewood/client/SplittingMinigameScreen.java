package com.firewood.client;

import com.firewood.balance.FirewoodBalance;
import com.firewood.network.SplitLogResultPayload;
import com.firewood.registry.ModSounds;
import com.firewood.splitting.SplitScoringPolicy;
import com.firewood.splitting.SplitTier;

import com.mojang.blaze3d.pipeline.RenderPipeline;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class SplittingMinigameScreen extends Screen {
	private static final Identifier UI_MARKER = Identifier.fromNamespaceAndPath("firewood", "textures/gui/splitting_marker_axe.png");

	private static final int BAR_WIDTH = 200;
	private static final int BAR_HEIGHT = 12;
	private static final int PANEL_WIDTH = 236;
	private static final int PANEL_HEIGHT = 96;
	private static final int MARKER_WIDTH = 16;
	private static final int MARKER_HEIGHT = 32;
	private static final int MIN_CONFIRM_TICKS = 5;

	private final BlockPos logPos;
	private float markerPosition;
	private boolean markerMovingRight = true;
	private int ticksOpen;
	private boolean markerTextureReady;

	protected SplittingMinigameScreen(BlockPos logPos) {
		super(Component.translatable("gui.firewood.splitting.title"));
		this.logPos = logPos;
	}

	@Override
	protected void init() {
		// LMB-based minigame: no separate button, click timing is the game.
		if (this.minecraft != null) {
			this.markerTextureReady = this.minecraft.getResourceManager().getResource(UI_MARKER).isPresent();
		}
	}

	@Override
	public void tick() {
		super.tick();
		this.ticksOpen++;
		float speed = FirewoodBalance.SPLIT_MARKER_BASE_SPEED
				+ Math.min(FirewoodBalance.SPLIT_MARKER_MAX_EXTRA_SPEED, this.ticksOpen * FirewoodBalance.SPLIT_MARKER_ACCEL_PER_TICK);
		if (this.markerMovingRight) {
			this.markerPosition += speed;
			if (this.markerPosition >= 1.0f) {
				this.markerPosition = 1.0f;
				this.markerMovingRight = false;
			}
		} else {
			this.markerPosition -= speed;
			if (this.markerPosition <= 0.0f) {
				this.markerPosition = 0.0f;
				this.markerMovingRight = true;
			}
		}
	}

	private void confirm() {
		float clampedPosition = SplitScoringPolicy.clampMarkerPosition(this.markerPosition);
		SplitTier tier = SplitScoringPolicy.resolveTier(clampedPosition);
		ClientPlayNetworking.send(new SplitLogResultPayload(this.logPos, clampedPosition));
		if (this.minecraft != null && this.minecraft.player != null) {
			float pitch = switch (tier) {
				case EXCELLENT -> 1.15f;
				case GOOD -> 1.05f;
				case POOR -> 0.92f;
				case MISS -> 0.82f;
			};
			this.minecraft.player.playSound(ModSounds.WOOD_SPLIT, 0.85f, pitch);
		}
		if (this.minecraft != null) {
			this.minecraft.setScreen(null);
		}
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (event.button() == 0 && this.ticksOpen >= MIN_CONFIRM_TICKS) {
			this.confirm();
			return true;
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
		int panelX = this.width / 2 - PANEL_WIDTH / 2;
		int panelY = this.height / 2 - PANEL_HEIGHT / 2;
		int barX = this.width / 2 - BAR_WIDTH / 2;
		int barY = this.height / 2 - 6;

		drawClassicUi(graphics, barX, barY, panelX, panelY);

		int markerCenterX = barX + (int) (this.markerPosition * (BAR_WIDTH - 1));
		if (this.markerTextureReady) {
			int markerX = markerCenterX - MARKER_WIDTH / 2;
			int markerY = barY - 10;
			RenderPipeline pipeline = RenderPipelines.GUI_TEXTURED;
			graphics.blit(pipeline, UI_MARKER, markerX, markerY, 0.0f, 0.0f, MARKER_WIDTH, MARKER_HEIGHT, MARKER_WIDTH, MARKER_HEIGHT);
		} else {
			int markerX = barX + (int) (this.markerPosition * (BAR_WIDTH - 4)) + 2;
			graphics.fill(markerX - 1, barY - 3, markerX + 2, barY + BAR_HEIGHT + 3, 0xFFF2E8D0);
			graphics.fill(markerX - 2, barY - 5, markerX + 3, barY - 3, 0xFF8F8F8F);
		}

		SplitTier currentTier = SplitScoringPolicy.resolveTier(this.markerPosition);
		int tierColor = switch (currentTier) {
			case EXCELLENT -> 0xFFB35DFF;
			case GOOD -> 0xFF66E06A;
			case POOR -> 0xFFFF6E57;
			case MISS -> 0xFFD94848;
		};
		Component tierText = switch (currentTier) {
			case EXCELLENT -> Component.translatable("gui.firewood.splitting.tier.excellent");
			case GOOD -> Component.translatable("gui.firewood.splitting.tier.good");
			case POOR -> Component.translatable("gui.firewood.splitting.tier.poor");
			case MISS -> Component.translatable("gui.firewood.splitting.tier.miss");
		};

		graphics.centeredText(this.font, this.title, this.width / 2, barY - 22, 0xFFECDCC1);
		drawCenteredGlowText(graphics, tierText, this.width / 2, barY + BAR_HEIGHT + 8, tierColor);
		graphics.centeredText(this.font, Component.translatable("gui.firewood.splitting.hint"), this.width / 2, barY + BAR_HEIGHT + 20, 0xFFC0B090);
	}

	private void drawClassicUi(GuiGraphicsExtractor graphics, int barX, int barY, int panelX, int panelY) {
		graphics.fill(panelX, panelY, panelX + PANEL_WIDTH, panelY + PANEL_HEIGHT, 0xC019120B);
		graphics.fill(panelX, panelY, panelX + PANEL_WIDTH, panelY + 1, 0xFF6E4A2B);
		graphics.fill(panelX, panelY + PANEL_HEIGHT - 1, panelX + PANEL_WIDTH, panelY + PANEL_HEIGHT, 0xFF2D1D10);
		graphics.fill(panelX, panelY, panelX + 1, panelY + PANEL_HEIGHT, 0xFF6E4A2B);
		graphics.fill(panelX + PANEL_WIDTH - 1, panelY, panelX + PANEL_WIDTH, panelY + PANEL_HEIGHT, 0xFF2D1D10);

		graphics.fill(barX - 2, barY - 2, barX + BAR_WIDTH + 2, barY + BAR_HEIGHT + 2, 0xFF3A2A1B);
		graphics.fill(barX, barY, barX + BAR_WIDTH, barY + BAR_HEIGHT, 0xFF1E1811);
		for (int x = 0; x < BAR_WIDTH; x += 8) {
			int shade = ((x / 8) % 2 == 0) ? 0xFF2B2015 : 0xFF241B12;
			graphics.fill(barX + x, barY, Math.min(barX + x + 4, barX + BAR_WIDTH), barY + BAR_HEIGHT, shade);
		}

		int zoneHalf = BAR_WIDTH / 8;
		int mid = barX + BAR_WIDTH / 2;
		graphics.fill(mid - zoneHalf, barY, mid + zoneHalf, barY + BAR_HEIGHT, 0x806B4F2A);
		graphics.fill(mid - zoneHalf / 3, barY, mid + zoneHalf / 3, barY + BAR_HEIGHT, 0xA09A7438);
	}

	private void drawCenteredGlowText(GuiGraphicsExtractor graphics, Component text, int centerX, int y, int color) {
		int x = centerX - this.font.width(text) / 2;
		graphics.text(this.font, text, x - 1, y, 0x80221033);
		graphics.text(this.font, text, x + 1, y, 0x80221033);
		graphics.text(this.font, text, x, y - 1, 0x80221033);
		graphics.text(this.font, text, x, y + 1, 0x80221033);
		graphics.text(this.font, text, x, y, color);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
