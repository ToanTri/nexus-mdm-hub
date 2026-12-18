package com.nexusmdm.hub.kafka;

import com.nexusmdm.hub.config.KafkaConfig;
import com.nexusmdm.hub.domain.DataQualityAudit;
import com.nexusmdm.hub.dto.AssetIngestRequest;
import com.nexusmdm.hub.repository.DataQualityAuditRepository;
import com.nexusmdm.hub.service.MdmIngestionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AssetKafkaConsumer {

    private final JsonMapper jsonMapper;
    private final MdmIngestionService ingestionService;
    private final DataQualityAuditRepository auditRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @KafkaListener(topics = KafkaConfig.TOPIC_ASSET_INBOUND, groupId = "mdm-sync-group")
    public void consume(String rawPayload) {
        String correlationId = UUID.randomUUID().toString();
        try {
            AssetIngestRequest req = jsonMapper.readValue(rawPayload, AssetIngestRequest.class);
            validateRequiredFields(req);
            var response = ingestionService.ingest(req, correlationId);
            log.info("[cid={}] Kafka consumer processed assetCode={} outcome={}",
                    correlationId, response.assetCode(), response.outcome());
        } catch (Exception ex) {
            log.error("[cid={}] Failed to process Kafka message, routing to DLQ: {}",
                    correlationId, ex.getMessage());

            auditRepository.save(DataQualityAudit.builder()
                    .sourceSystem("KAFKA_INBOUND")
                    .sourceRecordId(correlationId)
                    .status("FAILED_DLQ")
                    .errorReason(ex.getMessage())
                    .rawPayload(rawPayload)
                    .correlationId(correlationId)
                    .build());

            kafkaTemplate.send(KafkaConfig.TOPIC_ASSET_DLQ, correlationId, rawPayload);
        }
    }

    private void validateRequiredFields(AssetIngestRequest req) {
        if (req == null) {
            throw new IllegalArgumentException("Payload is null");
        }
        if (isBlank(req.sourceSystem())) {
            throw new IllegalArgumentException("sourceSystem is required");
        }
        if (isBlank(req.sourceRecordId())) {
            throw new IllegalArgumentException("sourceRecordId is required");
        }
        if (isBlank(req.assetCode())) {
            throw new IllegalArgumentException("assetCode is required");
        }
        if (isBlank(req.assetName())) {
            throw new IllegalArgumentException("assetName is required");
        }
        if (isBlank(req.facilityCode())) {
            throw new IllegalArgumentException("facilityCode is required");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}