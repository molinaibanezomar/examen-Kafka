package com.example.quakes.ingestion;

import com.example.quakes.messaging.EarthquakeProducer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.List;

@Service
public class UsgsPollerService {

    private static final Logger log = LoggerFactory.getLogger(UsgsPollerService.class);

    private final RestClient restClient;
    private final EarthquakeProducer producer;
    private final String feedUrl;

    public UsgsPollerService(
            EarthquakeProducer producer,
            @Value("${usgs.feed.url}") String feedUrl) {
        this.restClient = RestClient.create();
        this.producer = producer;
        this.feedUrl = feedUrl;
    }

    @Scheduled(
            initialDelayString = "1000",
            fixedDelayString = "${usgs.feed.poll-interval-ms:60000}"
    )
    public void pollAndPublish() {
        log.info("Consultando feed USGS: {}", feedUrl);
        UsgsGeoJsonResponse response = restClient.get()
                .uri(feedUrl)
                .retrieve()
                .body(UsgsGeoJsonResponse.class);

        if (response == null || response.features() == null) {
            log.warn("Respuesta vacía o sin features desde USGS");
            return;
        }

        int count = 0;
        for (UsgsGeoJsonResponse.Feature feature : response.features()) {
            EarthquakeEvent event = toEvent(feature);
            if (event != null) {
                producer.publish(event);
                count++;
            }
        }
        log.info("Se enviaron {} eventos sísmicos a Kafka", count);
    }

    private EarthquakeEvent toEvent(UsgsGeoJsonResponse.Feature feature) {
        if (feature == null || feature.id() == null) {
            return null;
        }

        var props = feature.properties();
        var geom = feature.geometry();
        List<Double> coords = (geom != null) ? geom.coordinates() : null;

        Double lon = (coords != null && coords.size() > 0) ? coords.get(0) : null;
        Double lat = (coords != null && coords.size() > 1) ? coords.get(1) : null;
        Double depth = (coords != null && coords.size() > 2) ? coords.get(2) : null;

        Long timeMs = (props != null) ? props.time() : null;
        Instant timeUtc = (timeMs != null) ? Instant.ofEpochMilli(timeMs) : null;

        return new EarthquakeEvent(
                feature.id(),
                props != null ? props.mag() : null,
                props != null ? props.place() : null,
                timeMs,
                timeUtc,
                lon,
                lat,
                depth,
                props != null ? props.url() : null
        );
    }
}