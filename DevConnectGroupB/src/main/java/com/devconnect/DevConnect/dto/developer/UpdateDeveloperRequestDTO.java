package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

/** Full replacement contract for PUT /api/v1/developers/{id}. */
public class UpdateDeveloperRequestDTO {

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100)
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(max = 255)
    private String email;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^[+0-9() .-]{7,20}$", message = "Phone number must contain 7 to 20 valid phone characters")
    private String phoneNumber;

    @NotBlank(message = "Bio is required")
    @Size(max = 2000)
    private String bio;

    @NotNull(message = "Years of experience is required")
    @DecimalMin("0.0")
    @DecimalMax("60.0")
    private Double yearsOfExperience;

    @Pattern(regexp = "^[a-zA-Z0-9]([a-zA-Z0-9-]{0,37}[a-zA-Z0-9])?$", message = "Invalid GitHub username")
    private String githubUrl;

    @Size(max = 255)
    private String linkedinUrl;

    @Size(max = 100)
    private String city;

    /** An empty list removes all skill associations. */
    @NotNull(message = "skillIds must be supplied; use an empty array for no skills")
    private List<Long> skillIds;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
    public Double getYearsOfExperience() { return yearsOfExperience; }
    public void setYearsOfExperience(Double yearsOfExperience) { this.yearsOfExperience = yearsOfExperience; }
    public String getGithubUrl() { return githubUrl; }
    public void setGithubUrl(String githubUrl) { this.githubUrl = githubUrl; }
    public String getLinkedinUrl() { return linkedinUrl; }
    public void setLinkedinUrl(String linkedinUrl) { this.linkedinUrl = linkedinUrl; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public List<Long> getSkillIds() { return skillIds; }
    public void setSkillIds(List<Long> skillIds) { this.skillIds = skillIds; }
}
