package com.devconnect.DevConnect.dto.developer;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.List;

/**
 * Request DTO for partial developer update (PATCH /api/v1/developers/{id}).
 * Tracks field presence via setter invocation so omitted fields remain unchanged:
 * - Omitted field: existing value is preserved.
 * - Explicit null on nullable fields (city, yearsOfExperience, gitHubUrl, linkedInUrl, skills):
 *   clears the field (or clears skills list).
 * - Explicit null or blank on required non-null fields (name, email, phoneNumber, bio):
 *   rejected with 400 Bad Request.
 */
public class PatchDeveloperRequestDTO {

    private String name;
    private boolean nameProvided;

    private String email;
    private boolean emailProvided;

    private String phoneNumber;
    private boolean phoneNumberProvided;

    private String bio;
    private boolean bioProvided;

    private String city;
    private boolean cityProvided;

    private Double yearsOfExperience;
    private boolean yearsOfExperienceProvided;

    private String gitHubUrl;
    private boolean gitHubUrlProvided;

    private String linkedInUrl;
    private boolean linkedInUrlProvided;

    private List<String> skills;
    private boolean skillsProvided;

    public PatchDeveloperRequestDTO() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        this.nameProvided = true;
    }

    @JsonIgnore
    public boolean isNameProvided() {
        return nameProvided;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
        this.emailProvided = true;
    }

    @JsonIgnore
    public boolean isEmailProvided() {
        return emailProvided;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
        this.phoneNumberProvided = true;
    }

    @JsonIgnore
    public boolean isPhoneNumberProvided() {
        return phoneNumberProvided;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
        this.bioProvided = true;
    }

    @JsonIgnore
    public boolean isBioProvided() {
        return bioProvided;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
        this.cityProvided = true;
    }

    @JsonIgnore
    public boolean isCityProvided() {
        return cityProvided;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
        this.yearsOfExperienceProvided = true;
    }

    @JsonIgnore
    public boolean isYearsOfExperienceProvided() {
        return yearsOfExperienceProvided;
    }

    public String getGitHubUrl() {
        return gitHubUrl;
    }

    public void setGitHubUrl(String gitHubUrl) {
        this.gitHubUrl = gitHubUrl;
        this.gitHubUrlProvided = true;
    }

    @JsonIgnore
    public boolean isGitHubUrlProvided() {
        return gitHubUrlProvided;
    }

    public String getLinkedInUrl() {
        return linkedInUrl;
    }

    public void setLinkedInUrl(String linkedInUrl) {
        this.linkedInUrl = linkedInUrl;
        this.linkedInUrlProvided = true;
    }

    @JsonIgnore
    public boolean isLinkedInUrlProvided() {
        return linkedInUrlProvided;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
        this.skillsProvided = true;
    }

    @JsonIgnore
    public boolean isSkillsProvided() {
        return skillsProvided;
    }
}
