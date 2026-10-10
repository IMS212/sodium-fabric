package net.caffeinemc.mods.sodium.client.render.chunk;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.pipeline.*;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.DefaultTerrainRenderPasses;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.TerrainRenderPass;
import net.caffeinemc.mods.sodium.client.render.chunk.vertex.format.ChunkMeshFormats;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.oit.OitPipelineSet;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class SodiumRenderPipelines {
    private static final Map<TerrainRenderPass, RenderPipeline> PROGRAMS = new Object2ObjectOpenHashMap<>();
    private static final Map<TerrainRenderPass, RenderPipeline> IMPROVED_FOG_PROGRAMS = new Object2ObjectOpenHashMap<>();
    private static final OitPipelineSet OIT_PROGRAM;

    public static final BindGroupLayout BIND_GROUP = BindGroupLayout.builder()
            .withUniform("u_Globals", UniformType.UNIFORM_BUFFER)
            .withUniform("u_SectionTimeInfo", UniformType.TEXEL_BUFFER, GpuFormat.R32_SINT).build();

    static {
        for (TerrainRenderPass pass : DefaultTerrainRenderPasses.ALL) {
            PROGRAMS.put(pass, createProgram(pass, false));
            IMPROVED_FOG_PROGRAMS.put(pass, createProgram(pass, true));
        }

        OIT_PROGRAM = createOitProgram();
    }

    public static RenderPipeline getPipeline(TerrainRenderPass pass, boolean improvedFog) {
        return improvedFog ? IMPROVED_FOG_PROGRAMS.get(pass) : PROGRAMS.get(pass);
    }

    public static OitPipelineSet getOitProgram() {
        return OIT_PROGRAM;
    }

    private static List<String> createShaderConstants(TerrainRenderPass pass, boolean improvedFog) {
        List<String> defines = new ArrayList<>();

        defines.add("USE_VERTEX_COMPRESSION"); // TODO: allow compact vertex format to be disabled
        defines.add("USE_FOG");

        if (improvedFog) defines.add("IMPROVED_FOG");

        return defines;
    }

    private static RenderPipeline createProgram(TerrainRenderPass pass, boolean improvedFog) {
        List<String> constants = createShaderConstants(pass, improvedFog);

        var builder = RenderPipeline.builder()
                .withBindGroupLayout(BIND_GROUP)
                .withBindGroupLayout(BindGroupLayouts.SAMPLER0_SAMPLER2)
                .withPushConstantSize(DefaultChunkRenderer.PUSH_CONSTANT_RANGE)
                .withLocation(Identifier.fromNamespaceAndPath("sodium", pass.getPipeline().getLocation().getPath()))
                .withCull(true)
                .withVertexShader(Identifier.fromNamespaceAndPath("sodium", "blocks/block_layer_opaque"))
                .withFragmentShader(Identifier.fromNamespaceAndPath("sodium", "blocks/block_layer_opaque"))
                .withDepthStencilState(DepthStencilState.DEFAULT)
                .withPrimitiveTopology(PrimitiveTopology.QUADS)
                .withVertexBinding(0, ChunkMeshFormats.getCurrent().getVertexFormat());

        if (improvedFog) {
            builder = builder.withBindGroupLayout(BindGroupLayouts.SKY_CLOUDS_SAMPLER);
        }

        if (pass.isTranslucent()) {
            builder = builder.withColorTargetState(new ColorTargetState(Optional.of(BlendFunction.TRANSLUCENT), GpuFormat.RGBA8_UNORM, 0xFFFFFFFF));
        } else {
            builder = builder.withColorTargetState(ColorTargetState.DEFAULT);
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

    private static OitPipelineSet createOitProgram() {
        var pass = DefaultTerrainRenderPasses.TRANSLUCENT;

        List<String> constants = createShaderConstants(pass, false);

        var builder = RenderPipeline.builder()
                .withBindGroupLayout(BIND_GROUP)
                .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
                .withPushConstantSize(DefaultChunkRenderer.PUSH_CONSTANT_RANGE)
                .withLocation(Identifier.fromNamespaceAndPath("sodium", pass.getPipeline().getLocation().getPath()))
                .withCull(true)
                .withVertexShader(Identifier.fromNamespaceAndPath("sodium", "blocks/block_layer_opaque"))
                .withFragmentShader(Identifier.fromNamespaceAndPath("sodium", "blocks/block_layer_opaque"))
                .withDepthStencilState(DepthStencilState.DEFAULT)
                .withPrimitiveTopology(PrimitiveTopology.QUADS)
                .withVertexBinding(0, ChunkMeshFormats.getCurrent().getVertexFormat());


        for (String s : constants) {
            builder = builder.withShaderDefine(s);
        }

        if (pass.isTranslucent()) {
            builder = builder.withShaderDefine("ALPHA_CUTOUT", 0.01f);
        } else if (pass.supportsFragmentDiscard()) {
            builder = builder.withShaderDefine("ALPHA_CUTOUT", 0.5f);
        }

        return OitPipelineSet.builder(
                "sodium_terrain", builder).withAccumulateModifier(i -> i.withBindGroupLayout(BindGroupLayouts.SKY_CLOUDS_SAMPLER).withBindGroupLayout(BindGroupLayouts.SAMPLER2)
                .withShaderDefine("IMPROVED_FOG")).build();
    }


}
