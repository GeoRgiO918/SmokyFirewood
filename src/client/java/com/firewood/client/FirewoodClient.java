package com.firewood.client;

import com.firewood.client.particle.FirewoodSmokeParticle;
import com.firewood.registry.ModBlockEntities;
import com.firewood.registry.ModParticles;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;

public class FirewoodClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		SplittingUiBridge.OPEN_MINIGAME = pos -> Minecraft.getInstance().setScreen(new SplittingMinigameScreen(pos));
		BlockEntityRenderers.register(ModBlockEntities.CHOPPING_BLOCK, ChoppingBlockRenderer::new);
		BlockEntityRenderers.register(ModBlockEntities.FIREWOOD_PILE, FirewoodPileRenderer::new);
		BlockEntityRenderers.register(ModBlockEntities.FIREWOOD_RACK, FirewoodRackRenderer::new);
		BlockEntityRenderers.register(ModBlockEntities.FIREWOOD_STOVE, FirewoodStoveRenderer::new);
		ParticleProviderRegistry.getInstance().register(ModParticles.FIREWOOD_SMOKE_LIGHT, FirewoodSmokeParticle.CosyProvider::new);
		ParticleProviderRegistry.getInstance().register(ModParticles.FIREWOOD_SMOKE, FirewoodSmokeParticle.CosyProvider::new);
		ParticleProviderRegistry.getInstance().register(ModParticles.FIREWOOD_SMOKE_DARK, FirewoodSmokeParticle.CosyProvider::new);
		ParticleProviderRegistry.getInstance().register(ModParticles.FIREWOOD_SIGNAL_SMOKE_LIGHT, FirewoodSmokeParticle.SignalProvider::new);
		ParticleProviderRegistry.getInstance().register(ModParticles.FIREWOOD_SIGNAL_SMOKE, FirewoodSmokeParticle.SignalProvider::new);
		ParticleProviderRegistry.getInstance().register(ModParticles.FIREWOOD_SIGNAL_SMOKE_DARK, FirewoodSmokeParticle.SignalProvider::new);
	}
}
