package net.caffeinemc.mods.sodium.client.render.chunk.shader;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.pipeline.*;
import net.caffeinemc.mods.sodium.client.render.chunk.DefaultChunkRenderer;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.DefaultTerrainRenderPasses;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.TerrainRenderPass;
import net.caffeinemc.mods.sodium.client.render.chunk.vertex.format.ChunkMeshFormats;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class SodiumRenderPipelines {
    public static final BindGroupLayout BIND_GROUP = BindGroupLayout.builder()
            .withUniform("u_Globals", UniformType.UNIFORM_BUFFER)
            .withUniform("u_SectionTimeInfo", UniformType.TEXEL_BUFFER, GpuFormat.R32_SINT).build();

    public static RenderPipeline getPipeline(SodiumParameters parameters) {
        return RenderPipelines.dynamicPipeline(parameters, "sodium_terrain", i -> createProgram(DefaultTerrainRenderPasses.fromVariant(i.variant()), parameters.stage(), parameters.improvedFog()));
    }

    private static List<String> createShaderConstants(TerrainRenderPass pass, boolean improvedFog) {
        List<String> defines = new ArrayList<>();

        defines.add("USE_VERTEX_COMPRESSION"); // TODO: allow compact vertex format to be disabled
        defines.add("USE_FOG");

        if (improvedFog) defines.add("IMPROVED_FOG");

        return defines;
    }

    private static RenderPipeline createProgram(TerrainRenderPass pass, OitStage stage, boolean improvedFog) {
        List<String> constants = createShaderConstants(pass, improvedFog);

        var builder = RenderPipeline.builder()
                .withBindGroupLayout(BIND_GROUP)
                .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
                .withPushConstantSize(DefaultChunkRenderer.PUSH_CONSTANT_RANGE)
                .withLocation(Identifier.fromNamespaceAndPath("sodium", pass.getLayer().label() + "_" + (stage != null ? stage.name().toLowerCase(Locale.ROOT) : "") + (improvedFog ? "_fog" : "")))
                .withCull(true)
                .withVertexShader(Identifier.fromNamespaceAndPath("sodium", "blocks/block_layer_opaque"))
                .withFragmentShader(Identifier.fromNamespaceAndPath("sodium", "blocks/block_layer_opaque"))
                .withPrimitiveTopology(PrimitiveTopology.QUADS)
                .withVertexBinding(0, ChunkMeshFormats.getCurrent().getVertexFormat());

        if (improvedFog) {
            builder = builder.withBindGroupLayout(BindGroupLayouts.SKY_CLOUDS_SAMPLER);
        }

        if ((stage == null || stage == OitStage.ACCUMULATE)) {
            builder = builder.withBindGroupLayout(BindGroupLayouts.SAMPLER2);
        }

        if (stage == null) {
            if (pass.isTranslucent()) {
                builder = builder.withColorTargetState(new ColorTargetState(Optional.of(BlendFunction.TRANSLUCENT), GpuFormat.RGBA8_UNORM, 0xFFFFFFFF));
            } else {
                builder = builder.withColorTargetState(ColorTargetState.DEFAULT);
            }
            builder = builder.withDepthStencilState(DepthStencilState.DEFAULT);
        } else {
            if (stage == OitStage.ACCUMULATE) {
                builder = builder.withSnippet(RenderPipelines.OIT_ACCUMULATE_SNIPPET);
            } else if (stage == OitStage.DEPTH_BOUNDS) {
                builder = builder.withSnippet(RenderPipelines.OIT_DEPTH_BOUNDS_SNIPPET);
            } else if (stage == OitStage.TRANSMITTANCE) {
                builder = builder.withSnippet(RenderPipelines.OIT_TRANSMITTANCE_SNIPPET);
            }
        }

        for (String s : constants) {
            builder = builder.withShaderDefine(s);
        }

        if (pass.isTranslucent()) {
            builder = builder.withShaderDefine("ALPHA_CUTOUT", 0.01f);
        } else if (pass.supportsFragmentDiscard()) {
            builder = builder.withShaderDefine("ALPHA_CUTOUT", 0.5f);
        }

        return builder.build();
    }
}
