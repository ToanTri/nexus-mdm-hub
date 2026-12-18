package com.nexusmdm.hub.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    public static final String TOPIC_ASSET_INBOUND = "mdm.asset.inbound";
    public static final String TOPIC_ASSET_DLQ = "mdm.asset.dlq";

    @Bean
    public NewTopic assetInboundTopic() {
        return TopicBuilder.name(TOPIC_ASSET_INBOUND)
                .partitions(1)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic assetDlqTopic() {
        return TopicBuilder.name(TOPIC_ASSET_DLQ)
                .partitions(1)
                .replicas(1)
                .build();
    }
}