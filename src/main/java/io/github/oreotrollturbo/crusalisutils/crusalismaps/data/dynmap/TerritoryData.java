package io.github.oreotrollturbo.crusalisutils.crusalismaps.data.dynmap;

import io.github.oreotrollturbo.crusalisutils.crusalismaps.NODES_RELATION;

import java.util.ArrayList;
import java.util.List;

public class TerritoryData {
    public int id;
    int[] chunks;
    public int size;
    public int[] coreCoords;

    public NODES_RELATION relationToClient;

    public TownData town;
    public NationData nation;

    public TerritoryData(int id,int[] core ,int[] chunks, int size) {
        this.id = id;
        this.coreCoords = core;
        this.chunks = chunks;
        this.size = size;
    }

    public int getId() {
        return id;
    }

    public List<int[]> getChunkPairs() {
        List<int[]> chunkPairs = new ArrayList<>();

        for (int i = 0; i < chunks.length - 1; i += 2) {
            chunkPairs.add(new int[]{chunks[i], chunks[i + 1]});
        }

        return chunkPairs;
    }
}
