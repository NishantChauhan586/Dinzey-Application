package com.example.dinzey;

import android.content.Context;
import android.util.Log;
import com.google.gson.Gson;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class JsonHelper {
    private static final String TAG = "DinzeyDebug";

    public static List<Restaurant> loadAhmedabadData(Context context) {
        List<Restaurant> restaurantList = new ArrayList<>();
        Gson gson = new Gson();

        try {
            InputStream is = context.getAssets().open("data.json");
            JsonReader reader = new JsonReader(new InputStreamReader(is, "UTF-8"));

            reader.beginObject();
            while (reader.hasNext()) {
                String cityName = reader.nextName();
                if (cityName.equalsIgnoreCase("Ahmedabad")) {
                    Log.d(TAG, "Found Ahmedabad! Entering city object...");
                    parseAhmedabadCity(reader, gson, restaurantList);
                    break;
                } else {
                    reader.skipValue();
                }
            }
            reader.close();
            Log.d(TAG, "Parsing complete. Total: " + restaurantList.size());
        } catch (Exception e) {
            Log.e(TAG, "JSON Parsing Error: " + e.getMessage());
            e.printStackTrace();
        }
        return restaurantList;
    }

    private static void parseAhmedabadCity(JsonReader reader, Gson gson, List<Restaurant> list) throws Exception {
        reader.beginObject(); // Enter Ahmedabad {
        while (reader.hasNext()) {
            String areaName = reader.nextName(); // e.g., "Vastrapur"
            Log.d(TAG, "Parsing area: " + areaName);

            reader.beginObject(); // Enter Area object (Vastrapur) {
            while (reader.hasNext()) {
                String key = reader.nextName();
                if (key.equalsIgnoreCase("restaurants")) {
                    parseRestaurantsList(reader, gson, list);
                } else {
                    reader.skipValue(); // Skip "link"
                }
            }
            reader.endObject(); // Exit Area }
        }
        reader.endObject(); // Exit Ahmedabad }
    }

    private static void parseRestaurantsList(JsonReader reader, Gson gson, List<Restaurant> list) throws Exception {
        reader.beginObject(); // Enter "restaurants" {
        while (reader.hasNext()) {
            String restaurantId = reader.nextName(); // e.g., "40184"
            Restaurant res = gson.fromJson(reader, Restaurant.class);
            if (res != null && res.getName() != null) {
                list.add(res);
            }
        }
        reader.endObject(); // Exit "restaurants" }
    }
}