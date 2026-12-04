package com.alumniconnect.controller;

import com.alumniconnect.dto.ProfileDto;
import com.alumniconnect.dto.UpdateProfileRequest;
import com.alumniconnect.dto.UserSummaryDto;
import com.alumniconnect.security.SecurityUtils;
import com.alumniconnect.service.ProfileService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/profiles")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping("/me")
    public ResponseEntity<ProfileDto> getMyProfile() {
        return ResponseEntity.ok(profileService.getProfile(SecurityUtils.getCurrentUserId()));
    }

    @PutMapping("/me")
    public ResponseEntity<ProfileDto> updateMyProfile(@Valid @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(profileService.updateMyProfile(SecurityUtils.getCurrentUserId(), request));
    }

    @PostMapping(value = "/me/picture", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProfileDto> uploadProfilePicture(@RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(profileService.updateProfilePicture(SecurityUtils.getCurrentUserId(), file));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<ProfileDto> getProfileByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(profileService.getProfile(userId));
    }

    @GetMapping("/alumni")
    public ResponseEntity<List<UserSummaryDto>> searchAlumni(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer graduationYear,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String company,
            @RequestParam(required = false) String skill) {
        return ResponseEntity.ok(profileService.searchAlumniDirectory(
                SecurityUtils.getCurrentUserId(), name, graduationYear, department, company, skill));
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserSummaryDto>> searchUsers(@RequestParam(required = false) String query) {
        return ResponseEntity.ok(profileService.searchUsers(SecurityUtils.getCurrentUserId(), query));
    }
}
