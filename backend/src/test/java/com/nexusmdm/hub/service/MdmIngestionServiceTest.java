package com.nexusmdm.hub.service;

import com.nexusmdm.hub.domain.AssetSourceXref;
import com.nexusmdm.hub.domain.DataQualityAudit;
import com.nexusmdm.hub.domain.GoldenAsset;
import com.nexusmdm.hub.dto.AssetIngestRequest;
import com.nexusmdm.hub.repository.AssetSourceXrefRepository;
import com.nexusmdm.hub.repository.DataQualityAuditRepository;
import com.nexusmdm.hub.repository.GoldenAssetRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MdmIngestionServiceTest {

    @Mock
    private GoldenAssetRepository goldenAssetRepository;

    @Mock
    private AssetSourceXrefRepository xrefRepository;

    @Mock
    private DataQualityAuditRepository auditRepository;

    @Spy
    private DataQualityService dataQualityService = new DataQualityService();

    @InjectMocks
    private MdmIngestionService ingestionService;

    @Test
    void shouldCreateNewGoldenAssetAndWriteAudit() {
        var req = new AssetIngestRequest(
                "REST_API", "API-101", "GEN-200",
                "Backup Generator", "POWER", "hn-f2", "active"
        );
        UUID savedId = UUID.randomUUID();

        when(xrefRepository.findBySourceSystemAndSourceRecordId("REST_API", "API-101"))
                .thenReturn(Optional.empty());
        when(goldenAssetRepository.findByAssetCode("GEN-200"))
                .thenReturn(Optional.empty());
        when(goldenAssetRepository.save(any(GoldenAsset.class))).thenAnswer(inv -> {
            GoldenAsset a = inv.getArgument(0);
            a.setId(savedId);
            return a;
        });

        var response = ingestionService.ingest(req, "cid-123");

        assertEquals("PROCESSED", response.outcome());
        assertEquals(savedId, response.goldenAssetId());
        assertEquals("GEN-200", response.assetCode());
        assertEquals(BigDecimal.valueOf(100), response.qualityScore());
        assertEquals("cid-123", response.correlationId());
        verify(xrefRepository).save(any(AssetSourceXref.class));
        verify(auditRepository).save(any(DataQualityAudit.class));
    }

    @Test
    void shouldSkipDuplicateWhenHashMatches() throws Exception {
        var req = new AssetIngestRequest(
                "LEGACY_ERP", "ERP-001", "PUMP-100",
                "Main Cooling Pump", "MECHANICAL", "HCM-F1", "ACTIVE"
        );
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        String hash = HexFormat.of().formatHex(md.digest(req.toString().getBytes(StandardCharsets.UTF_8)));

        GoldenAsset existingAsset = GoldenAsset.builder()
                .id(UUID.randomUUID())
                .assetCode("PUMP-100")
                .qualityScore(BigDecimal.valueOf(100))
                .build();
        AssetSourceXref existingXref = AssetSourceXref.builder()
                .sourceSystem("LEGACY_ERP")
                .sourceRecordId("ERP-001")
                .goldenAsset(existingAsset)
                .rawHash(hash)
                .build();

        when(xrefRepository.findBySourceSystemAndSourceRecordId("LEGACY_ERP", "ERP-001"))
                .thenReturn(Optional.of(existingXref));

        var response = ingestionService.ingest(req, "cid-dup");

        assertEquals("SKIPPED_DUPLICATE", response.outcome());
        assertEquals(existingAsset.getId(), response.goldenAssetId());
        verify(goldenAssetRepository, never()).save(any());
        verify(auditRepository, never()).save(any());
    }
}