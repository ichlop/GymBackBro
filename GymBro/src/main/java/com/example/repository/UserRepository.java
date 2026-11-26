package com.example.repository;

import com.example.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    List<User> findByFullNameStartingWithIgnoreCase(String fullName);

    User findByUsername(String username);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    java.util.Optional<User> findByEmail(String email);

    List<User> findByFullName(String fullName);

    @Modifying
    @Transactional
    @Query("DELETE FROM User u WHERE u.username = ?1")
    void deleteByUsername(String username);
}
