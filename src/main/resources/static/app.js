const dateElement = document.querySelector("#date");
const timeElement = document.querySelector("#time");
const weatherMainElement = document.querySelector("#weather-main");
const weatherDetailElement = document.querySelector("#weather-detail");

const dateFormatter = new Intl.DateTimeFormat("pt-BR", {
    weekday: "long",
    day: "2-digit",
    month: "long",
    year: "numeric"
});

const timeFormatter = new Intl.DateTimeFormat("pt-BR", {
    hour: "2-digit",
    minute: "2-digit",
    second: "2-digit"
});

function updateClock() {
    const now = new Date();
    dateElement.textContent = dateFormatter.format(now);
    timeElement.textContent = timeFormatter.format(now);
}

async function loadWeather(latitude, longitude) {
    const params = new URLSearchParams({
        latitude: latitude.toString(),
        longitude: longitude.toString()
    });

    const response = await fetch(`/api/weather?${params}`);
    if (!response.ok) {
        throw new Error("Falha ao consultar clima.");
    }

    const weather = await response.json();
    weatherMainElement.textContent = `${Math.round(weather.temperatureCelsius)}°C, ${weather.description}`;
    weatherDetailElement.textContent =
        `Sensacao de ${Math.round(weather.apparentTemperatureCelsius)}°C, ` +
        `${weather.relativeHumidityPercent}% de umidade, vento a ${Math.round(weather.windSpeedKmh)} km/h.`;
}

function requestWeather() {
    if (!navigator.geolocation) {
        weatherMainElement.textContent = "Localizacao indisponivel";
        weatherDetailElement.textContent = "Este navegador nao oferece geolocalizacao.";
        return;
    }

    navigator.geolocation.getCurrentPosition(
        (position) => {
            const {latitude, longitude} = position.coords;
            weatherMainElement.textContent = "Consultando clima...";
            loadWeather(latitude, longitude).catch(() => {
                weatherMainElement.textContent = "Clima indisponivel";
                weatherDetailElement.textContent = "Nao foi possivel consultar o servico de clima agora.";
            });
        },
        () => {
            weatherMainElement.textContent = "Localizacao nao permitida";
            weatherDetailElement.textContent = "Autorize a localizacao no navegador para calcular o clima atual.";
        },
        {
            enableHighAccuracy: false,
            timeout: 10000,
            maximumAge: 300000
        }
    );
}

updateClock();
setInterval(updateClock, 1000);
requestWeather();
