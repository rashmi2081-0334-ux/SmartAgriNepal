package org.example.agrinepal.view;

import org.example.agrinepal.model.User;
import org.example.agrinepal.util.PlantingHandler;
import org.example.agrinepal.util.PlotHandler;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.io.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

public class CropAdvisory {

    private static final Map<String, List<String>> SUITABLE = Map.of(
            "Rice",    List.of("June", "July", "August"),
            "Wheat",   List.of("November", "December", "January"),
            "Maize",   List.of("March", "April"),
            "Mustard", List.of("October", "November")
    );

    private static final Map<String, List<String>> NEAR_SEASON = Map.of(
            "Rice",    List.of("May", "September"),
            "Wheat",   List.of("October", "February"),
            "Maize",   List.of("February", "May"),
            "Mustard", List.of("September", "December")
    );

    private static final List<String> MONTHS = List.of(
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
    );

    public static VBox build(User user) {
        VBox content = new VBox(20);
        content.setPadding(new Insets(30));

        Label title = new Label("🌿  Crop Advisory & Planning");
        title.getStyleClass().add("form-title");

        Label subtitle = new Label("Check suitability and confirm planting for your plots.");
        subtitle.getStyleClass().add("dashboard-sub");

        // ── Farmer Info Card ──────────────────────────────────────────────────
        VBox infoCard = new VBox(8);
        infoCard.getStyleClass().add("dashboard-card");
        infoCard.setPadding(new Insets(16, 20, 16, 20));
        infoCard.setMaxWidth(580);

        Label infoTitle   = new Label("📋  Farmer Details");
        infoTitle.getStyleClass().add("card-title");
        Label nameLbl     = new Label("👤  Name: " + user.getFullName());
        Label districtLbl = new Label("📍  District: " + user.getDistrict());
        nameLbl.getStyleClass().add("info-value");
        districtLbl.getStyleClass().add("info-value");

        List<PlotHandler.Plot> plots = PlotHandler.getPlotsForFarmer(user.getUsername());
        String plotSummary = plots.isEmpty() ? "None assigned"
                : String.join(", ", plots.stream().map(p -> p.plotId).toList());
        Label plotsLbl = new Label("🌱  Assigned Plots: " + plotSummary);
        plotsLbl.getStyleClass().add("info-value");

        infoCard.getChildren().addAll(infoTitle, nameLbl, districtLbl, plotsLbl);

        // ── Advisory Form ─────────────────────────────────────────────────────
        VBox formCard = new VBox(16);
        formCard.getStyleClass().add("dashboard-card");
        formCard.setPadding(new Insets(20));
        formCard.setMaxWidth(580);

        Label formTitle = new Label("🔍  Check Suitability");
        formTitle.getStyleClass().add("card-title");

        ComboBox<String> plotBox = new ComboBox<>();
        if (plots.isEmpty()) {
            plotBox.setPromptText("No plots assigned yet");
            plotBox.setDisable(true);
        } else {
            plots.forEach(p -> plotBox.getItems().add(p.plotId + " (" + p.district + ")"));
            plotBox.setPromptText("Select Plot");
        }
        plotBox.setMaxWidth(Double.MAX_VALUE);
        plotBox.getStyleClass().add("form-combo");

        ComboBox<String> cropBox = new ComboBox<>();
        cropBox.getItems().addAll("Rice", "Wheat", "Maize", "Mustard");
        cropBox.setPromptText("Select Crop");
        cropBox.setMaxWidth(Double.MAX_VALUE);
        cropBox.getStyleClass().add("form-combo");

        ComboBox<String> monthBox = new ComboBox<>();
        monthBox.getItems().addAll(MONTHS);
        monthBox.setPromptText("Select Month");
        monthBox.setMaxWidth(Double.MAX_VALUE);
        monthBox.getStyleClass().add("form-combo");

        Label resultLabel = new Label();
        resultLabel.setWrapText(true);
        resultLabel.setVisible(false);
        resultLabel.setMaxWidth(Double.MAX_VALUE);

        Label detailLabel = new Label();
        detailLabel.getStyleClass().add("hint-label");
        detailLabel.setWrapText(true);
        detailLabel.setVisible(false);

        Button confirmBtn = new Button("🌱  Confirm Planting");
        confirmBtn.getStyleClass().add("primary-btn");
        confirmBtn.setMaxWidth(Double.MAX_VALUE);
        confirmBtn.setVisible(false);
        confirmBtn.setManaged(false);

        Label plantMsg = new Label();
        plantMsg.setWrapText(true);
        plantMsg.setVisible(false);

        String[] lastResult = {""};

        // ── Check button ──────────────────────────────────────────────────────
        Button checkBtn = new Button("🔍  Check Suitability");
        checkBtn.getStyleClass().add("primary-btn");
        checkBtn.setMaxWidth(Double.MAX_VALUE);

        checkBtn.setOnAction(e -> {
            String plot  = plotBox.getValue();
            String crop  = cropBox.getValue();
            String month = monthBox.getValue();

            confirmBtn.setVisible(false);
            confirmBtn.setManaged(false);
            plantMsg.setVisible(false);

            if (plot == null || crop == null || month == null) {
                resultLabel.setText("⚠  Please select all fields.");
                resultLabel.getStyleClass().setAll("error-label");
                resultLabel.setVisible(true);
                detailLabel.setVisible(false);
                return;
            }

            String result = checkSuitability(crop, month);
            lastResult[0] = result;

            switch (result) {
                case "suitable" -> {
                    resultLabel.setText("✅  Best time to plant!");
                    resultLabel.getStyleClass().setAll("success-label");
                    detailLabel.setText(
                            "🌱  " + crop + " thrives in " + month + ".\n" +
                                    "📅  Recommended months: " + String.join(", ", SUITABLE.get(crop)) + "\n" +
                                    "✅  Conditions are ideal. Confirm planting below."
                    );
                    confirmBtn.setVisible(true);
                    confirmBtn.setManaged(true);
                }
                case "near" -> {
                    resultLabel.setText("⚠️  Plant within a few weeks — season approaching!");
                    resultLabel.getStyleClass().setAll("warning-label");
                    detailLabel.setText(
                            "⏳  " + crop + " season is near.\n" +
                                    "📅  Best months: " + String.join(", ", SUITABLE.get(crop)) + "\n" +
                                    "🌾  Prepare your soil and seeds now."
                    );
                    confirmBtn.setVisible(false);
                    confirmBtn.setManaged(false);
                }
                default -> {
                    resultLabel.setText("❌  High risk: not a suitable season for " + crop + "!");
                    resultLabel.getStyleClass().setAll("error-label");
                    detailLabel.setText(
                            "⛔  Planting " + crop + " in " + month + " risks crop failure.\n" +
                                    "📅  Recommended months: " + String.join(", ", SUITABLE.get(crop)) + "\n" +
                                    "💡  Consider a different crop or wait for the right season."
                    );
                    confirmBtn.setVisible(false);
                    confirmBtn.setManaged(false);
                }
            }

            resultLabel.setVisible(true);
            detailLabel.setVisible(true);
        }); // ← checkBtn closes here

        // ── Confirm Planting button ───────────────────────────────────────────
        confirmBtn.setOnAction(e -> {
            String plotRaw = plotBox.getValue();
            String crop    = cropBox.getValue();
            String month   = monthBox.getValue();

            String plotId = plotRaw.contains("(")
                    ? plotRaw.substring(0, plotRaw.indexOf("(")).trim()
                    : plotRaw;

            String date = LocalDate.now()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

            PlantingHandler.savePlanting(
                    user.getUsername(),
                    user.getFullName(),
                    user.getDistrict(),
                    plotId, crop, month, date
            );

            plantMsg.setText("🌱  Planting confirmed! " + crop
                    + " on plot " + plotId + " for " + month + ".");
            plantMsg.getStyleClass().setAll("success-label");
            plantMsg.setVisible(true);

            confirmBtn.setVisible(false);
            confirmBtn.setManaged(false);
        }); // ← confirmBtn closes here

        // ── Report button ─────────────────────────────────────────────────────
        Button reportBtn = new Button("📄  Generate Report");
        reportBtn.getStyleClass().add("buy-btn");
        reportBtn.setMaxWidth(Double.MAX_VALUE);

        reportBtn.setOnAction(e -> {
            String plot  = plotBox.getValue();
            String crop  = cropBox.getValue();
            String month = monthBox.getValue();

            if (plot == null || crop == null || month == null) {
                plantMsg.setText("⚠  Please check suitability first.");
                plantMsg.getStyleClass().setAll("error-label");
                plantMsg.setVisible(true);
                return;
            }

            String reportPath = generateReport(user, plot, crop, month, lastResult[0]);
            plantMsg.setText("📄  Report saved: " + reportPath);
            plantMsg.getStyleClass().setAll("success-label");
            plantMsg.setVisible(true);
        }); // ← reportBtn closes here

        formCard.getChildren().addAll(
                formTitle,
                labeled("Plot", plotBox),
                labeled("Crop", cropBox),
                labeled("Month", monthBox),
                checkBtn,
                resultLabel,
                detailLabel,
                confirmBtn,
                plantMsg,
                reportBtn
        );

        // ── Seasonal Reference ────────────────────────────────────────────────
        VBox referenceCard = new VBox(10);
        referenceCard.getStyleClass().add("role-card");
        referenceCard.setPadding(new Insets(16, 20, 16, 20));
        referenceCard.setMaxWidth(580);

        Label refTitle = new Label("📅  Seasonal Reference Guide");
        refTitle.getStyleClass().add("card-title");

        GridPane refGrid = new GridPane();
        refGrid.setHgap(20);
        refGrid.setVgap(8);
        addRefRow(refGrid, 0, "🌾 Rice",    "June, July, August");
        addRefRow(refGrid, 1, "🌿 Wheat",   "November, December, January");
        addRefRow(refGrid, 2, "🌽 Maize",   "March, April");
        addRefRow(refGrid, 3, "🌻 Mustard", "October, November");

        referenceCard.getChildren().addAll(refTitle, refGrid);

        content.getChildren().addAll(
                title, subtitle, infoCard, formCard, referenceCard
        );

        return content;
    } // ← build() closes here

    // ── Helpers ───────────────────────────────────────────────────────────────

    private static String checkSuitability(String crop, String month) {
        if (SUITABLE.getOrDefault(crop, List.of()).contains(month))    return "suitable";
        if (NEAR_SEASON.getOrDefault(crop, List.of()).contains(month)) return "near";
        return "unsuitable";
    }

    private static String generateReport(User user, String plot, String crop,
                                         String month, String result) {
        String resultText = switch (result) {
            case "suitable" -> "Suitable for planting";
            case "near"     -> "Season approaching — plant soon";
            default         -> "Not suitable for this season";
        };

        String timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
        String fileName = "report_" + user.getUsername() + "_" + timestamp + ".txt";

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            writer.write("==================================================="); writer.newLine();
            writer.write("   AGRINEPAL CROP ADVISORY REPORT");                  writer.newLine();
            writer.write("==================================================="); writer.newLine();
            writer.write("Date     : " + LocalDate.now()
                    .format(DateTimeFormatter.ofPattern("MMMM dd, yyyy")));         writer.newLine();
            writer.write("---------------------------------------------------"); writer.newLine();
            writer.write("Farmer   : " + user.getFullName());                   writer.newLine();
            writer.write("Username : " + user.getUsername());                   writer.newLine();
            writer.write("District : " + user.getDistrict());                   writer.newLine();
            writer.write("---------------------------------------------------"); writer.newLine();
            writer.write("Plot     : " + plot);                                 writer.newLine();
            writer.write("Crop     : " + crop);                                 writer.newLine();
            writer.write("Month    : " + month);                                writer.newLine();
            writer.write("---------------------------------------------------"); writer.newLine();
            writer.write("Result   : " + resultText);                           writer.newLine();
            writer.write("==================================================="); writer.newLine();
        } catch (IOException e) {
            System.err.println("Error generating report: " + e.getMessage());
        }

        return fileName;
    }

    private static VBox labeled(String labelText, ComboBox<String> box) {
        VBox vbox = new VBox(5);
        Label lbl = new Label(labelText);
        lbl.getStyleClass().add("field-label");
        box.setMaxWidth(Double.MAX_VALUE);
        vbox.getChildren().addAll(lbl, box);
        return vbox;
    }

    private static void addRefRow(GridPane grid, int row, String crop, String months) {
        Label cropLbl   = new Label(crop);
        cropLbl.getStyleClass().add("info-key");
        Label monthsLbl = new Label(months);
        monthsLbl.getStyleClass().add("info-value");
        grid.add(cropLbl, 0, row);
        grid.add(monthsLbl, 1, row);
    }
}