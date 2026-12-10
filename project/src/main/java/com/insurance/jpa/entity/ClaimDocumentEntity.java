package com.insurance.jpa.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "claim_documents")
public class ClaimDocumentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "document_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "claim_id", nullable = false)
    private ClaimEntity claim;

    @Column(name = "original_filename", nullable = false, length = 255)
    private String originalFilename;

    @Column(name = "document_type", nullable = false, length = 50)
    private String documentType;

    @Column(name = "file_size_bytes", nullable = false)
    private long fileSizeBytes;

    @Column(name = "uploaded_at", nullable = false)
    private LocalDateTime uploadedAt = LocalDateTime.now();

    protected ClaimDocumentEntity() {}

    public ClaimDocumentEntity(ClaimEntity claim, String originalFilename, String documentType, long fileSizeBytes) {
        this.claim = claim;
        this.originalFilename = originalFilename;
        this.documentType = documentType;
        this.fileSizeBytes = fileSizeBytes;
    }

    public Long getId() { return id; }
    public ClaimEntity getClaim() { return claim; }
    public String getOriginalFilename() { return originalFilename; }
    public String getDocumentType() { return documentType; }
    public long getFileSizeBytes() { return fileSizeBytes; }
    public LocalDateTime getUploadedAt() { return uploadedAt; }
}
