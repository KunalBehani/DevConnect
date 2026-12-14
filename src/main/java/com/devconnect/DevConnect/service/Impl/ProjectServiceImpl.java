package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectMemberRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.ConflictException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.ProjectMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.MemberRole;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectStatus;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectMemberRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final ProjectMapper projectMapper;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            DeveloperRepository developerRepository,
            ProjectMemberRepository projectMemberRepository,
            ProjectMapper projectMapper) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.projectMapper = projectMapper;
    }

    @Override
    @Transactional
    public ProjectResponseDTO createProject(CreateProjectRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new BadRequestException("Request body is required");
        }
        if (isBlank(requestDTO.getTitle())) {
            throw new BadRequestException("Project title is required and must not be blank");
        }
        if (isBlank(requestDTO.getDescription())) {
            throw new BadRequestException("Project description is required and must not be blank");
        }
        if (requestDTO.getOwnerId() == null) {
            throw new BadRequestException("Owner ID is required");
        }

        Developer owner = resolveDeveloper(requestDTO.getOwnerId(), "Owner developer");

        Project project = new Project();
        project.setTitle(requestDTO.getTitle().trim());
        project.setDescription(requestDTO.getDescription().trim());
        project.setStatus(requestDTO.getStatus() != null ? requestDTO.getStatus() : ProjectStatus.OPEN);
        project.setOwner(owner);

        List<ProjectMember> members = resolveMembers(project, requestDTO.getMembers());
        project.setMembers(members);

        Project saved = projectRepository.save(project);
        return projectMapper.toResponseDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() {
        return projectMapper.toResponseDTOList(projectRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));
        return projectMapper.toResponseDTO(project);
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long projectId, UpdateProjectRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new BadRequestException("Request body is required");
        }
        Project existing = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));

        if (isBlank(requestDTO.getTitle())) {
            throw new BadRequestException("Project title is required and must not be blank");
        }
        if (isBlank(requestDTO.getDescription())) {
            throw new BadRequestException("Project description is required and must not be blank");
        }
        if (requestDTO.getStatus() == null) {
            throw new BadRequestException("Project status is required");
        }
        if (requestDTO.getOwnerId() == null) {
            throw new BadRequestException("Owner ID is required");
        }

        Developer owner = resolveDeveloper(requestDTO.getOwnerId(), "Owner developer");
        List<ProjectMember> replacementMembers = resolveMembers(existing, requestDTO.getMembers());

        existing.setTitle(requestDTO.getTitle().trim());
        existing.setDescription(requestDTO.getDescription().trim());
        existing.setStatus(requestDTO.getStatus());
        existing.setOwner(owner);

        replaceProjectMembers(existing, replacementMembers);

        Project saved = projectRepository.save(existing);
        return projectMapper.toResponseDTO(saved);
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long projectId, PatchProjectRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new BadRequestException("Request body is required");
        }
        Project existing = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));

        if (requestDTO.isTitleProvided()) {
            if (isBlank(requestDTO.getTitle())) {
                throw new BadRequestException("Project title must not be null or blank");
            }
            existing.setTitle(requestDTO.getTitle().trim());
        }

        if (requestDTO.isDescriptionProvided()) {
            if (isBlank(requestDTO.getDescription())) {
                throw new BadRequestException("Project description must not be null or blank");
            }
            existing.setDescription(requestDTO.getDescription().trim());
        }

        if (requestDTO.isStatusProvided()) {
            if (requestDTO.getStatus() == null) {
                throw new BadRequestException("Project status must not be null");
            }
            existing.setStatus(requestDTO.getStatus());
        }

        if (requestDTO.isOwnerIdProvided()) {
            if (requestDTO.getOwnerId() == null) {
                throw new BadRequestException("Owner ID must not be null");
            }
            Developer owner = resolveDeveloper(requestDTO.getOwnerId(), "Owner developer");
            existing.setOwner(owner);
        }

        if (requestDTO.isMembersProvided()) {
            List<ProjectMember> replacementMembers = resolveMembers(existing, requestDTO.getMembers());
            replaceProjectMembers(existing, replacementMembers);
        }

        Project saved = projectRepository.save(existing);
        return projectMapper.toResponseDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        if (isBlank(skill)) {
            throw new BadRequestException("Skill query parameter must not be blank");
        }
        List<Project> projects = projectRepository.findProjectsBySkill(skill.trim());
        return projectMapper.toResponseDTOList(projects);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer not found with id: " + developerId);
        }
        List<Project> projects = projectRepository.findProjectsByDeveloperId(developerId);
        return projectMapper.toResponseDTOList(projects);
    }

    private Developer resolveDeveloper(Long developerId, String roleLabel) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException(roleLabel + " not found with id: " + developerId));
    }

    private List<ProjectMember> resolveMembers(Project project, List<ProjectMemberRequestDTO> memberDTOs) {
        if (memberDTOs == null || memberDTOs.isEmpty()) {
            return Collections.emptyList();
        }
        Set<Long> seenDeveloperIds = new HashSet<>();
        List<ProjectMember> members = new ArrayList<>();
        for (ProjectMemberRequestDTO memberDTO : memberDTOs) {
            if (memberDTO == null || memberDTO.getDeveloperId() == null) {
                throw new BadRequestException("Each project member entry must include a valid developerId");
            }
            Long devId = memberDTO.getDeveloperId();
            if (!seenDeveloperIds.add(devId)) {
                throw new ConflictException("Duplicate member developerId in project request: " + devId);
            }
            Developer developer = resolveDeveloper(devId, "Member developer");

            ProjectMember member = new ProjectMember();
            member.setProject(project);
            member.setDeveloper(developer);
            member.setMemberRole(memberDTO.getMemberRole() != null ? memberDTO.getMemberRole() : MemberRole.CONTRIBUTOR);
            members.add(member);
        }
        return members;
    }

    private void replaceProjectMembers(Project project, List<ProjectMember> replacementMembers) {
        project.getMembers().clear();
        projectMemberRepository.deleteByProject_ProjectId(project.getProjectId());
        projectMemberRepository.flush();
        project.setMembers(replacementMembers);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
