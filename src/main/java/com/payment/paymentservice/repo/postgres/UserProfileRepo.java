package com.payment.paymentservice.repo.postgres;

import com.payment.paymentservice.model.postgres.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserProfileRepo extends JpaRepository<UserProfile, Long> {

    Optional<UserProfile> findByKeycloakId(String keycloakId);

    Optional<UserProfile> findByEmail(String email);

    boolean existsByKeycloakId(String keycloakId);

    boolean existsByEmail(String email);
}
