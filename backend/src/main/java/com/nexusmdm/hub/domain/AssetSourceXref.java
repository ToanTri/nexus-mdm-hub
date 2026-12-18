package com.nexusmdm.hub.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
    name = "asset_source_xref",
    uniqueConstraints = @UniqueConstraint(
        name = "uq_source_system_record",
        columnNames = {"source_system", "source_record_id"}
    )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssetSourceXref {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "golden_asset_id", nullable = false)
    private GoldenAsset goldenAsset;

    @Column(name = "source_system", nullable = false, length = 50)
    private String sourceSystem;

    @Column(name = "source_record_id", nullable = false, length = 128)
    private String sourceRecordId;

    @Column(name = "raw_hash", nullable = false, length = 64)
    private String rawHash;

    @Column(name = "last_synced_at", nullable = false)
    private LocalDateTime lastSyncedAt;

    @PrePersist
    @PreUpdate
    void onSync() {
        this.lastSyncedAt = LocalDateTime.now();
    }
}
