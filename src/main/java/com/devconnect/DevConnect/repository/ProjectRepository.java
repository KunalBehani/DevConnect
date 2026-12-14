package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    List<Project> findByOwner_DeveloperId(Long developerId);

    List<Project> findByStatus(ProjectStatus status);

    /**
     * Retrieves all projects associated with a developer either as project owner
     * or as an enrolled ProjectMember. Uses DISTINCT to avoid duplicates.
     */
    @Query("SELECT DISTINCT p FROM Project p " +
           "LEFT JOIN p.members pm " +
           "WHERE p.owner.developerId = :developerId " +
           "OR pm.developer.developerId = :developerId")
    List<Project> findProjectsByDeveloperId(@Param("developerId") Long developerId);

    /**
     * Searches projects by skill name across the project's owner skills
     * and enrolled member developers' skills. Uses DISTINCT to prevent duplicates.
     */
    @Query("SELECT DISTINCT p FROM Project p " +
           "LEFT JOIN p.owner o " +
           "LEFT JOIN o.skills os " +
           "LEFT JOIN p.members pm " +
           "LEFT JOIN pm.developer md " +
           "LEFT JOIN md.skills ms " +
           "WHERE LOWER(os.name) = LOWER(:skillName) " +
           "OR LOWER(ms.name) = LOWER(:skillName)")
    List<Project> findProjectsBySkill(@Param("skillName") String skillName);
}
