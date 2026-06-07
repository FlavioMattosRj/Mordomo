package dev.eudev.mordomo.weather;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

@Service
public class WeatherService {

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public WeatherService() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
    }

    public WeatherReport currentWeather(double latitude, double longitude) {
        URI uri = UriComponentsBuilder
                .fromUriString("https://api.open-meteo.com/v1/forecast")
                .queryParam("latitude", latitude)
                .queryParam("longitude", longitude)
                .queryParam("current", "temperature_2m,relative_humidity_2m,apparent_temperature,weather_code,wind_speed_10m")
                .queryParam("timezone", "auto")
                .build()
                .toUri();

        HttpRequest request = HttpRequest.newBuilder(uri)
                .timeout(Duration.ofSeconds(8))
                .GET()
                .build();

        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 400) {
                throw new IllegalStateException("Servico de clima respondeu com status " + response.statusCode());
            }

            JsonNode current = objectMapper.readTree(response.body()).path("current");
            int weatherCode = current.path("weather_code").asInt();

            return new WeatherReport(
                    current.path("temperature_2m").asDouble(),
                    current.path("apparent_temperature").asDouble(),
                    current.path("relative_humidity_2m").asInt(),
                    current.path("wind_speed_10m").asDouble(),
                    describeWeather(weatherCode),
                    current.path("time").asText()
            );
        } catch (IOException e) {
            throw new IllegalStateException("Nao foi possivel ler os dados de clima.", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Consulta de clima interrompida.", e);
        }
    }

    private String describeWeather(int code) {
        return switch (code) {
            case 0 -> "Ceu limpo";
            case 1, 2 -> "Parcialmente nublado";
            case 3 -> "Nublado";
            case 45, 48 -> "Nevoeiro";
            case 51, 53, 55 -> "Garoa";
            case 56, 57 -> "Garoa congelante";
            case 61, 63, 65 -> "Chuva";
            case 66, 67 -> "Chuva congelante";
            case 71, 73, 75 -> "Neve";
            case 77 -> "Graos de neve";
            case 80, 81, 82 -> "Pancadas de chuva";
            case 85, 86 -> "Pancadas de neve";
            case 95 -> "Trovoadas";
            case 96, 99 -> "Trovoadas com granizo";
            default -> "Condicao nao informada";
        };
    }
}
