package com.nexusmdm.hub.service;

import com.nexusmdm.hub.domain.AssetSourceXref;
import com.nexusmdm.hub.domain.DataQualityAudit;
import com.nexusmdm.hub.domain.GoldenAsset;
import com.nexusmdm.hub.dto.AssetIngestRequest;
import com.nexusmdm.hub.dto.AssetIngestResponse;
import com.nexusmdm.hub.repository.AssetSourceXrefRepository;
import com.nexusmdm.hub.repository.DataQualityAuditRepository;
import com.nexusmdm.hub.repository.GoldenAssetRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class MdmIngestionService {

    private final GoldenAssetRepository goldenAssetRepository;
    private final AssetSourceXrefRepository xrefRepository;
    private final DataQualityAuditRepository auditRepository;
    private final DataQualityService dataQualityService;

    @Transactional
    public AssetIngestResponse ingest(AssetIngestRequest req, String correlationId) {
        String cid = (correlationId != null && !correlationId.isBlank())
                ? correlationId
                : UUID.randomUUID().toString();

        String rawPayload = req.toString();
        String rawHash = sha256(rawPayload);

        // Kiểm tra Idempotency: nếu bản ghi nguồn đã tồn tại và hash không đổi -> bỏ qua
        Optional<AssetSourceXref> existingXref = xrefRepository
                .findBySourceSystemAndSourceRecordId(req.sourceSystem().trim(), req.sourceRecordId().trim());

        if (existingXref.isPresent() && existingXref.get().getRawHash().equals(rawHash)) {
            GoldenAsset existing = existingXref.get().getGoldenAsset();
            log.info("[cid={}] Duplicate payload ignored for {}/{}", cid, req.sourceSystem(), req.sourceRecordId());
            return new AssetIngestResponse(
                    "SKIPPED_DUPLICATE",
                    existing.getId(),
                    existing.getAssetCode(),
                    existing.getQualityScore(),
                    cid,
                    "Identical record already synced (idempotent)"
            );
        }

        // Chấm điểm chất lượng dữ liệu
        DataQualityService.QualityResult dq = dataQualityService.evaluate(req);
        String normalizedStatus = (req.status() == null || req.status().isBlank())
                ? "ACTIVE"
                : req.status().trim().toUpperCase();

        // Tìm hoặc tạo Golden Record
        GoldenAsset asset = goldenAssetRepository.findByAssetCode(req.assetCode().trim())
                .orElseGet(() -> GoldenAsset.builder()
                        .assetCode(req.assetCode().trim())
                        .build());

        asset.setAssetName(req.assetName().trim());
        asset.setCategory(req.category() != null ? req.category().trim() : null);
        asset.setFacilityCode(req.facilityCode().trim().toUpperCase());
        asset.setStatus(normalizedStatus);
        asset.setQualityScore(dq.score());

        GoldenAsset savedAsset = goldenAssetRepository.save(asset);

        // Cập nhật bảng Crosswalk (asset_source_xref)
        AssetSourceXref xref = existingXref.orElseGet(() -> AssetSourceXref.builder()
                .sourceSystem(req.sourceSystem().trim())
                .sourceRecordId(req.sourceRecordId().trim())
                .build());
        xref.setGoldenAsset(savedAsset);
        xref.setRawHash(rawHash);
        xrefRepository.save(xref);

        // Ghi Audit Log
        String auditStatus = dq.warnings().isEmpty() ? "PROCESSED" : "PROCESSED_WITH_WARNINGS";
        String warningText = dq.warnings().isEmpty() ? null : String.join("; ", dq.warnings());
        auditRepository.save(DataQualityAudit.builder()
                .sourceSystem(req.sourceSystem().trim())
                .sourceRecordId(req.sourceRecordId().trim())
                .status(auditStatus)
                .errorReason(warningText)
                .rawPayload(rawPayload)
                .correlationId(cid)
                .build());

        log.info("[cid={}] Synced golden_asset={} score={}", cid, savedAsset.getAssetCode(), dq.score());
        return new AssetIngestResponse(
                auditStatus,
                savedAsset.getId(),
                savedAsset.getAssetCode(),
                dq.score(),
                cid,
                dq.warnings().isEmpty() ? "Golden record synced successfully" : warningText
        );
    }

    private String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm not available", e);
        }
    }
}