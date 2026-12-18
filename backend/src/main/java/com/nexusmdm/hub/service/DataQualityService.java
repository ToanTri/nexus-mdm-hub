package com.nexusmdm.hub.service;

import com.nexusmdm.hub.dto.AssetIngestRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class DataQualityService {

    public record QualityResult(BigDecimal score, List<String> warnings) {}

    public QualityResult evaluate(AssetIngestRequest req) {
        int score = 100;
        List<String> warnings = new ArrayList<>();

        if (req.category() == null || req.category().isBlank()) {
            score -= 15;
            warnings.add("Missing optional field: category (-15)");
        }
        if (req.status() == null || req.status().isBlank()) {
            score -= 10;
            warnings.add("Missing status, defaulted to ACTIVE (-10)");
        }
        if (req.assetName() != null && req.assetName().trim().length() < 3) {
            score -= 20;
            warnings.add("Asset name is too short (< 3 chars) (-20)");
        }

        return new QualityResult(BigDecimal.valueOf(Math.max(score, 0)), warnings);
    }
}