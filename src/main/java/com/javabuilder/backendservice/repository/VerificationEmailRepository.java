package com.javabuilder.backendservice.repository;

import com.javabuilder.backendservice.entity.VerificationEmail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface VerificationEmailRepository extends JpaRepository<VerificationEmail, Long> {
    Optional<VerificationEmail> findByToken(String token);

    @Query("select v from VerificationEmail v where v.expiryDate <= :now")
    List<VerificationEmail> findAllExpiredToken(Instant now);
}
