package com.example.quakes.ingestion;

import java.time.Instant;

public record EarthquakeEvent(
        String id,
        Double magnitude,
        String place,
        Long eventTimeMs,
        Instant eventTimeUtc,
        Double longitude,
        Double latitude,
        Double depthKm,
        String detailUrl
) {}