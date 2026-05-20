package io.github.oreotrollturbo.crusalisutils.crusalismaps;

import io.github.oreotrollturbo.crusalisutils.crusalismaps.data.dynmap.NationData;
import io.github.oreotrollturbo.crusalisutils.crusalismaps.data.dynmap.TerritoryData;
import io.github.oreotrollturbo.crusalisutils.crusalismaps.data.dynmap.TownData;

public class NavigationUtils {

    public static boolean isWithinChunk(int chunkX, int chunkZ, int x, int z) {
        int minX = chunkX * 16;
        int maxX = minX + 15;
        int minZ = chunkZ * 16;
        int maxZ = minZ + 15;

        return x >= minX && x <= maxX && z >= minZ && z <= maxZ;
    }

    public static NationData getNationFromTerritory(TerritoryData territory) {
        TownData townOfTerritory = getTownFromTerritory(territory);


        for (NationData nation : DynmapFetcher.getNationData()) {
            for (String townName : nation.getTowns()) {
                if (townName.equals(townOfTerritory.getName())) {
                    return nation; // Return the matching NationData
                }
            }
        }

        return null; // No match found
    }

    public static TownData getTownFromTerritory(TerritoryData territory) {

        for (TownData town : DynmapFetcher.getTownData()) {
            for (int territoryId : town.getTerritories()){
                if (territoryId == territory.getId()){
                    return town;
                }
            }
        }

        return null;
    }

    public static double calculateDistance(double x1, double y1, double x2, double y2) {
        return Math.sqrt(Math.pow(x2 - x1, 2) + Math.pow(y2 - y1, 2));
    }
}
