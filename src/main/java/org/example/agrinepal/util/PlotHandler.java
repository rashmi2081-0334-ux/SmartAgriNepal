package org.example.agrinepal.util;

import java.io.*;
import java.util.*;

public class PlotHandler {

    // ── District → Plot IDs mapping (hardcoded) ───────────────────────────────
    public static final Map<String, List<String>> DISTRICT_PLOTS = new LinkedHashMap<>();
    static {
        DISTRICT_PLOTS.put("Saptari",   List.of("P1", "P2"));
        DISTRICT_PLOTS.put("Siraha",    List.of("P3", "P4"));
        DISTRICT_PLOTS.put("Dhanusha",  List.of("P5", "P6"));
        DISTRICT_PLOTS.put("Mahottari", List.of("P7", "P8"));
        DISTRICT_PLOTS.put("Sarlahi",   List.of("P9", "P10"));
        DISTRICT_PLOTS.put("Rautahat",  List.of("P11", "P12"));
        DISTRICT_PLOTS.put("Bara",      List.of("P13", "P14"));
        DISTRICT_PLOTS.put("Parsa",     List.of("P15", "P16"));
    }

    // ── Plot inner class ──────────────────────────────────────────────────────
    public static class Plot {
        public String district;
        public String plotId;
        public String size;
        public String farmerUsername;

        public Plot(String district, String plotId, String size, String farmerUsername) {
            this.district        = district;
            this.plotId          = plotId;
            this.size            = size;
            this.farmerUsername  = farmerUsername;
        }

        public String toFileString() {
            return district + "|" + plotId + "|" + size + "|" + farmerUsername;
        }

        public static Plot fromFileString(String line) {
            String[] parts = line.split("\\|");
            if (parts.length == 3)
                return new Plot("Unknown", parts[0], parts[1], parts[2]);
            if (parts.length == 4)
                return new Plot(parts[0], parts[1], parts[2], parts[3]);
            return null;
        }
    }

    // ── DAO instance ──────────────────────────────────────────────────────────
    private static final PlotDAO plotDAO = new PlotDAO();

    public static void initializeFile() {
        plotDAO.initializeFile();
    }

    public static List<Plot> loadAllPlots() {
        return plotDAO.loadAll();
    }

    public static void savePlot(Plot plot) {
        plotDAO.save(plot);
    }

    public static boolean plotIdExists(String plotId) {
        return plotDAO.plotIdExists(plotId);
    }

    public static List<Plot> getPlotsForFarmer(String farmerUsername) {
        return plotDAO.getByFarmer(farmerUsername);
    }
}