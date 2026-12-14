package com.stackup.backend.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Table(name = "users_verification")
@Entity
@Getter
@Setter
@NoArgsConstructor
public class UserVerification {

    private static final Integer MAX_ATTEMPTS = 3;
    private static final long EXPRIRATION_TIME = 180;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "hash_code", nullable = false)
    private String hashCode;

    @Column(insertable = false)
    private Integer attempts;

    @Column(nullable = false, name = "code_generations")
    private Integer codeGenerations = 0;

    @Generated(event = EventType.INSERT)
    @Column(name = "generated_at", insertable = false)
    private LocalDateTime generatedAt;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @OneToOne
    @JoinColumn(name = "user_id", unique = true, nullable = false)
    private User user;

    public UserVerification(User user, String hashCode){
        this.user = user;
        reset(hashCode);
    }

    public void reset(String hashCode){
        LocalDateTime now = LocalDateTime.now();

        this.hashCode = hashCode;
        this.attempts = MAX_ATTEMPTS;
        this.generatedAt = now;
        this.expiresAt = now.plusSeconds(EXPRIRATION_TIME);
        this.codeGenerations = this.codeGenerations >= 3 ? 0 : this.codeGenerations + 1;
    }
}