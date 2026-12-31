package com.javabuilder.backendservice.repository;

import com.javabuilder.backendservice.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.Set;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByEmail(String email);

    Optional<User> findByEmail(String email);

    @Query("select r.name from User u join u.userHasRoles uhr join uhr.role r where u.id =:userId")
    Set<String> findRolesByUserId(Long userId);
}
