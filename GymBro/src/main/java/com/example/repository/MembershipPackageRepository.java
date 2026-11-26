package com.example.repository;

import com.example.model.MembershipDuration;
import com.example.model.MembershipPackage;
import com.example.model.MembershipType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MembershipPackageRepository extends JpaRepository<MembershipPackage, Long> {
    List<MembershipPackage> findByActive(Boolean active);
    List<MembershipPackage> findByMembershipType(MembershipType membershipType);
    List<MembershipPackage> findByDuration(MembershipDuration duration);
    List<MembershipPackage> findByMembershipTypeAndDuration(MembershipType membershipType, MembershipDuration duration);
    MembershipPackage findByName(String name);
}
