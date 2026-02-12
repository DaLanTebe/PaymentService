package com.payment.paymentservice.sevice;

import com.payment.paymentservice.dto.UserDto;
import com.payment.paymentservice.model.postgres.UserProfile;
import java.util.List;

public interface UserProfileService {

    UserProfile createUserProfile(UserDto userDto);

    UserProfile getUserProfileById(Long id);

    UserProfile getUserProfileByKeycloakId(String keycloakId);

    UserProfile getUserProfileByEmail(String email);

    List<UserProfile> getAllUserProfiles();

    UserProfile updateUserProfile(Long id, UserDto userDto);

    void deleteUserProfile(Long id);

    boolean existsByKeycloakId(String keycloakId);

    boolean existsByEmail(String email);
}
