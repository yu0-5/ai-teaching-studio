package com.fuchuang.backend.profile.controller;

import com.fuchuang.backend.profile.dto.ProfileResponse;
import com.fuchuang.backend.profile.dto.UpdateProfileRequest;
import com.fuchuang.backend.profile.service.ProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    @GetMapping("/me")
    public ProfileResponse me() {
        return profileService.getMyProfile();
    }

    @PutMapping("/me")
    public ProfileResponse update(@Valid @RequestBody UpdateProfileRequest request) {
        return profileService.updateMyProfile(request);
    }
}
