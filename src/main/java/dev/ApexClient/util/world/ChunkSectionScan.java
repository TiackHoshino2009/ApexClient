package dev.ApexClient.util.world;

public record ChunkSectionScan(int[] counts, boolean[] flagged, int radius, boolean special) {
}
