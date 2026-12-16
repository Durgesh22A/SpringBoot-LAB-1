package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Developer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface DeveloperRepository extends JpaRepository<Developer, Long> {

    Optional<Developer> findByEmail(String email);

    Optional<Developer> findByPhoneNumber(String phoneNumber);

    @Query("SELECT d FROM Developer d WHERE d.githubInURL = :githubUrl")
    Optional<Developer> findDeveloperByGithubUrl(@Param("githubUrl") String githubUrl);

    @Query("SELECT d FROM Developer d WHERE d.linkedInURL = :linkedinUrl")
    Optional<Developer> findDeveloperByLinkedinUrl(@Param("linkedinUrl") String linkedinUrl);

    Optional<Developer> findByEmailOrPhoneNumber(String email, String phoneNumber);

    @Query("""
            SELECT DISTINCT d
            FROM Developer d JOIN d.skills s
            WHERE LOWER(s.name) = LOWER(:skillName)
            """)
    List<Developer> findDevelopersBySkill(@Param("skillName") String skillName);
}
