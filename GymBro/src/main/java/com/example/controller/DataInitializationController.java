package com.example.controller;

import com.example.model.*;
import com.example.repository.MembershipRepository;
import com.example.repository.MembershipPackageRepository;
import com.example.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Admin-only endpoint for initializing test data
 */
@RestController
@RequestMapping("/api/admin/init")
@PreAuthorize("hasRole('ADMIN')")
public class DataInitializationController {

    private static final Logger log = LoggerFactory.getLogger(DataInitializationController.class);

    private final UserRepository userRepository;
    private final MembershipPackageRepository membershipPackageRepository;
    private final MembershipRepository membershipRepository;

    public DataInitializationController(UserRepository userRepository,
                                        MembershipPackageRepository membershipPackageRepository,
                                        MembershipRepository membershipRepository) {
        this.userRepository = userRepository;
        this.membershipPackageRepository = membershipPackageRepository;
        this.membershipRepository = membershipRepository;
    }

    @PostMapping("/create-default-packages")
    public ResponseEntity<?> createDefaultPackages() {
        log.info("Creating default membership packages");
        
        try {
            // Pilates Only packages
            createPackageIfNotExists("Pilates 4 Visits/Month", MembershipType.PILATES_ONLY, 
                    MembershipDuration.MONTHLY, BigDecimal.valueOf(50), 4, null, false, 
                    "4 Pilates sessions per month");
            
            createPackageIfNotExists("Pilates 8 Visits/Month", MembershipType.PILATES_ONLY, 
                    MembershipDuration.MONTHLY, BigDecimal.valueOf(90), 8, null, false, 
                    "8 Pilates sessions per month");
            
            // Group Personal packages
            createPackageIfNotExists("Group Personal 4 Visits/Month", MembershipType.GROUP_PERSONAL_ONLY, 
                    MembershipDuration.MONTHLY, BigDecimal.valueOf(60), null, 4, false, 
                    "4 Group Personal sessions per month");
            
            createPackageIfNotExists("Group Personal 8 Visits/Month", MembershipType.GROUP_PERSONAL_ONLY, 
                    MembershipDuration.MONTHLY, BigDecimal.valueOf(110), null, 8, false, 
                    "8 Group Personal sessions per month");
            
            // Combo packages
            createPackageIfNotExists("Pilates 8 + Group 8 + Unlimited Gym", MembershipType.PILATES_GROUP_OPENGYM, 
                    MembershipDuration.MONTHLY, BigDecimal.valueOf(150), 8, 8, true, 
                    "8 Pilates + 8 Group Personal + Unlimited OpenGym per month");
            
            createPackageIfNotExists("Pilates 8 + Unlimited Gym", MembershipType.PILATES_OPENGYM, 
                    MembershipDuration.MONTHLY, BigDecimal.valueOf(120), 8, null, true, 
                    "8 Pilates + Unlimited OpenGym per month");
            
            createPackageIfNotExists("Unlimited OpenGym", MembershipType.OPENGYM_ONLY, 
                    MembershipDuration.MONTHLY, BigDecimal.valueOf(40), null, null, true, 
                    "Unlimited OpenGym access per month");
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "Default packages created successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error creating default packages", e);
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    @PostMapping("/assign-memberships-to-existing-athletes")
    public ResponseEntity<?> assignMembershipsToExistingAthletes() {
        log.info("Assigning memberships to existing athletes");
        
        try {
            // Get all users
            List<User> users = userRepository.findAll();
            int assignedCount = 0;
            
            for (User user : users) {
                // Skip if already has a membership
                if (membershipRepository.findByUser(user).isPresent()) {
                    log.info("User {} already has a membership, skipping", user.getUsername());
                    continue;
                }
                
                // Get a random package
                MembershipPackage randomPackage = getRandomPackage();
                if (randomPackage == null) {
                    log.warn("No packages found, creating default packages first");
                    createDefaultPackages();
                    randomPackage = getRandomPackage();
                }
                
                if (randomPackage != null) {
                    // Create membership with 5 visits for each type
                    MembershipPackage customPackage = new MembershipPackage();
                    customPackage.setName(randomPackage.getName() + " (Temp)");
                    customPackage.setMembershipType(randomPackage.getMembershipType());
                    customPackage.setDuration(randomPackage.getDuration());
                    customPackage.setPrice(randomPackage.getPrice());
                    customPackage.setPilatesVisits(5); // Always 5 for test data
                    customPackage.setGroupPersonalVisits(5); // Always 5 for test data
                    customPackage.setUnlimitedOpengym(true); // Always unlimited
                    customPackage.setDescription("Test membership");
                    
                    // Create and save the membership
                    LocalDate today = LocalDate.now();
                    LocalDate endDate = today.plusMonths(1);
                    
                    Membership membership = new Membership(user, customPackage, today, endDate);
                    membershipRepository.save(membership);
                    
                    assignedCount++;
                    log.info("Assigned membership to user: {}", user.getUsername());
                }
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Memberships assigned successfully");
            response.put("assignedCount", assignedCount);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error assigning memberships", e);
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    private void createPackageIfNotExists(String name, MembershipType type, MembershipDuration duration,
                                         BigDecimal price, Integer pilatesVisits, Integer groupVisits,
                                         Boolean unlimitedGym, String description) {
        if (membershipPackageRepository.findByName(name) == null) {
            MembershipPackage pkg = new MembershipPackage(name, type, duration, price, 
                    pilatesVisits, groupVisits, unlimitedGym, description);
            membershipPackageRepository.save(pkg);
            log.info("Created package: {}", name);
        }
    }

    private MembershipPackage getRandomPackage() {
        List<MembershipPackage> packages = membershipPackageRepository.findByActive(true);
        if (packages.isEmpty()) {
            return null;
        }
        return packages.get((int) (Math.random() * packages.size()));
    }
}
