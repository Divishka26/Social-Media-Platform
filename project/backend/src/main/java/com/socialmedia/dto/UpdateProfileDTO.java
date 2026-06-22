package com.socialmedia.dto;

import jakarta.validation.constraints.Size;

public class UpdateProfileDTO {

    @Size(max = 500, message = "Bio must be under 500 characters")
    private String bio;

    private String profilePicture;

    public UpdateProfileDTO() {
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getProfilePicture() {
        return profilePicture;
    }

    public void setProfilePicture(String profilePicture) {
        this.profilePicture = profilePicture;
    }
}
