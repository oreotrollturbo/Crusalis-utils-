package io.github.oreotrollturbo.crusalisutils.crusalismaps;

import io.github.oreotrollturbo.crusalisutils.crusalismaps.data.dynmap.NationData;
import io.github.oreotrollturbo.crusalisutils.crusalismaps.data.dynmap.ResidentData;
import io.github.oreotrollturbo.crusalisutils.crusalismaps.data.dynmap.TerritoryData;
import io.github.oreotrollturbo.crusalisutils.crusalismaps.data.dynmap.TownData;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.ChunkPos;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;


public class DynampUtils {
    private static ResidentData clientResident;
    private static NationData clientNation;
    private static final Map<ChunkPos, TerritoryData> cachedTerritories = new HashMap<>();

    public static ResidentData getPlayerResident(String playerName) {

        for (ResidentData resident : DynmapFetcher.getResidentData()){
            if (resident.getName().equalsIgnoreCase(playerName)){
                return resident;
            }
        }

        return null;
    }

    @Nullable
    public static ResidentData getClientResident() {
        if (clientResident != null) return clientResident;

        clientResident = getPlayerResident(MinecraftClient.getInstance().getGameProfile().getName());

        return clientResident;
    }

    public static NationData getPlayerDetectedNation(String playerName){
        ResidentData resident = getPlayerResident(playerName);
        if (resident == null) return null; // Prevent NPE!
        String nationName = resident.getNation();
        if (nationName == null) return null;
        for (NationData nation : DynmapFetcher.getNationData()) {
            if (!nation.getName().equals(nationName)) {
                continue;
            }
            return nation;
        }
        return null;
    }

    public static NationData getClientDetectedNation(){
        if (clientNation != null) return clientNation;

        clientNation = getPlayerDetectedNation(MinecraftClient.getInstance().getGameProfile().getName());
        return clientNation;
    }


    public static NODES_RELATION getPlayerToClientRelation(String targetName){

        NationData clientNation = DynampUtils.getClientDetectedNation();
        NationData targetNation = DynampUtils.getPlayerDetectedNation(targetName);

        if (clientNation == null || targetNation == null) return NODES_RELATION.NEUTRAL;

        if (clientNation.getName().equals(targetNation.getName())){
            ResidentData clientResident = DynampUtils.getClientResident();
            ResidentData targetResident = DynampUtils.getPlayerResident(targetName);

            if ( clientResident.getTown().equals(targetResident.getTown()) ){
                return NODES_RELATION.TOWN;
            } else {
                return NODES_RELATION.NATION;
            }

        } else if (clientNation.getAllies().contains(targetNation.getName())){
            return NODES_RELATION.ALLIED;
        } else if (clientNation.getEnemies().contains(targetNation.getName())) {
            return NODES_RELATION.ENEMIES;
        }

        return NODES_RELATION.NEUTRAL;
    }

    public static NODES_RELATION getClientToTerritoryRelation(TerritoryData territory){

        NationData clientNation = DynampUtils.getClientDetectedNation();
        NationData territoryNation = territory.nation;

        if (clientNation == null || territoryNation == null) return NODES_RELATION.NEUTRAL;

        if (clientNation.getName().equals(territoryNation.getName())){
            ResidentData clientResident = DynampUtils.getClientResident();
            TownData territoryTown = territory.town;

            if ( clientResident.getTown() == null ) return NODES_RELATION.NEUTRAL;

            if ( clientResident.getTown().equals(territoryTown.getName()) ){
                territory.relationToClient = NODES_RELATION.TOWN;
                return NODES_RELATION.TOWN;
            } else {
                territory.relationToClient = NODES_RELATION.NATION;
                return NODES_RELATION.NATION;
            }

        } else if (clientNation.getAllies().contains(territoryNation.getName())){
            territory.relationToClient = NODES_RELATION.ALLIED;
            return NODES_RELATION.ALLIED;
        } else if (clientNation.getEnemies().contains(territoryNation.getName())) {
            territory.relationToClient = NODES_RELATION.ENEMIES;
            return NODES_RELATION.ENEMIES;
        }
        
        territory.relationToClient = NODES_RELATION.NEUTRAL;
        return NODES_RELATION.NEUTRAL;
    }

    @Nullable
    public static TerritoryData getTerritoryAtPlayer() {

        ClientPlayerEntity client = MinecraftClient.getInstance().player;
        assert client != null;
        int chunkX = client.getChunkPos().x;
        int chunkZ = client.getChunkPos().z;

        return getTerritoryAtChunk(chunkX,chunkZ,true);
    }

    @Nullable
    public static TerritoryData getTerritoryAtChunk(int chunkX, int chunkZ, boolean shouldCache) {

        ClientPlayerEntity client = MinecraftClient.getInstance().player;

        if (client == null) return null;

        // Get player's current position and chunk
        double coordX = client.getX();
        double coordZ = client.getZ();

        // Check if the chunk is in cache
        ChunkPos chunkPos = new ChunkPos(chunkX, chunkZ);
        if (cachedTerritories.containsKey(chunkPos)) {
            return cachedTerritories.get(chunkPos);
        }

        // Pre-filter territories using distance
        int MAX_CHECK_DISTANCE_SQUARED = 600 * 600; // Precompute squared max distance
        HashMap<int[], TerritoryData> territoryData = DynmapFetcher.getTerritoryData();

        TerritoryData closestTerritory = null;

        for (Map.Entry<int[], TerritoryData> entry : territoryData.entrySet()) {
            int[] core = entry.getKey();
            TerritoryData territory = entry.getValue();

            // Filter by squared distance
            double dx = core[0] - coordX;
            double dz = core[1] - coordZ;
            double squaredDistance = dx * dx + dz * dz;
            if (squaredDistance > MAX_CHECK_DISTANCE_SQUARED) continue;

            // Check chunk pairs for a match
            for (int[] pair : territory.getChunkPairs()) {
                if (pair[0] == chunkX && pair[1] == chunkZ) {
                    closestTerritory = territory;
                    break; // No need to check further pairs
                }
            }
        }

        // Cache and return the result
        if (shouldCache && closestTerritory != null) {
            cachedTerritories.put(chunkPos, closestTerritory);
        }

        return closestTerritory;
    }

}