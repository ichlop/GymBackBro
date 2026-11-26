package com.example.service;

import com.example.model.MembershipDuration;
import com.example.model.MembershipPackage;
import com.example.model.MembershipType;
import com.example.repository.MembershipPackageRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class MembershipPackageServiceImpl implements MembershipPackageService {

    private static final Logger log = LoggerFactory.getLogger(MembershipPackageServiceImpl.class);

    private final MembershipPackageRepository membershipPackageRepository;

    public MembershipPackageServiceImpl(MembershipPackageRepository membershipPackageRepository) {
        this.membershipPackageRepository = membershipPackageRepository;
    }

    @Override
    @Transactional
    public MembershipPackage createPackage(MembershipPackage membershipPackage) {
        log.info("Creating membership package: {}", membershipPackage.getName());
        return membershipPackageRepository.save(membershipPackage);
    }

    @Override
    public Optional<MembershipPackage> getPackageById(Long id) {
        return membershipPackageRepository.findById(id);
    }

    @Override
    public List<MembershipPackage> getAllPackages() {
        return membershipPackageRepository.findAll();
    }

    @Override
    public List<MembershipPackage> getActivePackages() {
        return membershipPackageRepository.findByActive(true);
    }

    @Override
    @Transactional
    public MembershipPackage updatePackage(Long id, MembershipPackage membershipPackage) {
        log.info("Updating membership package: {}", id);
        membershipPackage.setId(id);
        return membershipPackageRepository.save(membershipPackage);
    }

    @Override
    @Transactional
    public void deletePackage(Long id) {
        log.info("Deleting membership package: {}", id);
        membershipPackageRepository.deleteById(id);
    }

    @Override
    public List<MembershipPackage> getPackagesByType(MembershipType membershipType) {
        return membershipPackageRepository.findByMembershipType(membershipType);
    }

    @Override
    public List<MembershipPackage> getPackagesByDuration(MembershipDuration duration) {
        return membershipPackageRepository.findByDuration(duration);
    }

    @Override
    public List<MembershipPackage> getPackagesByTypeAndDuration(MembershipType membershipType, MembershipDuration duration) {
        return membershipPackageRepository.findByMembershipTypeAndDuration(membershipType, duration);
    }

    @Override
    public Optional<MembershipPackage> getPackageByName(String name) {
        return Optional.ofNullable(membershipPackageRepository.findByName(name));
    }

    @Override
    @Transactional
    public void activatePackage(Long id) {
        log.info("Activating membership package: {}", id);
        Optional<MembershipPackage> pkg = membershipPackageRepository.findById(id);
        pkg.ifPresent(p -> {
            p.setActive(true);
            membershipPackageRepository.save(p);
        });
    }

    @Override
    @Transactional
    public void deactivatePackage(Long id) {
        log.info("Deactivating membership package: {}", id);
        Optional<MembershipPackage> pkg = membershipPackageRepository.findById(id);
        pkg.ifPresent(p -> {
            p.setActive(false);
            membershipPackageRepository.save(p);
        });
    }
}
