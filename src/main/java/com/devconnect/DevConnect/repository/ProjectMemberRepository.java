package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.ProjectMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectMemberRepository extends JpaRepository<ProjectMember, Long> {

    List<ProjectMember> findByProject_ProjectId(Long projectId);

    List<ProjectMember> findByDeveloper_DeveloperId(Long developerId);

    boolean existsByProject_ProjectIdAndDeveloper_DeveloperId(Long projectId, Long developerId);

    void deleteByProject_ProjectId(Long projectId);
}
