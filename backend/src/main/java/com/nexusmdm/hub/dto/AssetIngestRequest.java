package com.nexusmdm.hub.dto;

import jakarta.validation.constraints.NotBlank;

public record AssetIngestRequest(
        @NotBlank(message = "sourceSystem is required")
        String sourceSystem,

        @NotBlank(message = "sourceRecordId is required")
        String sourceRecordId,

        @NotBlank(message = "assetCode is required")
        String assetCode,

        @NotBlank(message = "assetName is required")
        String assetName,

        String category,

        @NotBlank(message = "facilityCode is required")
        String facilityCode,

        String status
) {}