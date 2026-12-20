package com.medgaurd.backend.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "claims")
@Data
public class Claim {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String patientName;
    private String policyNumber;
    private String hospitalName;
    private String diagnosis;
    private Double claimedAmount;

    // Status: SUBMITTED, UNDER_REVIEW, APPROVED, REJECTED
    private String status = "SUBMITTED";

    //documenturl to store the URL of the uploaded document
    private String documentUrl;

    public String getDocumentUrl() {
        return documentUrl;
    }

    public void setDocumentUrl(String documentUrl) {
        this.documentUrl = documentUrl;
    }

    private Double fraudRiskScore;

    @Column(length = 1000)
    private String aiSummary;

    private LocalDateTime submittedAt = LocalDateTime.now();
}
