# Mordomo

Projeto Java + Maven com Spring Boot que serve uma pagina "Alo Mundo" em `http://localhost:8080/`.

A pagina mostra data, hora e o clima da localizacao atual usando a geolocalizacao do navegador e a API publica Open-Meteo.

## Requisitos

- Java 17 ou superior
- Maven 3.9 ou superior

## Executar em desenvolvimento

```powershell
mvn spring-boot:run
```

## Gerar e executar o JAR

```powershell
mvn clean package
java -jar target/mordomo-0.0.1-SNAPSHOT.jar
```

Ao iniciar, o JAR abre automaticamente o navegador na pagina inicial. Para desativar isso:

```powershell
java -jar target/mordomo-0.0.1-SNAPSHOT.jar --mordomo.open-browser=false
```
