package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperSummaryDTO;
import com.devconnect.DevConnect.dto.project.ProjectSummaryDTO;
import com.devconnect.DevConnect.dto.skill.SkillSummaryDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class DeveloperMapper {

    public Developer toEntity(CreateDeveloperRequestDTO dto, List<Skill> resolvedSkills) {
        Developer developer = new Developer();
        developer.setName(dto.getName().trim());
        developer.setEmail(dto.getEmail().trim());
        developer.setPhoneNumber(dto.getPhoneNumber().trim());
        developer.setBio(dto.getBio().trim());
        developer.setCity(trimToNull(dto.getCity()));
        developer.setYearsOfExperience(dto.getYearsOfExperience());
        developer.setGithubInURL(trimToNull(dto.getGitHubUrl()));
        developer.setLinkedInURL(trimToNull(dto.getLinkedInUrl()));
        developer.setSkills(resolvedSkills);
        return developer;
    }

    public DeveloperResponseDTO toResponseDTO(Developer developer) {
        DeveloperResponseDTO dto = new DeveloperResponseDTO();
        dto.setDeveloperId(developer.getDeveloperId());
        dto.setName(developer.getName());
        dto.setEmail(developer.getEmail());
        dto.setPhoneNumber(developer.getPhoneNumber());
        dto.setBio(developer.getBio());
        dto.setCity(developer.getCity());
        dto.setYearsOfExperience(developer.getYearsOfExperience());
        dto.setGitHubUrl(developer.getGithubInURL());
        dto.setLinkedInUrl(developer.getLinkedInURL());
        dto.setSkills(toSkillSummaryList(developer.getSkills()));
        dto.setOwnedProjects(toProjectSummaryList(developer.getOwnedProjects()));
        dto.setCreatedAt(developer.getCreatedAt());
        dto.setUpdatedAt(developer.getUpdatedAt());
        return dto;
    }

    public List<DeveloperResponseDTO> toResponseDTOList(List<Developer> developers) {
        if (developers == null) {
            return Collections.emptyList();
        }
        return developers.stream()
                .map(this::toResponseDTO)
                .toList();
    }

    public DeveloperSummaryDTO toSummaryDTO(Developer developer) {
        if (developer == null) {
            return null;
        }
        return new DeveloperSummaryDTO(
                developer.getDeveloperId(),
                developer.getName(),
                developer.getEmail()
        );
    }

    private List<SkillSummaryDTO> toSkillSummaryList(List<Skill> skills) {
        if (skills == null) {
            return Collections.emptyList();
        }
        return skills.stream()
                .map(skill -> new SkillSummaryDTO(
                        skill.getSkillId(),
                        skill.getName(),
                        skill.getCategory()))
                .toList();
    }

    private List<ProjectSummaryDTO> toProjectSummaryList(List<Project> projects) {
        if (projects == null) {
            return Collections.emptyList();
        }
        return projects.stream()
                .map(project -> new ProjectSummaryDTO(
                        project.getProjectId(),
                        project.getTitle(),
                        project.getStatus()))
                .toList();
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
