package dev.eudev.mordomo.weather;

public record WeatherReport(
        double temperatureCelsius,
        double apparentTemperatureCelsius,
        int relativeHumidityPercent,
        double windSpeedKmh,
        String description,
        String observedAt) {
}
