package org.example.agrinepal.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;
import java.util.Map;

public class WeatherWidget {

    // 5-day forecast per district
    private static final Map<String, List<String[]>> FORECASTS = Map.of(
            "Saptari",   forecast("30°C","Humid","31°C","Partly Cloudy","29°C","Rainy","30°C","Cloudy","32°C","Sunny"),
            "Siraha",    forecast("29°C","Light Rain","30°C","Cloudy","28°C","Rainy","29°C","Partly Cloudy","31°C","Sunny"),
            "Dhanusha",  forecast("33°C","Clear Sky","34°C","Sunny","32°C","Partly Cloudy","31°C","Cloudy","30°C","Rainy"),
            "Mahottari", forecast("31°C","Thunderstorm","29°C","Rainy","30°C","Cloudy","31°C","Partly Cloudy","32°C","Sunny"),
            "Sarlahi",   forecast("30°C","Overcast","31°C","Cloudy","29°C","Rainy","30°C","Partly Cloudy","32°C","Sunny"),
            "Rautahat",  forecast("32°C","Foggy","31°C","Cloudy","30°C","Partly Cloudy","33°C","Sunny","31°C","Rainy"),
            "Bara",      forecast("32°C","Partly Cloudy","33°C","Sunny","31°C","Cloudy","30°C","Rainy","32°C","Clear Sky"),
            "Parsa",     forecast("31°C","Sunny","32°C","Clear Sky","30°C","Partly Cloudy","29°C","Rainy","31°C","Cloudy")
    );

    private static final String[] DAYS = {"Today", "Tomorrow", "Day 3", "Day 4", "Day 5"};

    private static final Map<String, String> CONDITION_EMOJI = Map.of(
            "Sunny", "☀️", "Clear Sky", "☀️", "Partly Cloudy", "🌤",
            "Cloudy", "☁️", "Overcast", "☁️", "Rainy", "🌧",
            "Light Rain", "🌦", "Thunderstorm", "⛈", "Foggy", "🌫",
            "Humid", "💧"
    );

    // Helper to build forecast list
    private static List<String[]> forecast(String... data) {
        List<String[]> list = new java.util.ArrayList<>();
        for (int i = 0; i < data.length; i += 2) {
            list.add(new String[]{data[i], data[i + 1]});
        }
        return list;
    }

    public static VBox build(String district) {
        VBox container = new VBox(10);
        container.setMaxWidth(600);

        // ── Current weather banner ────────────────────────────────────────────
        List<String[]> forecast = FORECASTS.getOrDefault(district,
                FORECASTS.get("Bara"));

        String[] today = forecast.get(0);
        String emoji = CONDITION_EMOJI.getOrDefault(today[1], "🌡");

        HBox banner = new HBox(16);
        banner.getStyleClass().add("weather-box");
        banner.setPadding(new Insets(14, 20, 14, 20));
        banner.setAlignment(Pos.CENTER_LEFT);

        Label iconLbl = new Label(emoji);
        iconLbl.getStyleClass().add("weather-icon");

        VBox info = new VBox(3);
        Label cityLbl = new Label("📍 " + district + " District — Today");
        cityLbl.getStyleClass().add("weather-city");
        Label tempLbl = new Label(today[0] + "  ·  " + today[1]);
        tempLbl.getStyleClass().add("weather-temp");
        info.getChildren().addAll(cityLbl, tempLbl);

        banner.getChildren().addAll(iconLbl, info);

        // ── 5-day forecast table ──────────────────────────────────────────────
        Label forecastTitle = new Label("📅  5-Day Forecast");
        forecastTitle.getStyleClass().add("field-label");

        GridPane table = new GridPane();
        table.getStyleClass().add("forecast-table");
        table.setHgap(0);
        table.setVgap(0);
        table.setMaxWidth(600);

        // Header row
        String[] headers = {"Day", "Condition", "Temp"};
        for (int col = 0; col < headers.length; col++) {
            Label h = new Label(headers[col]);
            h.getStyleClass().add("forecast-header");
            h.setMaxWidth(Double.MAX_VALUE);
            h.setPadding(new Insets(8, 16, 8, 16));
            GridPane.setHgrow(h, Priority.ALWAYS);
            table.add(h, col, 0);
        }

        // Data rows
        for (int row = 0; row < forecast.size(); row++) {
            String[] data = forecast.get(row);
            String dayEmoji = CONDITION_EMOJI.getOrDefault(data[1], "🌡");

            Label dayLbl   = new Label(DAYS[row]);
            Label condLbl  = new Label(dayEmoji + "  " + data[1]);
            Label tempLabel = new Label(data[0]);

            String rowStyle = row % 2 == 0 ? "forecast-row-even" : "forecast-row-odd";
            for (Label lbl : new Label[]{dayLbl, condLbl, tempLabel}) {
                lbl.getStyleClass().add(rowStyle);
                lbl.setMaxWidth(Double.MAX_VALUE);
                lbl.setPadding(new Insets(8, 16, 8, 16));
                GridPane.setHgrow(lbl, Priority.ALWAYS);
            }

            table.add(dayLbl,    0, row + 1);
            table.add(condLbl,   1, row + 1);
            table.add(tempLabel, 2, row + 1);
        }

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(25);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(50);
        ColumnConstraints col3 = new ColumnConstraints();
        col3.setPercentWidth(25);
        table.getColumnConstraints().addAll(col1, col2, col3);

        container.getChildren().addAll(banner, forecastTitle, table);
        return container;
    }
}