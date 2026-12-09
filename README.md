# USGS Earthquakes to Apache Kafka (Spring Boot)

Aplicación desarrollada con **Spring Boot** y **Spring Kafka** que consulta periódicamente el feed GeoJSON de sismos de la última hora de la USGS (`all_hour.geojson`), publica cada evento en un *topic* de **Apache Kafka** y consume los mensajes desde el mismo *topic* imprimiéndolos por consola.

## Arquitectura y flujo

1. **`UsgsPollerService`**: realiza una petición `GET` al feed `https://earthquake.usgs.gov/earthquakes/feed/v1.0/summary/all_hour.geojson` cada 60 segundos (con un primer disparo al segundo de iniciar).
2. **`EarthquakeProducer`**: envía cada `EarthquakeEvent` serializado en JSON al *topic* `usgs.earthquakes.all-hour`, utilizando el `id` del evento sísmico como **clave (`key`)** para mantener el orden por evento dentro de cada partición.
3. **`EarthquakeConsumer`**: escucha el *topic* mediante `@KafkaListener` y muestra por consola los registros consumidos (`topic`, `partition`, `offset`, `key`, magnitud, ubicación, coordenadas, profundidad y fecha UTC).

## Requisitos previos

- **Java 21** (o superior)
- **Maven 3.9+** (o usar el Maven Wrapper `./mvnw` / `.\mvnw.cmd`)
- **Docker y Docker Compose** (para levantar un broker Kafka local en modo KRaft) o un clúster Kafka ya disponible

## Paso a paso para ejecutar

### 1. Levantar Apache Kafka en local

Desde la raíz del proyecto:

```bash
docker compose up -d

![Captura de pantalla](examen_corriendo.png)

```bash
<img width="1363" height="768" alt="examen_corriendo" src="https://github.com/user-attachments/assets/b8f1fa43-0e93-4f7d-8e1b-4becf93b7590" />
