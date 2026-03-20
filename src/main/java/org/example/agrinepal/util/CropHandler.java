package org.example.agrinepal.util;

import java.util.*;

public class CropHandler {

    // ── Suitable quarters for each crop ───────────────────────────────────────
    public static final Map<String, List<String>> CROP_SEASONS = new LinkedHashMap<>();
    static {
        CROP_SEASONS.put("Rice",    List.of("Q2", "Q3"));
        CROP_SEASONS.put("Wheat",   List.of("Q1", "Q4"));
        CROP_SEASONS.put("Maize",   List.of("Q2", "Q3"));
        CROP_SEASONS.put("Mustard", List.of("Q1", "Q4"));
    }

    // ── DAO instance ──────────────────────────────────────────────────────────
    private static final CropDAO cropDAO = new CropDAO();

    public static void initializeFile() {
        cropDAO.initializeFile();
    }

    public static Map<String, Double> loadCropPrices() {
        return cropDAO.loadPrices();
    }

    public static void saveCropPrice(String cropName, double price) {
        cropDAO.savePrice(cropName, price);
    }

    public static boolean isSuitableForQuarter(String crop, String quarter) {
        List<String> suitable = CROP_SEASONS.getOrDefault(crop, List.of());
        return suitable.contains(quarter);
    }
}