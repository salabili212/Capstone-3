package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.models.Profile;
import org.yearup.repository.ProfileRepository;

@Service
public class ProfileService
{
    private final ProfileRepository profileRepository;

    public ProfileService(ProfileRepository profileRepository)
    {
        this.profileRepository = profileRepository;
    }

    public Profile create(Profile profile)
    {
        return profileRepository.save(profile);
    }

    // Retrieves the user's profile from the database by user ID.
    public Profile getUserProfile(int userId){
        Profile userProfile = new Profile();
        userProfile = profileRepository.getReferenceById(userId);
        return userProfile;
    }
}
