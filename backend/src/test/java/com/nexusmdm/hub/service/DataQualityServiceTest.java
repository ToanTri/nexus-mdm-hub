package com.nexusmdm.hub.service;

import com.nexusmdm.hub.dto.AssetIngestRequest;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class DataQualityServiceTest {

    private final DataQualityService service = new DataQualityService();

    @Test
    void shouldReturnPerfectScoreWhenAllFieldsValid() {
        var req = new AssetIngestRequest(
                "SAP_ERP", "SAP-001", "PUMP-01",
                "Main Cooling Pump", "MECHANICAL", "HCM-F1", "ACTIVE"
        );

        var result = service.evaluate(req);

        assertEquals(BigDecimal.valueOf(100), result.score());
        assertTrue(result.warnings().isEmpty());
    }

    @Test
    void shouldDeductScoreWhenCategoryAndStatusMissing() {
        var req = new AssetIngestRequest(
                "LEGACY_ERP", "ERP-001", "PUMP-100",
                "Main Cooling Pump", null, "hcm-f1", " "
        );

        var result = service.evaluate(req);

        assertEquals(BigDecimal.valueOf(75), result.score());
        assertEquals(2, result.warnings().size());
    }

    @Test
    void shouldDeductScoreWhenAssetNameTooShort() {
        var req = new AssetIngestRequest(
                "REST_API", "API-009", "VL-1",
                "AB", "VALVE", "HN-F2", "ACTIVE"
        );

        var result = service.evaluate(req);

        assertEquals(BigDecimal.valueOf(80), result.score());
        assertEquals(1, result.warnings().size());
    }
}