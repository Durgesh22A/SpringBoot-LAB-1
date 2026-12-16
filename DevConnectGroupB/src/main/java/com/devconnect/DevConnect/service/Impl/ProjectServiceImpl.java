package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.MemberRole;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository, DeveloperRepository developerRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() {
        return projectRepository.findAll().stream().map(ProjectResponseDTO::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long projectId) {
        return ProjectResponseDTO.from(findProject(projectId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(String skillName) {
        if (skillName == null || skillName.isBlank()) {
            throw new IllegalArgumentException("Query parameter 'skill' must not be blank");
        }
        return projectRepository.findProjectsByDeveloperSkill(skillName.trim()).stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        findDeveloper(developerId); // Unknown developer IDs are a 404, not an empty success.
        return projectRepository.findProjectsForDeveloper(developerId).stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    @Override
    public ProjectResponseDTO createProject(CreateProjectRequestDTO requestDTO) {
        Project project = new Project();
        project.setTitle(requestDTO.getTitle().trim());
        project.setDescription(requestDTO.getDescription());
        project.setStatus(requestDTO.getStatus());
        project.setOwner(findDeveloper(requestDTO.getOwnerId()));
        project.setMembers(buildMembers(project, requestDTO.getOwnerId(), requestDTO.getMemberIds()));
        return ProjectResponseDTO.from(projectRepository.saveAndFlush(project));
    }

    @Override
    public ProjectResponseDTO replaceProject(Long projectId, UpdateProjectRequestDTO requestDTO) {
        Project project = findProject(projectId);
        Developer owner = findDeveloper(requestDTO.getOwnerId());
        project.setTitle(requestDTO.getTitle().trim());
        project.setDescription(requestDTO.getDescription());
        project.setStatus(requestDTO.getStatus());
        project.setOwner(owner);
        project.setMembers(buildMembers(project, requestDTO.getOwnerId(), requestDTO.getMemberIds()));
        return ProjectResponseDTO.from(projectRepository.saveAndFlush(project));
    }

    @Override
    public ProjectResponseDTO updateProject(Long projectId, PatchProjectRequestDTO requestDTO) {
        Project project = findProject(projectId);

        if (requestDTO.has("title")) {
            requireText(requestDTO.getTitle(), "title", 1, 200);
            project.setTitle(requestDTO.getTitle().trim());
        }
        if (requestDTO.has("description")) {
            requireText(requestDTO.getDescription(), "description", 1, 4000);
            project.setDescription(requestDTO.getDescription());
        }
        if (requestDTO.has("status")) {
            if (requestDTO.getStatus() == null) {
                throw new IllegalArgumentException("status cannot be null");
            }
            project.setStatus(requestDTO.getStatus());
        }
        if (requestDTO.has("ownerId")) {
            if (requestDTO.getOwnerId() == null) {
                throw new IllegalArgumentException("ownerId cannot be null");
            }
            project.setOwner(findDeveloper(requestDTO.getOwnerId()));
        }
        if (requestDTO.has("memberIds")) {
            // Explicit null or [] removes all project-member associations.
            project.setMembers(buildMembers(project, project.getOwner().getDeveloperId(), requestDTO.getMemberIds()));
        }
        return ProjectResponseDTO.from(projectRepository.saveAndFlush(project));
    }

    private List<ProjectMember> buildMembers(Project project, Long ownerId, List<Long> memberIds) {
        List<Long> ids = memberIds == null ? List.of() : memberIds;
        Set<Long> uniqueIds = new LinkedHashSet<>(ids);
        if (uniqueIds.contains(null)) {
            throw new IllegalArgumentException("memberIds cannot contain null values");
        }
        if (uniqueIds.size() != ids.size()) {
            throw new IllegalArgumentException("memberIds cannot contain duplicate developer IDs");
        }
        if (uniqueIds.contains(ownerId)) {
            throw new IllegalArgumentException("The project owner must not also be included in memberIds");
        }

        Iterable<Developer> developers = developerRepository.findAllById(uniqueIds);
        Map<Long, Developer> developersById = new LinkedHashMap<>();
        for (Developer developer : developers) {
            developersById.put(developer.getDeveloperId(), developer);
        }
        if (developersById.size() != uniqueIds.size()) {
            Set<Long> missingIds = new LinkedHashSet<>(uniqueIds);
            missingIds.removeAll(developersById.keySet());
            throw new EntityNotFoundException("Developer IDs not found: " + missingIds);
        }

        List<ProjectMember> members = new ArrayList<>();
        for (Long id : uniqueIds) {
            ProjectMember member = new ProjectMember();
            member.setProject(project);
            member.setDeveloper(developersById.get(id));
            member.setMemberRole(MemberRole.CONTRIBUTOR);
            members.add(member);
        }
        return members;
    }

    private Project findProject(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Project with ID " + id + " was not found"));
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
}
