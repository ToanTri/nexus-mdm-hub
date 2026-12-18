package com.nexusmdm.hub.kafka;

import com.nexusmdm.hub.config.KafkaConfig;
import com.nexusmdm.hub.dto.AssetIngestRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

@Slf4j
@Service
@RequiredArgsConstructor
public class AssetKafkaProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final JsonMapper jsonMapper;

    public void sendInbound(AssetIngestRequest request) {
        String key = request.sourceSystem() + ":" + request.sourceRecordId();
        String payload = jsonMapper.writeValueAsString(request);
        kafkaTemplate.send(KafkaConfig.TOPIC_ASSET_INBOUND, key, payload);
        log.info("Published asset event key={} to topic={}", key, KafkaConfig.TOPIC_ASSET_INBOUND);
    }

    public void sendRawToInbound(String key, String rawPayload) {
        kafkaTemplate.send(KafkaConfig.TOPIC_ASSET_INBOUND, key, rawPayload);
        log.info("Published raw event key={} to topic={}", key, KafkaConfig.TOPIC_ASSET_INBOUND);
    }
}