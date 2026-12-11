package com.stackup.backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.stackup.backend.entity.UserVerification;

public interface UserVerificationRepository extends JpaRepository<UserVerification, Long> {
    Optional<UserVerification> findFirstByUserIdOrderByIdDesc(Long id);
    Optional<UserVerification> findByUserId(Long id);
}
