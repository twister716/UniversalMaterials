package io.github.twister716.unimats.api.material;

/**
 * Default ore generation of a material. Every value can be changed in config/unimats-worldgen.json5.
 *
 * @param veinSize      blocks per vein
 * @param veinsPerChunk veins per chunk
 * @param minY          lowest Y level in the overworld
 * @param maxY          highest Y level in the overworld
 */
public record OreGeneration(int veinSize, int veinsPerChunk, int minY, int maxY) {
    public static final OreGeneration DEFAULT = new OreGeneration(8, 6, -32, 64);
}
