package org.grek.inventory.infrastructure.messaging;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration(proxyBeanMethods = false)
public class KafkaTopics {
    @Bean
    NewTopic failedCancellationsTopic() {
        return TopicBuilder.name("orders.cancelled.v1.DLT").partitions(3).replicas(1).build();
    }

    @Bean
    NewTopic failedInputEventsTopic() {
        return TopicBuilder.name("orders.events.v1.DLT").partitions(3).replicas(1).build();
    }

    @Bean
    NewTopic inventoryEventsTopic() {
        return TopicBuilder.name("inventory.events.v1").partitions(3).replicas(1).build();
    }
}
