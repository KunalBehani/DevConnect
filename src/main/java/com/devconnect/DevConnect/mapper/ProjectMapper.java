package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.project.ProjectMemberResponseDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class ProjectMapper {

    private final DeveloperMapper developerMapper;

    public ProjectMapper(DeveloperMapper developerMapper) {
        this.developerMapper = developerMapper;
    }

    public ProjectResponseDTO toResponseDTO(Project project) {
        ProjectResponseDTO dto = new ProjectResponseDTO();
        dto.setProjectId(project.getProjectId());
        dto.setTitle(project.getTitle());
        dto.setDescription(project.getDescription());
        dto.setStatus(project.getStatus());
        dto.setOwner(developerMapper.toSummaryDTO(project.getOwner()));
        dto.setMembers(toMemberResponseList(project.getMembers()));
        dto.setCreatedAt(project.getCreatedAt());
        dto.setUpdatedAt(project.getUpdatedAt());
        return dto;
    }

    public List<ProjectResponseDTO> toResponseDTOList(List<Project> projects) {
        if (projects == null) {
            return Collections.emptyList();
        }
        return projects.stream()
                .map(this::toResponseDTO)
                .toList();
    }

    private List<ProjectMemberResponseDTO> toMemberResponseList(List<ProjectMember> members) {
        if (members == null) {
            return Collections.emptyList();
        }
        return members.stream()
                .map(member -> new ProjectMemberResponseDTO(
                        member.getId(),
                        member.getDeveloper().getDeveloperId(),
                        member.getDeveloper().getName(),
                        member.getDeveloper().getEmail(),
                        member.getMemberRole(),
                        member.getJoinedAt()))
                .toList();
    }
}
