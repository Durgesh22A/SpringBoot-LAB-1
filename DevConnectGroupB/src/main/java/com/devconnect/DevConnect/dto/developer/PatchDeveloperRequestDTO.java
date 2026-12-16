package com.devconnect.DevConnect.dto.developer;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * PATCH contract. Setter tracking distinguishes an omitted property from a property
 * explicitly supplied as null. The service validates changed, non-nullable fields.
 */
public class PatchDeveloperRequestDTO {
    private String name;
    private String email;
    private String phoneNumber;
    private String bio;
    private Double yearsOfExperience;
    private String githubUrl;
    private String linkedinUrl;
    private String city;
    private List<Long> skillIds;

    @JsonIgnore
    private final Set<String> suppliedFields = new HashSet<>();

    public String getName() { return name; }
    public void setName(String name) { this.name = name; suppliedFields.add("name"); }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; suppliedFields.add("email"); }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; suppliedFields.add("phoneNumber"); }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; suppliedFields.add("bio"); }
    public Double getYearsOfExperience() { return yearsOfExperience; }
    public void setYearsOfExperience(Double yearsOfExperience) { this.yearsOfExperience = yearsOfExperience; suppliedFields.add("yearsOfExperience"); }
    public String getGithubUrl() { return githubUrl; }
    public void setGithubUrl(String githubUrl) { this.githubUrl = githubUrl; suppliedFields.add("githubUrl"); }
    public String getLinkedinUrl() { return linkedinUrl; }
    public void setLinkedinUrl(String linkedinUrl) { this.linkedinUrl = linkedinUrl; suppliedFields.add("linkedinUrl"); }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; suppliedFields.add("city"); }
    public List<Long> getSkillIds() { return skillIds; }
    public void setSkillIds(List<Long> skillIds) { this.skillIds = skillIds; suppliedFields.add("skillIds"); }

    @JsonIgnore
    public boolean has(String field) { return suppliedFields.contains(field); }
}
