package net.caffeinemc.mods.sodium.client.util;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.IndexType;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.caffeinemc.mods.sodium.client.render.SodiumWorldRenderer;
import net.caffeinemc.mods.sodium.client.render.chunk.ChunkRenderMatrices;
import net.caffeinemc.mods.sodium.client.render.chunk.SodiumRenderPipelines;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.DefaultTerrainRenderPasses;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.TerrainRenderPass;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.chunk.ChunkSectionLayerGroup;
import net.minecraft.client.renderer.chunk.ChunkSectionsToRender;
import net.minecraft.client.renderer.oit.OitRenderPassProvider;
import net.minecraft.client.renderer.oit.OitStage;
import org.jspecify.annotations.Nullable;

public class SodiumChunkSection extends ChunkSectionsToRender {
    private final SodiumWorldRenderer renderer;
    private final ChunkRenderMatrices matrices;
    private final double x, y, z;

    private static final GpuBuffer EMPTY_BUFFER = RenderSystem.getDevice().createBuffer(() -> "Intentionally empty", GpuBuffer.USAGE_UNIFORM, 4);

    public SodiumChunkSection(SodiumWorldRenderer renderer, ChunkRenderMatrices matrices, double x, double y, double z) {
        super(EMPTY_BUFFER.slice(), 0);

        this.renderer = renderer;
        this.matrices = matrices;
        this.x = x;
        this.y = y;
        this.z = z;
    }

    @Override
    protected void render(ChunkSectionLayer layer, RenderPass renderPass, @Nullable GpuBuffer defaultIndexBuffer, @Nullable IndexType defaultIndexType, boolean cloudsBackground, @Nullable RenderPipeline renderPipelineOverride, @Nullable RenderPipeline renderPipelineOverrideMultidraw) {
        TerrainRenderPass pass = DefaultTerrainRenderPasses.fromLayer(layer);
        this.renderer.drawChunkLayer(renderPass, pass, this.matrices, this.x, this.y, this.z, renderPipelineOverride != null ? renderPipelineOverride : SodiumRenderPipelines.getPipeline(pass, cloudsBackground));
    }
}
