package org.yearup.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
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
        if (!profileRepository.existsById(userId)){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return profileRepository.getByUserId(userId);
    }


    // Updates the user's profile information and saves the changes to the database.
    public Profile updateUserProfile(Profile newProfile, int userId){
        if (!profileRepository.existsById(userId)){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        // Ensure all required profile fields contain valid information.
        if (newProfile.getFirstName() == null || newProfile.getFirstName().isBlank() ||
                newProfile.getLastName() == null || newProfile.getLastName().isBlank() ||
                newProfile.getAddress() == null || newProfile.getAddress().isBlank() ||
                newProfile.getCity() == null || newProfile.getCity().isBlank() ||
                newProfile.getEmail() == null || newProfile.getEmail().isBlank() ||
                newProfile.getPhone() == null || newProfile.getPhone().isBlank() ||
                newProfile.getState() == null || newProfile.getState().isBlank() ||
                newProfile.getZip() == null || newProfile.getZip().isBlank()) {

            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }


        // Update the existing profile while preserving the authenticated user's ID.
        Profile existingProfile = profileRepository.getByUserId(userId);
        existingProfile.setFirstName(newProfile.getFirstName());
        existingProfile.setLastName(newProfile.getLastName());
        existingProfile.setAddress(newProfile.getAddress());
        existingProfile.setCity(newProfile.getCity());
        existingProfile.setEmail(newProfile.getEmail());
        existingProfile.setPhone(newProfile.getPhone());
        existingProfile.setState(newProfile.getState());
        existingProfile.setZip(newProfile.getZip());
        return profileRepository.save(existingProfile);
    }
}
