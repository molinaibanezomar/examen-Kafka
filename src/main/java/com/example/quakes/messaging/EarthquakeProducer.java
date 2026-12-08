package com.example.quakes.messaging;

import com.example.quakes.ingestion.EarthquakeEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class EarthquakeProducer {

    private static final Logger log = LoggerFactory.getLogger(EarthquakeProducer.class);

    private final KafkaTemplate<String, EarthquakeEvent> kafkaTemplate;
    private final String topic;

    public EarthquakeProducer(
            KafkaTemplate<String, EarthquakeEvent> kafkaTemplate,
            @Value("${usgs.kafka.topic}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    public void publish(EarthquakeEvent event) {
        kafkaTemplate.send(topic, event.id(), event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Error publicando sismo id={} al topic {}", event.id(), topic, ex);
                    } else if (result != null) {
                        var meta = result.getRecordMetadata();
                        log.debug("Publicado sismo id={} en topic={} partition={} offset={}",
                                event.id(), meta.topic(), meta.partition(), meta.offset());
                    }
                });
    }
}