package com.ravcube.jcube.test.kafka;

import com.ravcube.jcube.test.awaitility.Eventually;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Properties;
import java.util.UUID;
import java.util.function.Predicate;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;

public final class KafkaTestMessages {

    private KafkaTestMessages() {
    }

    public static String header(ConsumerRecord<?, ?> record, String name) {
        var header = record.headers().lastHeader(name);
        if (header == null) {
            throw new AssertionError("Missing Kafka header " + name);
        }
        return new String(header.value(), StandardCharsets.UTF_8);
    }

    public static ConsumerRecord<String, String> await(String bootstrapServers, String topic,
                                                        Predicate<ConsumerRecord<String, String>> matches) {
        Properties properties = new Properties();
        properties.put("bootstrap.servers", bootstrapServers);
        properties.put("group.id", "test-" + UUID.randomUUID());
        properties.put("auto.offset.reset", "earliest");
        properties.put("key.deserializer", StringDeserializer.class.getName());
        properties.put("value.deserializer", StringDeserializer.class.getName());
        try (KafkaConsumer<String, String> consumer = new KafkaConsumer<>(properties)) {
            consumer.subscribe(List.of(topic));
            return Eventually.untilSucceeds(Duration.ofSeconds(45), Duration.ofMillis(250), () -> {
                for (ConsumerRecord<String, String> record : consumer.poll(Duration.ofMillis(250))) {
                    if (record.value() != null && matches.test(record)) {
                        return record;
                    }
                }
                throw new AssertionError("No matching Kafka record on " + topic);
            });
        }
    }
}
