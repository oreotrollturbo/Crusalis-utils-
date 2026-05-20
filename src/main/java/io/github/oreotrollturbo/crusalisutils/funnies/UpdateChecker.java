package io.github.oreotrollturbo.crusalisutils.funnies;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.oreotrollturbo.crusalisutils.CrusalisUtils;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;


public class UpdateChecker {

    public static String GET_URL = "https://api.modrinth.com/v2/project/OHctNO9L/version";

    private static final String USER_AGENT = "https://github.com/oreotrollturbo (https://modrinth.com/user/oreotrollturbo)";

    public static boolean isLatestVersion() {
        String getString = sendGET();

        if (getString == null) return false;

        JsonArray jsonArray = JsonParser.parseString(getString).getAsJsonArray();

        JsonObject json = jsonArray.get(0).getAsJsonObject();

        String modVersion = json.get("version_number").getAsString();

        CrusalisUtils.LOGGER.info("Latest Mod version {}", modVersion);

        CrusalisUtils.latestVersion = modVersion;

        return modVersion.equals(CrusalisUtils.getModVersion());
    }


    private static String sendGET() {

        try {
            URL obj = new URL(GET_URL);
            HttpURLConnection con = (HttpURLConnection) obj.openConnection();
            con.setRequestMethod("GET");
            con.setRequestProperty("User-Agent", USER_AGENT);
            int responseCode = con.getResponseCode();
            System.out.println("GET Response Code :: " + responseCode);
            if (responseCode == HttpURLConnection.HTTP_OK) { // success
                BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()));
                String inputLine;
                StringBuilder response = new StringBuilder();

                while ((inputLine = in.readLine()) != null) {
                    response.append(inputLine);
                }
                in.close();

                return response.toString();
            } else {
                System.out.println("GET request did not work.");
                return null;
            }
        } catch (Exception ex){
            return null;
        }
    }
}
