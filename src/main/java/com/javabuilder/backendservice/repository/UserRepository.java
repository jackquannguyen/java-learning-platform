package com.javabuilder.backendservice.repository;

import com.javabuilder.backendservice.entity.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.Set;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByEmail(String email);

    Optional<User> findByEmail(String email);

    @Query("SELECT r.name FROM User u JOIN u.userHasRoles uhr JOIN uhr.role r WHERE u.id = :userId")
    Set<String> findRolesByUserId(Long userId);
}
