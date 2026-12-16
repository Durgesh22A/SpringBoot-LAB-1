package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;

@Service
@Transactional
public class DeveloperServiceImpl implements DeveloperService {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[+0-9() .-]{7,20}$");
    private static final Pattern GITHUB_PATTERN = Pattern.compile("^[a-zA-Z0-9]([a-zA-Z0-9-]{0,37}[a-zA-Z0-9])?$");

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerRepository.findAll().stream().map(DeveloperResponseDTO::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperById(Long developerId) {
        return DeveloperResponseDTO.from(findDeveloper(developerId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skillName) {
        if (skillName == null || skillName.isBlank()) {
            throw new IllegalArgumentException("Query parameter 'skill' must not be blank");
        }
        return developerRepository.findDevelopersBySkill(skillName.trim()).stream()
                .map(DeveloperResponseDTO::from)
                .toList();
    }

    @Override
    public DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO requestDTO) {
        Developer developer = new Developer();
        applyCreateFields(developer, requestDTO.getName(), requestDTO.getEmail(), requestDTO.getPhoneNumber(),
                requestDTO.getBio(), requestDTO.getYearsOfExperience(), requestDTO.getGithubUrl(),
                requestDTO.getLinkedinUrl(), requestDTO.getCity(), requestDTO.getSkillIds());
        ensureUniqueProfileFields(developer, null);
        return DeveloperResponseDTO.from(developerRepository.saveAndFlush(developer));
    }

    @Override
    public DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO requestDTO) {
        Developer developer = findDeveloper(developerId);
        applyCreateFields(developer, requestDTO.getName(), requestDTO.getEmail(), requestDTO.getPhoneNumber(),
                requestDTO.getBio(), requestDTO.getYearsOfExperience(), requestDTO.getGithubUrl(),
                requestDTO.getLinkedinUrl(), requestDTO.getCity(), requestDTO.getSkillIds());
        ensureUniqueProfileFields(developer, developerId);
        return DeveloperResponseDTO.from(developerRepository.saveAndFlush(developer));
    }

    @Override
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO requestDTO) {
        Developer developer = findDeveloper(developerId);

        if (requestDTO.has("name")) {
            requireText(requestDTO.getName(), "name", 2, 100);
            developer.setName(requestDTO.getName().trim());
        }
        if (requestDTO.has("email")) {
            requireText(requestDTO.getEmail(), "email", 3, 255);
            if (!EMAIL_PATTERN.matcher(requestDTO.getEmail().trim()).matches()) {
                throw new IllegalArgumentException("email must be valid");
            }
            developer.setEmail(requestDTO.getEmail().trim());
        }
        if (requestDTO.has("phoneNumber")) {
            requireText(requestDTO.getPhoneNumber(), "phoneNumber", 7, 20);
            if (!PHONE_PATTERN.matcher(requestDTO.getPhoneNumber()).matches()) {
                throw new IllegalArgumentException("phoneNumber must contain 7 to 20 valid phone characters");
            }
            developer.setPhoneNumber(requestDTO.getPhoneNumber().trim());
        }
        if (requestDTO.has("bio")) {
            requireText(requestDTO.getBio(), "bio", 1, 2000);
            developer.setBio(requestDTO.getBio());
        }
        if (requestDTO.has("yearsOfExperience")) {
            Double years = requestDTO.getYearsOfExperience();
            if (years == null || years < 0 || years > 60) {
                throw new IllegalArgumentException("yearsOfExperience must be between 0 and 60");
            }
            developer.setYearsOfExperience(years);
        }
        if (requestDTO.has("githubUrl")) {
            String github = requestDTO.getGithubUrl();
            if (github != null && !github.isBlank() && !GITHUB_PATTERN.matcher(github).matches()) {
                throw new IllegalArgumentException("githubUrl must be a valid GitHub username");
            }
            developer.setGithubInURL(blankToNull(github));
        }
        if (requestDTO.has("linkedinUrl")) {
            String linkedin = requestDTO.getLinkedinUrl();
            if (linkedin != null && linkedin.length() > 255) {
                throw new IllegalArgumentException("linkedinUrl must not exceed 255 characters");
            }
            developer.setLinkedInURL(blankToNull(linkedin));
        }
        if (requestDTO.has("city")) {
            String city = requestDTO.getCity();
            if (city != null && city.length() > 100) {
                throw new IllegalArgumentException("city must not exceed 100 characters");
            }
            developer.setCity(blankToNull(city));
        }
        if (requestDTO.has("skillIds")) {
            // For PATCH, an explicit null or [] clears the entire skill collection.
            developer.setSkills(resolveSkills(requestDTO.getSkillIds()));
        }

        ensureUniqueProfileFields(developer, developerId);
        return DeveloperResponseDTO.from(developerRepository.saveAndFlush(developer));
    }

    private void applyCreateFields(Developer developer, String name, String email, String phoneNumber,
                                   String bio, Double yearsOfExperience, String githubUrl, String linkedinUrl,
                                   String city, List<Long> skillIds) {
        developer.setName(name == null ? null : name.trim());
        developer.setEmail(email == null ? null : email.trim());
        developer.setPhoneNumber(phoneNumber == null ? null : phoneNumber.trim());
        developer.setBio(bio);
        developer.setYearsOfExperience(yearsOfExperience);
        developer.setGithubInURL(blankToNull(githubUrl));
        developer.setLinkedInURL(blankToNull(linkedinUrl));
        developer.setCity(blankToNull(city));
        developer.setSkills(resolveSkills(skillIds));
    }

    private List<Skill> resolveSkills(List<Long> requestedIds) {
        if (requestedIds == null || requestedIds.isEmpty()) {
            return new ArrayList<>();
        }
        Set<Long> uniqueIds = new LinkedHashSet<>(requestedIds);
        if (uniqueIds.contains(null)) {
            throw new IllegalArgumentException("skillIds cannot contain null values");
        }
        List<Skill> skills = skillRepository.findAllById(uniqueIds).stream().toList();
        if (skills.size() != uniqueIds.size()) {
            Set<Long> foundIds = new LinkedHashSet<>();
            skills.forEach(skill -> foundIds.add(skill.getSkillId()));
            Set<Long> missingIds = new LinkedHashSet<>(uniqueIds);
            missingIds.removeAll(foundIds);
            throw new EntityNotFoundException("Skill IDs not found: " + missingIds);
        }
        return new ArrayList<>(skills);
    }

    private void ensureUniqueProfileFields(Developer candidate, Long currentDeveloperId) {
        assertUnique(developerRepository.findByEmail(candidate.getEmail()).map(Developer::getDeveloperId).orElse(null),
                currentDeveloperId, "A developer with this email already exists");
        assertUnique(developerRepository.findByPhoneNumber(candidate.getPhoneNumber()).map(Developer::getDeveloperId).orElse(null),
                currentDeveloperId, "A developer with this phone number already exists");
        if (candidate.getGithubInURL() != null) {
            assertUnique(developerRepository.findDeveloperByGithubUrl(candidate.getGithubInURL()).map(Developer::getDeveloperId).orElse(null),
                    currentDeveloperId, "A developer with this GitHub username already exists");
        }
        if (candidate.getLinkedInURL() != null) {
            assertUnique(developerRepository.findDeveloperByLinkedinUrl(candidate.getLinkedInURL()).map(Developer::getDeveloperId).orElse(null),
                    currentDeveloperId, "A developer with this LinkedIn URL already exists");
        }
    }

    private void assertUnique(Long existingId, Long currentId, String message) {
        if (existingId != null && !Objects.equals(existingId, currentId)) {
            throw new DuplicateResourceException(message);
        }
    }

    private Developer findDeveloper(Long id) {
        return developerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Developer with ID " + id + " was not found"));
    }

    private void requireText(String value, String field, int min, int max) {
        if (value == null || value.isBlank() || value.trim().length() < min || value.length() > max) {
            throw new IllegalArgumentException(field + " must contain between " + min + " and " + max + " characters");
        }
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
