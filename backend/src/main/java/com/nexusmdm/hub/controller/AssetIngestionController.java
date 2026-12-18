package com.nexusmdm.hub.controller;

import com.nexusmdm.hub.domain.GoldenAsset;
import com.nexusmdm.hub.dto.AssetIngestRequest;
import com.nexusmdm.hub.dto.AssetIngestResponse;
import com.nexusmdm.hub.repository.GoldenAssetRepository;
import com.nexusmdm.hub.service.MdmIngestionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/assets")
@RequiredArgsConstructor
public class AssetIngestionController {

    private final MdmIngestionService ingestionService;
    private final GoldenAssetRepository goldenAssetRepository;

    @PostMapping("/ingest")
    public ResponseEntity<AssetIngestResponse> ingest(
            @Valid @RequestBody AssetIngestRequest request,
            @RequestHeader(value = "X-Correlation-Id", required = false) String correlationId
    ) {
        return ResponseEntity.ok(ingestionService.ingest(request, correlationId));
    }

    @GetMapping
    public ResponseEntity<?> listAll() {
        var assets = goldenAssetRepository.findAllWithXrefs();
        var result = assets.stream()
                .map(a -> Map.<String, Object>of(
                        "id", a.getId(),
                        "assetCode", a.getAssetCode(),
                        "assetName", a.getAssetName(),
                        "category", a.getCategory() != null ? a.getCategory() : "",
                        "facilityCode", a.getFacilityCode(),
                        "status", a.getStatus(),
                        "qualityScore", a.getQualityScore(),
                        "sourceCount", a.getSourceXrefs().size()
                ))
                .toList();
        return ResponseEntity.ok(result);
    }
}