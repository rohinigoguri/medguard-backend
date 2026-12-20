package com.medgaurd.backend.controller;

import com.medgaurd.backend.model.Claim;
import com.medgaurd.backend.repository.ClaimRepository;
import com.medgaurd.backend.service.FileUploadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/claims")
@CrossOrigin(origins = "*")
public class ClaimController {

    @Autowired
    private ClaimRepository claimRepository;

    @PostMapping
    public Claim submitClaim(@RequestBody Claim claim) {
        claim.setStatus("SUBMITTED");
        return claimRepository.save(claim);
    }

    @GetMapping
    public List<Claim> getAllClaims() {
        return claimRepository.findAll();
    }

    @PutMapping("/{id}/decision")
    public Claim updateDecision(@PathVariable Long id, @RequestParam String status) {
        Claim claim = claimRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Claim not found"));
        claim.setStatus(status.toUpperCase());
        return claimRepository.save(claim);
    }

    @Autowired
    private FileUploadService fileUploadService;

    @PostMapping("/upload")
    public ResponseEntity<?> submitClaimWithDocument(
            @RequestParam("patientName") String patientName,
            @RequestParam("diagnosis") String diagnosis,
            @RequestParam("claimedAmount") Double claimedAmount,
            @RequestParam("file") MultipartFile file) {

        try {
            // 1. Upload PDF/Image to Cloudinary and get secure URL
            String fileUrl = fileUploadService.uploadMedicalDocument(file);

            // 2. Save claim details + file URL to Neon PostgreSQL
            Claim claim = new Claim();
            claim.setPatientName(patientName);
            claim.setDiagnosis(diagnosis);
            claim.setClaimedAmount(claimedAmount);
            claim.setStatus("SUBMITTED");
            claim.setDocumentUrl(fileUrl);

            Claim savedClaim = claimRepository.save(claim);
            return ResponseEntity.ok(savedClaim);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Upload failed: " + e.getMessage());
        }
    }
}
