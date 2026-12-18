package com.nexusmdm.hub.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record AssetIngestResponse(
        String outcome,
        UUID goldenAssetId,
        String assetCode,
        BigDecimal qualityScore,
        String correlationId,
        String message
) {}