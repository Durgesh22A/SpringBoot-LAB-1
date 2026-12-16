package com.devconnect.DevConnect;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.model.ProjectStatus;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import com.devconnect.DevConnect.service.ProjectService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@Transactional
class DevConnectModuleIntegrationTests {

    @Autowired
    private DeveloperService developerService;

    @Autowired
    private ProjectService projectService;

    @Autowired
    private SkillRepository skillRepository;

    @Test
    void developerAndProjectFlowsUseDtosAndRelationships() {
        Skill java = skillRepository.save(new Skill("Java", "Programming Language"));
        Skill spring = skillRepository.save(new Skill("Spring Boot", "Backend Framework"));

        CreateDeveloperRequestDTO ownerRequest = developerRequest(
                "Owner Developer", "owner@test.example", "+91 9000000001", List.of(java.getSkillId()));
        CreateDeveloperRequestDTO memberRequest = developerRequest(
                "Member Developer", "member@test.example", "+91 9000000002", List.of(spring.getSkillId()));

        DeveloperResponseDTO owner = developerService.addDeveloper(ownerRequest);
        DeveloperResponseDTO member = developerService.addDeveloper(memberRequest);

        PatchDeveloperRequestDTO patch = new PatchDeveloperRequestDTO();
        patch.setCity("Bengaluru");
        DeveloperResponseDTO patchedOwner = developerService.updateDeveloper(owner.getId(), patch);
        assertEquals("Bengaluru", patchedOwner.getCity());
        assertEquals("owner@test.example", patchedOwner.getEmail());

        CreateProjectRequestDTO projectRequest = new CreateProjectRequestDTO();
        projectRequest.setTitle("Integration Test Project");
        projectRequest.setDescription("Project used to verify the entity relationships.");
        projectRequest.setStatus(ProjectStatus.OPEN);
        projectRequest.setOwnerId(owner.getId());
        projectRequest.setMemberIds(List.of(member.getId()));

        ProjectResponseDTO project = projectService.createProject(projectRequest);
        assertNotNull(project.getId());
        assertEquals(owner.getId(), project.getOwnerId());
        assertEquals(1, project.getMembers().size());

        assertEquals(1, projectService.getProjectsByDeveloperId(owner.getId()).size());
        assertEquals(1, projectService.getProjectsByDeveloperId(member.getId()).size());
        assertEquals(1, developerService.getDevelopersBySkill("java").size());
        assertEquals(1, projectService.getProjectsBySkill("spring boot").size());
    }

    private CreateDeveloperRequestDTO developerRequest(String name, String email, String phone, List<Long> skillIds) {
        CreateDeveloperRequestDTO request = new CreateDeveloperRequestDTO();
        request.setName(name);
        request.setEmail(email);
        request.setPhoneNumber(phone);
        request.setBio("Developer API integration test profile");
        request.setYearsOfExperience(1.5);
        request.setSkillIds(skillIds);
        return request;
    }
}
