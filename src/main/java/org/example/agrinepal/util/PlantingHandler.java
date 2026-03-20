package org.example.agrinepal.util;

import java.util.List;

public class PlantingHandler {

    private static final PlantingDAO dao = new PlantingDAO();

    public static void initializeFile() {
        dao.initializeFile();
    }

    /**
     * Saves a planting record.
     * entry: [farmerUsername, fullName, district, plotId, crop, month, date]
     */
    public static void savePlanting(String farmerUsername, String fullName,
                                    String district, String plotId,
                                    String crop, String month, String date) {
        dao.save(new String[]{
                farmerUsername, fullName, district, plotId, crop, month, date
        });
    }

    public static List<String[]> loadAllPlantings() {
        return dao.loadAll();
    }
}