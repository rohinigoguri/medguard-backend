package com.medgaurd.backend.controller;

import com.medgaurd.backend.model.Claim;
import com.medgaurd.backend.repository.ClaimRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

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
}
