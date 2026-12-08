package com.example.quakes.ingestion;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record UsgsGeoJsonResponse(List<Feature> features) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Feature(
            String id,
            Properties properties,
            Geometry geometry
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Properties(
            Double mag,
            String place,
            Long time,
            String url
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Geometry(
            List<Double> coordinates
    ) {}
}