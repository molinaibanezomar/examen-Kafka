package com.example.quakes.messaging;

import com.example.quakes.ingestion.EarthquakeEvent;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class EarthquakeConsumer {

    @KafkaListener(
            topics = "${usgs.kafka.topic}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consume(ConsumerRecord<String, EarthquakeEvent> record) {
        EarthquakeEvent eq = record.value();
        System.out.printf(
                "[KAFKA CONSUMED] topic=%s partition=%d offset=%d key=%s | mag=%.1f | place=\"%s\" | coords=(%.4f, %.4f, depth=%.2f km) | time=%s%n",
                record.topic(),
                record.partition(),
                record.offset(),
                record.key(),
                eq.magnitude() != null ? eq.magnitude() : 0.0,
                eq.place(),
                eq.latitude() != null ? eq.latitude() : 0.0,
                eq.longitude() != null ? eq.longitude() : 0.0,
                eq.depthKm() != null ? eq.depthKm() : 0.0,
                eq.eventTimeUtc()
        );
    }
}