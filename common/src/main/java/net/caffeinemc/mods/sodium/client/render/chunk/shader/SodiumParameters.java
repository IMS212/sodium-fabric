package net.caffeinemc.mods.sodium.client.render.chunk.shader;

import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.pipeline.variant.TerrainRenderPipelineVariant;
import org.jetbrains.annotations.Nullable;

public record SodiumParameters(TerrainRenderPipelineVariant variant, boolean improvedFog, @Nullable OitStage stage) {
}
