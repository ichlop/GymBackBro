package com.example.service;

import com.example.model.MembershipDuration;
import com.example.model.MembershipPackage;
import com.example.model.MembershipType;

import java.util.List;
import java.util.Optional;

/**
 * Service interface για τη διαχείριση των membership packages
 */
public interface MembershipPackageService {
    
    // CRUD
    MembershipPackage createPackage(MembershipPackage membershipPackage);
    Optional<MembershipPackage> getPackageById(Long id);
    List<MembershipPackage> getAllPackages();
    List<MembershipPackage> getActivePackages();
    MembershipPackage updatePackage(Long id, MembershipPackage membershipPackage);
    void deletePackage(Long id);
    
    // Search
    List<MembershipPackage> getPackagesByType(MembershipType membershipType);
    List<MembershipPackage> getPackagesByDuration(MembershipDuration duration);
    List<MembershipPackage> getPackagesByTypeAndDuration(MembershipType membershipType, MembershipDuration duration);
    Optional<MembershipPackage> getPackageByName(String name);
    
    // Status
    void activatePackage(Long id);
    void deactivatePackage(Long id);
}
