package com.devconnect.DevConnect.dto.developer;

import com.devconnect.DevConnect.model.Developer;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/** Safe API representation; it never exposes JPA relationships or persistence entities. */
public class DeveloperResponseDTO {
    private Long id;
    private String name;
    private String email;
    private String phoneNumber;
    private String bio;
    private Double yearsOfExperience;
    private String githubUrl;
    private String linkedinUrl;
    private String city;
    private List<String> skills;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static DeveloperResponseDTO from(Developer developer) {
        DeveloperResponseDTO dto = new DeveloperResponseDTO();
        dto.id = developer.getDeveloperId();
        dto.name = developer.getName();
        dto.email = developer.getEmail();
        dto.phoneNumber = developer.getPhoneNumber();
        dto.bio = developer.getBio();
        dto.yearsOfExperience = developer.getYearsOfExperience();
        dto.githubUrl = developer.getGithubInURL();
        dto.linkedinUrl = developer.getLinkedInURL();
        dto.city = developer.getCity();
        dto.skills = developer.getSkills() == null ? List.of() : developer.getSkills().stream()
                .filter(Objects::nonNull)
                .map(skill -> skill.getName())
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();
        dto.createdAt = developer.getCreatedAt();
        dto.updatedAt = developer.getUpdatedAt();
        return dto;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getBio() { return bio; }
    public Double getYearsOfExperience() { return yearsOfExperience; }
    public String getGithubUrl() { return githubUrl; }
    public String getLinkedinUrl() { return linkedinUrl; }
    public String getCity() { return city; }
    public List<String> getSkills() { return skills; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
