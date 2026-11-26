package com.example.controller;

import com.example.model.MembershipPackage;
import com.example.service.MembershipPackageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/membership-packages")
@PreAuthorize("hasRole('ADMIN')")
public class MembershipPackageController {

    private static final Logger log = LoggerFactory.getLogger(MembershipPackageController.class);
    private final MembershipPackageService membershipPackageService;

    public MembershipPackageController(MembershipPackageService membershipPackageService) {
        this.membershipPackageService = membershipPackageService;
    }

    @PostMapping
    public ResponseEntity<MembershipPackage> createPackage(@RequestBody MembershipPackage membershipPackage) {
        log.info("Creating membership package: {}", membershipPackage.getName());
        MembershipPackage created = membershipPackageService.createPackage(membershipPackage);
        return ResponseEntity.ok(created);
    }

    @GetMapping
    public ResponseEntity<List<MembershipPackage>> getAllPackages() {
        return ResponseEntity.ok(membershipPackageService.getAllPackages());
    }

    @GetMapping("/active")
    public ResponseEntity<List<MembershipPackage>> getActivePackages() {
        return ResponseEntity.ok(membershipPackageService.getActivePackages());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MembershipPackage> getPackageById(@PathVariable Long id) {
        return membershipPackageService.getPackageById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<MembershipPackage> updatePackage(@PathVariable Long id, @RequestBody MembershipPackage membershipPackage) {
        log.info("Updating membership package: {}", id);
        MembershipPackage updated = membershipPackageService.updatePackage(id, membershipPackage);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePackage(@PathVariable Long id) {
        log.info("Deleting membership package: {}", id);
        membershipPackageService.deletePackage(id);
        return ResponseEntity.noContent().build();
    }
}
