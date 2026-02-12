package com.payment.paymentservice.controller;

import com.payment.paymentservice.dto.UserDto;
import com.payment.paymentservice.model.postgres.UserProfile;
import com.payment.paymentservice.sevice.UserProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserProfileService userProfileService;

    public UserController(UserProfileService userProfileService) {
        this.userProfileService = userProfileService;
    }

    @PostMapping
    public ResponseEntity<UserProfile> createUser(@Valid @RequestBody UserDto userDto) {
        UserProfile createdUser = userProfileService.createUserProfile(userDto);
        return new ResponseEntity<>(createdUser, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserProfile> getUserById(@PathVariable Long id) {
        UserProfile user = userProfileService.getUserProfileById(id);
        return ResponseEntity.ok(user);
    }

    @GetMapping("/keycloak/{keycloakId}")
    public ResponseEntity<UserProfile> getUserByKeycloakId(@PathVariable String keycloakId) {
        UserProfile user = userProfileService.getUserProfileByKeycloakId(keycloakId);
        return ResponseEntity.ok(user);
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<UserProfile> getUserByEmail(@PathVariable String email) {
        UserProfile user = userProfileService.getUserProfileByEmail(email);
        return ResponseEntity.ok(user);
    }

    @GetMapping
    public ResponseEntity<List<UserProfile>> getAllUsers() {
        List<UserProfile> users = userProfileService.getAllUserProfiles();
        return ResponseEntity.ok(users);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserProfile> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserDto userDto) {
        UserProfile updatedUser = userProfileService.updateUserProfile(id, userDto);
        return ResponseEntity.ok(updatedUser);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userProfileService.deleteUserProfile(id);
        return ResponseEntity.noContent().build();
    }
}
