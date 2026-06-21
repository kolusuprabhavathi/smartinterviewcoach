package com.srgec.smartinterviewcoach.repository;  // CORRECT PACKAGE

import com.srgec.smartinterviewcoach.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findByUsername(String username);
    List<User> findByEmailContaining(String query);
    List<User> findByUsernameContainingIgnoreCase(String query);
    boolean existsByEmail(String email);
    boolean existsByUsername(String username);
}