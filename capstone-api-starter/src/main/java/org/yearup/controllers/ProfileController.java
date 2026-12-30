package org.yearup.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.yearup.models.Profile;
import org.yearup.models.User;
import org.yearup.service.ProfileService;
import org.yearup.service.UserService;

import java.security.Principal;

@RestController
@RequestMapping("/profile")
@CrossOrigin
public class ProfileController {

    private final UserService userService;
    ProfileService profileService;

    // Injects the ProfileService into the controller.
    public ProfileController(ProfileService profileService, UserService userService){
        this.profileService = profileService;
        this.userService = userService;
    }

    @GetMapping("")
    @PreAuthorize("isAuthenticated()")
    // Returns the profile of the currently logged-in user.
    public ResponseEntity<Profile> getProfile(Principal principal){
        Profile userProfile;
        String userName = principal.getName();
        User user = userService.getByUserName(userName);
        int userId = user.getId();

        userProfile = profileService.getUserProfile(userId);
        return ResponseEntity.status(200).body(userProfile);

    }

    @PutMapping("")
    @PreAuthorize("isAuthenticated()")
    // Updates the logged-in user's profile and returns the updated profile.
    public ResponseEntity<Profile> updateProfile(@RequestBody Profile newProfile,Principal principal){
        Profile userProfile = new Profile();
        String userName = principal.getName();
        User user = userService.getByUserName(userName);
        int userId = user.getId();

        Profile updatedProfile = profileService.updateUserProfile(newProfile,userId);

        return ResponseEntity.status(200).body(updatedProfile);

    }


}
