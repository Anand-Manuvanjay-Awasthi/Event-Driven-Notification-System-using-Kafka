package com.notifysys.notificationservice.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    @Value("${kafka.topics.user-created}")
    private String userCreatedTopic;

    @Value("${kafka.topics.order-placed}")
    private String orderPlacedTopic;

    @Value("${kafka.topics.user-created-dlt}")
    private String userCreatedDlt;

    @Value("${kafka.topics.order-placed-dlt}")
    private String orderPlacedDlt;

    @Bean
    public NewTopic userCreatedTopic() {
        return TopicBuilder.name(userCreatedTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic orderPlacedTopic() {
        return TopicBuilder.name(orderPlacedTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic userCreatedDltTopic() {
        return TopicBuilder.name(userCreatedDlt)
                .partitions(1)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic orderPlacedDltTopic() {
        return TopicBuilder.name(orderPlacedDlt)
                .partitions(1)
                .replicas(1)
                .build();
    }
}
