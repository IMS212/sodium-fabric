package net.caffeinemc.mods.sodium.client.world.biome;

import net.caffeinemc.mods.sodium.client.world.LevelSlice;
import net.caffeinemc.mods.sodium.client.world.cloned.ChunkRenderContext;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.chunk.PalettedContainerRO;

public class LevelBiomeSlice {
    @SuppressWarnings("unchecked")
    private final PalettedContainerRO<Holder<Biome>>[] biomes = new PalettedContainerRO[3 * 3 * 3];

    private Holder<Biome> defaultBiome;
    private int blockX, blockY, blockZ;
    private int minY, maxY;

    public void update(ClientLevel level, ChunkRenderContext context) {
        this.blockX = context.getOrigin().minBlockX() - 16;
        this.blockY = context.getOrigin().minBlockY() - 16;
        this.blockZ = context.getOrigin().minBlockZ() - 16;
        this.minY = level.getMinY();
        this.maxY = level.getMaxY();
        this.defaultBiome = level.registryAccess()
                .lookupOrThrow(Registries.BIOME)
                .getOrThrow(Biomes.PLAINS);

        for (int sectionIndex = 0; sectionIndex < this.biomes.length; sectionIndex++) {
            this.biomes[sectionIndex] = context.getSections()[sectionIndex].getBiomeData();
        }
    }

    public Holder<Biome> getBiome(int blockX, int blockY, int blockZ) {
        int relBlockX = blockX - this.blockX;
        int relBlockY = Math.clamp(blockY, this.minY, this.maxY) - this.blockY;
        int relBlockZ = blockZ - this.blockZ;

        var biomeData = this.biomes[LevelSlice.getLocalSectionIndex(relBlockX >> 4, relBlockY >> 4, relBlockZ >> 4)];

        return biomeData != null ? biomeData.get(relBlockX & 15, relBlockY & 15, relBlockZ & 15) : this.defaultBiome;
    }
}
