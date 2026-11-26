package com.example.controller;

import com.example.model.Membership;
import com.example.model.MembershipDuration;
import com.example.model.MembershipPackage;
import com.example.model.User;
import com.example.repository.MembershipRepository;
import com.example.service.MembershipService;
import com.example.service.MembershipPackageService;
import com.example.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/memberships")
public class MembershipController {
    
    @GetMapping("/test")
    public String testPage() {
        return "test-memberships";
    }

    private static final Logger log = LoggerFactory.getLogger(MembershipController.class);

    private final MembershipService membershipService;
    private final MembershipPackageService membershipPackageService;
    private final UserService userService;
    private final MembershipRepository membershipRepository;

    public MembershipController(MembershipService membershipService, 
                                MembershipPackageService membershipPackageService,
                                UserService userService,
                                MembershipRepository membershipRepository) {
        this.membershipService = membershipService;
        this.membershipPackageService = membershipPackageService;
        this.userService = userService;
        this.membershipRepository = membershipRepository;
    }

    @PostMapping("/assign")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> assignMembership(@RequestBody MembershipAssignRequest request) {
        log.info("Assigning membership to user: {}, package: {}, durationMonths: {}", 
                 request.userId, request.packageId, request.durationMonths);

        try {
            // Fetch user and package
            User user = userService.findUserById(request.userId);
            if (user == null) {
                return ResponseEntity.badRequest().body("User not found");
            }

            MembershipPackage pkg = membershipPackageService.getPackageById(request.packageId)
                    .orElse(null);
            if (pkg == null) {
                return ResponseEntity.badRequest().body("Package not found");
            }

            // Parse duration from request or use package default
            MembershipDuration duration;
            if (request.durationMonths != null) {
                // Convert months to MembershipDuration enum
                duration = convertMonthsToDuration(request.durationMonths);
            } else {
                // Fallback to package duration
                duration = request.durationMonths != null ? 
                    convertMonthsToDuration(request.durationMonths) :
                    MembershipDuration.valueOf(pkg.getDuration().name());
            }

            log.info("Using duration: {} months", duration.getMonths());

            // Assign membership
            Membership membership = membershipService.assignPackage(user, pkg, 
                    LocalDate.parse(request.startDate), duration);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("membership", membership);
            response.put("message", "Membership assigned successfully for " + duration.getMonths() + " month(s)");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error assigning membership", e);
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    /**
     * Convert months (as integer) to MembershipDuration enum.
     * Supports: 1 (Monthly), 3 (Quarterly), 6 (Semi-Annual), 12 (Annual)
     */
    private MembershipDuration convertMonthsToDuration(Integer months) {
        if (months == null) {
            return MembershipDuration.MONTHLY;
        }
        
        switch(months) {
            case 1:
                return MembershipDuration.MONTHLY;
            case 3:
                return MembershipDuration.QUARTERLY;
            case 6:
                return MembershipDuration.SEMI_ANNUAL;
            case 12:
                return MembershipDuration.ANNUAL;
            default:
                log.warn("Unknown duration months: {}. Defaulting to MONTHLY", months);
                return MembershipDuration.MONTHLY;
        }
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('ADMIN') or @userService.getCurrentUser().id == #userId")
    public ResponseEntity<?> getUserMembership(@PathVariable Long userId) {
        User user = userService.findUserById(userId);
        if (user == null) {
            log.warn("User not found: {}", userId);
            return ResponseEntity.badRequest().body("User not found");
        }

        // Try to get all active memberships for the user
        try {
            java.util.List<Membership> memberships = membershipService.getMembershipsForUser(user);
            log.warn("🔍🔍🔍 Retrieved {} ACTIVE memberships for user: {} (id={})", 
                     memberships != null ? memberships.size() : 0, user.getUsername(), userId);
            
            if (memberships == null || memberships.isEmpty()) {
                log.info("❌ No ACTIVE memberships found for user: {}", user.getUsername());
                log.info("   Checking ALL memberships in database...");
                
                // Debug: check ALL memberships (including inactive)
                java.util.List<Membership> allMemberships = membershipRepository.findAllByUser(user);
                log.info("   Found {} TOTAL memberships (including expired): {}", 
                         allMemberships.size(),
                         allMemberships.stream()
                            .map(m -> m.getId() + ":" + m.getMembershipPackage().getName() + ":" + m.getStatus())
                            .toList());
                
                return ResponseEntity.notFound().build();
            }
            
            // Log each membership details
            memberships.forEach(m -> {
                log.info("  - Membership ID: {}, Package: {}, Status: {}, StartDate: {}, EndDate: {}", 
                         m.getId(), 
                         m.getMembershipPackage().getName(),
                         m.getStatus(),
                         m.getStartDate(),
                         m.getEndDate());
            });
            
            // Always return as array for consistency in frontend
            log.info("✓ Returning {} membership(s) as response for user: {}", memberships.size(), user.getUsername());
            return ResponseEntity.ok(memberships);
        } catch (Exception e) {
            log.error("Error retrieving memberships for user: {}", userId, e);
            // Fallback to old method for backward compatibility
            return membershipService.getMembershipByUser(user)
                    .map(m -> {
                        log.info("Fallback: returning single membership for user: {}", user.getUsername());
                        java.util.List<Membership> list = new java.util.ArrayList<>();
                        list.add(m);
                        return ResponseEntity.ok((Object) list);
                    })
                    .orElse(ResponseEntity.notFound().build());
        }
    }

    @GetMapping("/user/{userId}/debug")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> debugUserMemberships(@PathVariable Long userId) {
        User user = userService.findUserById(userId);
        if (user == null) {
            return ResponseEntity.badRequest().body("User not found");
        }

        log.warn("🔧🔧🔧 DEBUG: Getting ALL memberships for user: {} (id={})", user.getUsername(), userId);
        
        java.util.List<Membership> allMemberships = membershipRepository.findAllByUser(user);
        log.warn("🔧🔧🔧   Found {} memberships total", allMemberships.size());
        
        java.util.Map<String, Object> response = new java.util.HashMap<>();
        response.put("userId", userId);
        response.put("username", user.getUsername());
        response.put("totalMemberships", allMemberships.size());
        
        java.util.List<java.util.Map<String, Object>> membershipList = new java.util.ArrayList<>();
        allMemberships.forEach(m -> {
            java.util.Map<String, Object> mMap = new java.util.HashMap<>();
            mMap.put("id", m.getId());
            mMap.put("packageName", m.getMembershipPackage().getName());
            mMap.put("status", m.getStatus().toString());
            mMap.put("startDate", m.getStartDate().toString());
            mMap.put("endDate", m.getEndDate().toString());
            mMap.put("pilatesVisits", m.getRemainingPilatesVisits());
            mMap.put("groupVisits", m.getRemainingGroupVisits());
            mMap.put("unlimitedGym", m.getMembershipPackage().getUnlimitedOpengym());
            membershipList.add(mMap);
            
            log.warn("🔧🔧🔧   [{}] {} | Status: {} | Dates: {} → {} | Pilates: {} | Group: {} | Gym: {}",
                     m.getId(),
                     m.getMembershipPackage().getName(),
                     m.getStatus(),
                     m.getStartDate(),
                     m.getEndDate(),
                     m.getRemainingPilatesVisits(),
                     m.getRemainingGroupVisits(),
                     m.getMembershipPackage().getUnlimitedOpengym());
        });
        
        response.put("memberships", membershipList);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/current")
    @PreAuthorize("hasRole('ATHLETE') or hasRole('ADMIN')")
    public ResponseEntity<?> getCurrentUserMembership() {
        org.springframework.security.core.Authentication auth = 
                org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        
        User user = userService.findByUsername(username).orElse(null);
        if (user == null) {
            return ResponseEntity.badRequest().body("User not found");
        }

        java.util.List<Membership> memberships = membershipService.getMembershipsForUser(user);
        if (memberships.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(memberships);
    }

    public static class MembershipAssignRequest {
        public Long userId;
        public Long packageId;
        public String startDate;
        public Integer durationMonths;

        public MembershipAssignRequest() {}

        public MembershipAssignRequest(Long userId, Long packageId, String startDate) {
            this.userId = userId;
            this.packageId = packageId;
            this.startDate = startDate;
            this.durationMonths = 1; // Default to 1 month
        }

        public MembershipAssignRequest(Long userId, Long packageId, String startDate, Integer durationMonths) {
            this.userId = userId;
            this.packageId = packageId;
            this.startDate = startDate;
            this.durationMonths = durationMonths != null ? durationMonths : 1;
        }
    }
}
