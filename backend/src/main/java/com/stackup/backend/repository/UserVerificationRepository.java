package com.stackup.backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.stackup.backend.entity.UserVerification;

import jakarta.persistence.LockModeType;

public interface UserVerificationRepository extends JpaRepository<UserVerification, Long> {
    Optional<UserVerification> findFirstByUserIdOrderByIdDesc(Long id);

    Optional<UserVerification> findByUserId(Long userid);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT uv FROM UserVerification uv WHERE uv.user.id = :userId")
    Optional<UserVerification> findByUserIdForUpdate(@Param("userId") Long userId);
}
