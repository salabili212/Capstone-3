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
    private final ProfileService profileService;

    public ProfileController(ProfileService profileService, UserService userService){
        this.profileService = profileService;
        this.userService = userService;
    }

    // Returns the profile of the currently logged-in user.
    @GetMapping("")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Profile> getProfile(Principal principal){
        Profile userProfile;
        String userName = principal.getName();
        User user = userService.getByUserName(userName);
        int userId = user.getId();
        userProfile = profileService.getUserProfile(userId);
        return ResponseEntity.status(200).body(userProfile);

    }


    // Updates the logged-in user's profile and returns the updated profile.
    @PutMapping("")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Profile> updateProfile(@RequestBody Profile newProfile,Principal principal){
        String userName = principal.getName();
        User user = userService.getByUserName(userName);
        int userId = user.getId();

        Profile updatedProfile = profileService.updateUserProfile(newProfile,userId);

        return ResponseEntity.status(200).body(updatedProfile);

    }


}
