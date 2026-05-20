package io.github.oreotrollturbo.crusalisutils.crusalismaps;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.oreotrollturbo.crusalisutils.CrusalisUtils;
import io.github.oreotrollturbo.crusalisutils.clothconfig.ModConfig;
import io.github.oreotrollturbo.crusalisutils.crusalismaps.data.dynmap.*;
import me.shedaniel.autoconfig.AutoConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.jetbrains.annotations.NotNull;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

public class DynmapFetcher {

    // Load configuration and endpoint URLs
    static ModConfig config = AutoConfig.getConfigHolder(ModConfig.class).getConfig();
    private static final String DYNMAP_TOWNS = config.mapLink + "/nodes/towns.json";
    private static final String DYNMAP_PORTS = config.mapLink + "/nodes/ports.json";
    private static final String DYNMAP_WORLD = config.mapLink + "/nodes/world.json";

    // Cached data – initially empty
    private static ArrayList<TownData> townData = new ArrayList<>();
    private static ArrayList<PortData> portData = new ArrayList<>();
    private static HashMap<int[],TerritoryData>  territoryData = new HashMap<>();
    private static ArrayList<NationData> nationData = new ArrayList<>();
    private static ArrayList<ResidentData> residentData = new ArrayList<>();

    private static boolean residentNotFoundMessageSent = false;


    // A lock for refresh operations
    private static final Object refreshLock = new Object();

    /**
     * Call this method on program startup to fetch and cache all the data.
     */
    public static void initialize() {
        refreshAllData();

        new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(60 * 60 * 1000); // 60 minutes
                    refreshAllData();
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        }).start();
    }

    private static void createDataRelations() {

        for (TownData town : townData) {
            for (NationData nation : nationData) {
                if (nation.getTowns().contains(town.getName())) {
                    town.nation = nation;
                    break;
                }
            }
        }

        // Iterate through each territory
        for (TerritoryData territory : territoryData.values()) {
            // Check which town the territory belongs to
            for (TownData town : townData) {
                // If the territory ID exists in the town's list of territories
                for (int territoryId : town.getTerritories()) {
                    if (territoryId == territory.getId()) {
                        territory.town = town;
                        territory.nation = town.nation;
                        break;
                    }
                }
            }
        }

        for (PortData port : portData) {
            port.setPortNation();
        }
    }

    /**
     * Manually refresh (i.e. re-fetch) all the data.
     */
    public static void refreshAllData() {
        synchronized (refreshLock) {
            CompletableFuture<ArrayList<ResidentData>> residentFuture = updateResidentData();
            CompletableFuture<ArrayList<TownData>> townFuture = updateTownData();
            CompletableFuture<ArrayList<NationData>> nationFuture = updateNationData();
            CompletableFuture<HashMap<int[],TerritoryData>> territoryFuture = updateTerritoryData();
            CompletableFuture<ArrayList<PortData>> portFuture = updatePortData();

            CompletableFuture.allOf(townFuture, nationFuture, portFuture, territoryFuture, residentFuture)
                    .thenAccept(v -> {
                        residentData = residentFuture.join();
                        townData = townFuture.join();
                        nationData = nationFuture.join();
                        territoryData = territoryFuture.join();
                        portData = portFuture.join();

                        createDataRelations();
                        setUpDetectedNationStuff();
                    });
        }
    }

    // Getter methods return a copy of the cached data

    public static ArrayList<TownData> getTownData() {
        return new ArrayList<>(townData);
    }

    public static ArrayList<NationData> getNationData() {
        return new ArrayList<>(nationData);
    }

    public static ArrayList<PortData> getPortData() {
        return new ArrayList<>(portData);
    }

    public static HashMap<int[], TerritoryData> getTerritoryData() {
        return territoryData;
    }

    public static ArrayList<ResidentData> getResidentData() {
        return new ArrayList<>(residentData);
    }

    /**
     * Helper method that fetches data from a given dynmap URL.
     */
    private static CompletableFuture<String> fetchDynmapData(String link) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                URL url = new URL(link);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");

                int responseCode = conn.getResponseCode();
                if (responseCode != 200) {
                    sendErrorMessage(link);
                    return null;
                }

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder responseBuilder = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    responseBuilder.append(line);
                }
                reader.close();

                return responseBuilder.toString();
            } catch (Exception e) {
                sendErrorMessage(link);
                return null;
            }
        });
    }

    // Helper method to send a red error message in chat.
    private static void sendErrorMessage(String link) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null) {
            String type;
            if (link.contains("towns.json")) {
                type = "Town";
            } else if (link.contains("ports.json")) {
                type = "Ports";
            } else if (link.contains("world.json")) {
                type = "World";
            } else {
                type = "Unknown";
            }

            client.execute(() -> {
                client.player.sendMessage(
                        Text.literal("§c§lWrong dynmap link!").formatted(Formatting.RED), false
                );
            });
        }
    }

    // --------------------------
    // Update Methods
    // --------------------------

    private static CompletableFuture<ArrayList<TownData>> updateTownData() {
        return fetchDynmapData(DYNMAP_TOWNS).thenCompose(json -> {
            ArrayList<TownData> towns = new ArrayList<>();
            if (json == null) return CompletableFuture.completedFuture(towns);

            try {
                JsonObject root = JsonParser.parseString(json).getAsJsonObject();
                if (!root.has("towns")) return CompletableFuture.completedFuture(towns);

                JsonObject townsJson = root.getAsJsonObject("towns");

                for (String townName : townsJson.keySet()) {
                    JsonObject townJson = townsJson.getAsJsonObject(townName);
                    double[] coords = new double[2];

                    if (townJson.has("spawn") && townJson.get("spawn").isJsonArray()) {
                        JsonArray homeArray = townJson.getAsJsonArray("spawn");
                        if (homeArray.size() >= 3) {
                            coords[0] = homeArray.get(0).getAsDouble();
                            coords[1] = homeArray.get(2).getAsDouble();
                        }
                    }

                    List<Integer> territoriesList = new ArrayList<>();
                    if (townJson.has("territories")) {
                        JsonArray territoriesJson = townJson.getAsJsonArray("territories");
                        for (JsonElement element : territoriesJson) {
                            territoriesList.add(element.getAsInt());
                        }
                    }
                    int[] territories = territoriesList.stream().mapToInt(i -> i).toArray();

                    towns.add(new TownData(townName, coords, territories));
                }
            } catch (Exception e) {
                CrusalisUtils.LOGGER.error("Error updating town data", e);
            }
            return CompletableFuture.completedFuture(towns);
        });
    }

    private static CompletableFuture<ArrayList<NationData>> updateNationData() {
        return fetchDynmapData(DYNMAP_TOWNS).thenCompose(json -> {
            ArrayList<NationData> nations = new ArrayList<>();
            if (json == null) return CompletableFuture.completedFuture(nations);

            try {
                JsonObject root = JsonParser.parseString(json).getAsJsonObject();
                if (!root.has("nations")) return CompletableFuture.completedFuture(nations);

                JsonObject nationsJson = root.getAsJsonObject("nations");

                for (String nationName : nationsJson.keySet()) {
                    JsonObject nationJson = nationsJson.getAsJsonObject(nationName);
                    if (!nationJson.has("capital") || !nationJson.has("towns") || !nationJson.has("allies") || !nationJson.has("enemies")) {
                        continue;
                    }

                    String capital = nationJson.get("capital").getAsString();
                    JsonArray townsArray = nationJson.getAsJsonArray("towns");
                    JsonArray alliesArray = nationJson.getAsJsonArray("allies");
                    JsonArray enemiesArray = nationJson.getAsJsonArray("enemies");

                    String[] towns = new String[townsArray.size()];
                    for (int i = 0; i < townsArray.size(); i++) {
                        towns[i] = townsArray.get(i).getAsString();
                    }

                    String[] allies = new String[alliesArray.size()];
                    for (int i = 0; i < alliesArray.size(); i++) {
                        allies[i] = alliesArray.get(i).getAsString();
                    }

                    String[] enemies = new String[enemiesArray.size()];
                    for (int i = 0; i < enemiesArray.size(); i++) {
                        enemies[i] = enemiesArray.get(i).getAsString();
                    }

                    nations.add(new NationData(nationName, capital, towns, allies, enemies));
                }
            } catch (Exception e) {
                CrusalisUtils.LOGGER.error("Error updating nation data", e);
            }
            return CompletableFuture.completedFuture(nations);
        });
    }

    private static CompletableFuture<ArrayList<PortData>> updatePortData() {

        return fetchDynmapData(DYNMAP_PORTS).thenCompose(json -> {
            ArrayList<PortData> ports = new ArrayList<>();
            if (json == null) return CompletableFuture.completedFuture(ports);

            try {
                JsonObject root = JsonParser.parseString(json).getAsJsonObject();
                if (!root.has("ports")) return CompletableFuture.completedFuture(ports);

                JsonObject portsJson = root.getAsJsonObject("ports");
                List<CompletableFuture<PortData>> portFutures = new ArrayList<>();

                for (String portName : portsJson.keySet()) {
                    JsonObject portJson = portsJson.getAsJsonObject(portName);
                    if (!portJson.has("groups") || !portJson.has("x") || !portJson.has("z")) {
                        continue;
                    }

                    JsonArray groupsArray = portJson.getAsJsonArray("groups");
                    String[] groups = new String[groupsArray.size()];
                    for (int i = 0; i < groupsArray.size(); i++) {
                        groups[i] = groupsArray.get(i).getAsString();
                    }

                    double x = portJson.get("x").getAsDouble();
                    double z = portJson.get("z").getAsDouble();


                    CompletableFuture<PortData> portFuture = CompletableFuture.completedFuture(new PortData(portName, groups, x, z));

                    portFutures.add(portFuture);
                }

                return CompletableFuture.allOf(portFutures.toArray(new CompletableFuture[0]))
                        .thenApply(v -> portFutures.stream()
                                .map(CompletableFuture::join)
                                .collect(Collectors.toCollection(ArrayList::new)));
            } catch (Exception e) {
                CrusalisUtils.LOGGER.error("Error updating port data", e);
                return CompletableFuture.completedFuture(ports);
            }
        });
    }

    private static CompletableFuture<HashMap<int[],TerritoryData>> updateTerritoryData() {
        return fetchDynmapData(DYNMAP_WORLD).thenCompose(json -> {
            HashMap<int[],TerritoryData> territories = new HashMap<>();
            if (json == null) return CompletableFuture.completedFuture(territories);

            try {
                JsonObject root = JsonParser.parseString(json).getAsJsonObject();
                if (!root.has("territories")) return CompletableFuture.completedFuture(territories);

                JsonObject territoriesJson = root.getAsJsonObject("territories");

                for (String territoryName : territoriesJson.keySet()) {
                    JsonObject territoryJson = territoriesJson.getAsJsonObject(territoryName);
                    if (!territoryJson.has("chunks")) continue;
                    if (!territoryJson.has("core")) continue;

                    int id = Integer.parseInt(territoryName);
                    JsonArray chunksJson = territoryJson.getAsJsonArray("chunks");
                    JsonArray coreJson = territoryJson.getAsJsonArray("core");
                    List<Integer> chunksList = new ArrayList<>();
                    List<Integer> coreList = new ArrayList<>();
                    for (JsonElement chunkElement : chunksJson) {
                        chunksList.add(chunkElement.getAsInt());
                    }
                    for (JsonElement coreElement : coreJson) {
                        coreList.add(coreElement.getAsInt());
                    }
                    int[] chunks = chunksList.stream().mapToInt(i -> i).toArray();
                    int[] core = coreList.stream().mapToInt(i -> i).toArray();

                    int size = territoryJson.has("size") ? territoryJson.get("size").getAsInt() : 0;

                    territories.put(core,new TerritoryData(id,core ,chunks, size));
                }
            } catch (Exception e) {
                CrusalisUtils.LOGGER.error("Error updating territory data", e);
            }
            return CompletableFuture.completedFuture(territories);
        });
    }

    /**
     * Fetches the resident data from the dynmap endpoint.
     */
    private static CompletableFuture<ArrayList<ResidentData>> updateResidentData() {
        return fetchDynmapData(DYNMAP_TOWNS).thenCompose(json -> {
            ArrayList<ResidentData> residents = new ArrayList<>();
            if (json == null) return CompletableFuture.completedFuture(residents);

            try {
                JsonObject rootJson = JsonParser.parseString(json).getAsJsonObject();
                JsonObject residentsJson = rootJson.getAsJsonObject("residents");
                if (residentsJson != null) {
                    for (Map.Entry<String, JsonElement> entry : residentsJson.entrySet()) {
                        residents.add(parseResidentData(entry));
                    }
                }
            } catch (Exception e) {
                CrusalisUtils.LOGGER.error("Error updating resident data", e);
            }
            return CompletableFuture.completedFuture(residents);
        });
    }

    private static @NotNull ResidentData parseResidentData(Map.Entry<String, JsonElement> entry) {
        JsonObject residentObject = entry.getValue().getAsJsonObject();
        String name = residentObject.has("name") ? residentObject.get("name").getAsString() : null;
        String town = (residentObject.has("town") && !residentObject.get("town").isJsonNull())
                ? residentObject.get("town").getAsString()
                : null;
        String nation = (residentObject.has("nation") && !residentObject.get("nation").isJsonNull())
                ? residentObject.get("nation").getAsString()
                : null;
        return new ResidentData(name, town, nation);
    }

    // --------------------------
    // Resident Data (with caching)
    // --------------------------

    /**
     * Returns the nation name for the given player by checking the cached resident data.
     * If the player isn’t a resident, it sends an error message in chat.
     */
    public static String fetchPlayerNationName(String playerName) {

        ArrayList<ResidentData> residents = getResidentData();

        if (residents.isEmpty()) {
            CrusalisUtils.LOGGER.warn("Resident data is null or empty");
            return null;
        }

        for (ResidentData resident : residents) {
            if (resident.getName().equalsIgnoreCase(playerName)) {
                return resident.getNation();
            }
        }

        // Send error message once if player is not found
        if (MinecraftClient.getInstance().player != null && !residentNotFoundMessageSent) {
            residentNotFoundMessageSent = true;
            MinecraftClient.getInstance().player.sendMessage(Text.of("§c§lERROR Not a resident of a town"),false);
        }
        return "";
    }


    public static void setUpDetectedNationStuff(){

        try {
            ModConfig config = AutoConfig.getConfigHolder(ModConfig.class).getConfig();

            if (!config.nationDetection.reDetectTowns) return;

            NationData detectedNation = DynampUtils.getClientDetectedNation();

            if (detectedNation == null) return;

            config.nationDetection.detectedNation = detectedNation.getName();

            config.flagToWayPointTownList.addAll(detectedNation.getTowns());

            config.nationDetection.reDetectTowns = false;
            AutoConfig.getConfigHolder(ModConfig.class).save();
        } catch (Exception e){
            CrusalisUtils.LOGGER.info("Nation data fetch failed (this is normal on startup)");
        }

    }
}