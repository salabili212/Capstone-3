package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.models.Profile;
import org.yearup.models.User;
import org.yearup.repository.ProfileRepository;

@Service
public class ProfileService
{
    private final ProfileRepository profileRepository;
    private final UserService userService;

    public ProfileService(ProfileRepository profileRepository, UserService userService)
    {
        this.profileRepository = profileRepository;
        this.userService = userService;
    }

    public Profile create(Profile profile)
    {
        return profileRepository.save(profile);
    }

    // Retrieves the user's profile from the database by user ID.
    public Profile getUserProfile(int userId){
        Profile userProfile;
        userProfile = profileRepository.getByUserId(userId);
        return userProfile;
    }


    // Updates the user's profile information and saves the changes to the database.
    public Profile updateUserProfile(Profile newProfile, int userId){
        Profile existProfile = profileRepository.getByUserId(userId);
        existProfile.setFirstName(newProfile.getFirstName());
        existProfile.setLastName(newProfile.getLastName());
        existProfile.setAddress(newProfile.getAddress());
        existProfile.setCity(newProfile.getCity());
        existProfile.setEmail(newProfile.getEmail());
        existProfile.setPhone(newProfile.getPhone());
        existProfile.setState(newProfile.getState());
        existProfile.setZip(newProfile.getZip());
        return profileRepository.save(existProfile);
    }
}
