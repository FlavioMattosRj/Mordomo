package dev.eudev.mordomo.weather;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class WeatherController {

    private final WeatherService weatherService;

    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    @GetMapping("/api/weather")
    public WeatherReport weather(
            @RequestParam double latitude,
            @RequestParam double longitude) {
        return weatherService.currentWeather(latitude, longitude);
    }
}
