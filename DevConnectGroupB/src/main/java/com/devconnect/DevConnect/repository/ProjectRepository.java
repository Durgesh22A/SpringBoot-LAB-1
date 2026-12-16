package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    /** Includes projects owned by the developer and projects they joined as a member. */
    @Query("""
            SELECT DISTINCT p
            FROM Project p
            LEFT JOIN p.members pm
            WHERE p.owner.developerId = :developerId
               OR pm.developer.developerId = :developerId
            ORDER BY p.projectId
            """)
    List<Project> findProjectsForDeveloper(@Param("developerId") Long developerId);

    /**
     * A project's skills are inferred from its owner and its members because the
     * supplied Project entity has no direct project-skill relationship.
     */
    @Query("""
            SELECT DISTINCT p
            FROM Project p
            WHERE EXISTS (
                SELECT d.developerId
                FROM Developer d JOIN d.skills s
                WHERE d = p.owner AND LOWER(s.name) = LOWER(:skillName)
            )
            OR EXISTS (
                SELECT pm.id
                FROM ProjectMember pm JOIN pm.developer d JOIN d.skills s
                WHERE pm.project = p AND LOWER(s.name) = LOWER(:skillName)
            )
            ORDER BY p.projectId
            """)
    List<Project> findProjectsByDeveloperSkill(@Param("skillName") String skillName);
}
