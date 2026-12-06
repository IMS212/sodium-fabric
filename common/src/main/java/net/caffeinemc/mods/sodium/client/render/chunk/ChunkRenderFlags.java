package net.caffeinemc.mods.sodium.client.render.chunk;

import net.minecraft.client.renderer.oit.OitStage;
import org.jspecify.annotations.Nullable;

/**
 * Whatever vanilla decided for this frame. Don't be tempted to read the options instead: vanilla only binds the fog
 * samplers its own snapshot asks for, and the backend will happily throw if we pick a pipeline expecting ones that
 * were never bound.
 */
public record ChunkRenderFlags(@Nullable OitStage stage, boolean improvedFog, boolean cloudsInFog,
                               boolean useWaterMask) {
}
