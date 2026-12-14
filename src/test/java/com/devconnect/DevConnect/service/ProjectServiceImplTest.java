package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectMemberRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.ConflictException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.DeveloperMapper;
import com.devconnect.DevConnect.mapper.ProjectMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.MemberRole;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectStatus;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectMemberRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.Impl.ProjectServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectServiceImplTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private DeveloperRepository developerRepository;

    @Mock
    private ProjectMemberRepository projectMemberRepository;

    private ProjectServiceImpl projectService;

    @BeforeEach
    void setUp() {
        projectService = new ProjectServiceImpl(
                projectRepository,
                developerRepository,
                projectMemberRepository,
                new ProjectMapper(new DeveloperMapper())
        );
    }

    @Test
    void createProject_resolvesOwnerAndMembersAndDefaultsStatusToOpen() {
        Developer owner = new Developer(1L, "Alice", "alice@example.com");
        Developer contributor = new Developer(2L, "Bob", "bob@example.com");

        CreateProjectRequestDTO request = new CreateProjectRequestDTO(
                "DevConnect API",
                "Spring Boot platform",
                null,
                1L,
                List.of(new ProjectMemberRequestDTO(2L, MemberRole.CONTRIBUTOR))
        );

        when(developerRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(developerRepository.findById(2L)).thenReturn(Optional.of(contributor));
        when(projectRepository.save(any(Project.class))).thenAnswer(inv -> {
            Project p = inv.getArgument(0);
            p.setProjectId(100L);
            return p;
        });

        ProjectResponseDTO response = projectService.createProject(request);

        assertEquals(100L, response.getProjectId());
        assertEquals(ProjectStatus.OPEN, response.getStatus());
        assertEquals(1L, response.getOwner().getDeveloperId());
        assertEquals(1, response.getMembers().size());
        assertEquals(2L, response.getMembers().get(0).getDeveloperId());
    }

    @Test
    void createProject_unknownOwner_throwsNotFound() {
        CreateProjectRequestDTO request = new CreateProjectRequestDTO(
                "DevConnect", "Desc", ProjectStatus.OPEN, 999L, null
        );
        when(developerRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> projectService.createProject(request));
    }

    @Test
    void createProject_duplicateMemberDeveloper_throwsConflict() {
        Developer owner = new Developer(1L, "Alice", "alice@example.com");
        CreateProjectRequestDTO request = new CreateProjectRequestDTO(
                "DevConnect", "Desc", ProjectStatus.OPEN, 1L,
                List.of(
                        new ProjectMemberRequestDTO(2L, MemberRole.CONTRIBUTOR),
                        new ProjectMemberRequestDTO(2L, MemberRole.MENTOR)
                )
        );
        when(developerRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(developerRepository.findById(2L)).thenReturn(Optional.of(new Developer(2L, "Bob", "bob@example.com")));

        assertThrows(ConflictException.class, () -> projectService.createProject(request));
    }

    @Test
    void replaceProject_updatesAllFieldsAndReplacesMembers() {
        Developer oldOwner = new Developer(1L, "Alice", "alice@example.com");
        Developer newOwner = new Developer(2L, "Bob", "bob@example.com");

        Project existing = new Project();
        existing.setProjectId(10L);
        existing.setTitle("Old Title");
        existing.setDescription("Old Desc");
        existing.setStatus(ProjectStatus.OPEN);
        existing.setOwner(oldOwner);

        ProjectMember oldMember = new ProjectMember();
        oldMember.setDeveloper(oldOwner);
        oldMember.setProject(existing);
        oldMember.setMemberRole(MemberRole.OWNER);
        existing.getMembers().add(oldMember);

        UpdateProjectRequestDTO request = new UpdateProjectRequestDTO();
        request.setTitle("New Title");
        request.setDescription("New Desc");
        request.setStatus(ProjectStatus.IN_PROGRESS);
        request.setOwnerId(2L);
        request.setMembers(List.of(new ProjectMemberRequestDTO(1L, MemberRole.MENTOR)));

        when(projectRepository.findById(10L)).thenReturn(Optional.of(existing));
        when(developerRepository.findById(2L)).thenReturn(Optional.of(newOwner));
        when(developerRepository.findById(1L)).thenReturn(Optional.of(oldOwner));
        when(projectRepository.save(any(Project.class))).thenAnswer(inv -> inv.getArgument(0));

        ProjectResponseDTO response = projectService.replaceProject(10L, request);

        verify(projectMemberRepository).deleteByProject_ProjectId(10L);
        verify(projectMemberRepository).flush();
        assertEquals("New Title", response.getTitle());
        assertEquals(ProjectStatus.IN_PROGRESS, response.getStatus());
        assertEquals(2L, response.getOwner().getDeveloperId());
        assertEquals(1, response.getMembers().size());
        assertEquals(MemberRole.MENTOR, response.getMembers().get(0).getMemberRole());
    }

    @Test
    void updateProject_patchKeepsUntouchedFieldsUnchanged() {
        Developer owner = new Developer(1L, "Alice", "alice@example.com");
        Project existing = new Project();
        existing.setProjectId(10L);
        existing.setTitle("Original");
        existing.setDescription("Original Desc");
        existing.setStatus(ProjectStatus.OPEN);
        existing.setOwner(owner);

        PatchProjectRequestDTO patch = new PatchProjectRequestDTO();
        patch.setStatus(ProjectStatus.COMPLETED);

        when(projectRepository.findById(10L)).thenReturn(Optional.of(existing));
        when(projectRepository.save(any(Project.class))).thenAnswer(inv -> inv.getArgument(0));

        ProjectResponseDTO response = projectService.updateProject(10L, patch);

        assertEquals("Original", response.getTitle());
        assertEquals("Original Desc", response.getDescription());
        assertEquals(ProjectStatus.COMPLETED, response.getStatus());
        assertEquals(1L, response.getOwner().getDeveloperId());
    }

    @Test
    void updateProject_patchExplicitNullTitle_throwsBadRequest() {
        Project existing = new Project();
        existing.setProjectId(10L);
        existing.setTitle("Original");
        existing.setDescription("Desc");
        existing.setStatus(ProjectStatus.OPEN);
        existing.setOwner(new Developer(1L, "Alice", "alice@example.com"));

        PatchProjectRequestDTO patch = new PatchProjectRequestDTO();
        patch.setTitle(null);

        when(projectRepository.findById(10L)).thenReturn(Optional.of(existing));

        assertThrows(BadRequestException.class, () -> projectService.updateProject(10L, patch));
    }

    @Test
    void getProjectsByDeveloperId_unknownDeveloper_throwsNotFound() {
        when(developerRepository.existsById(404L)).thenReturn(false);
        assertThrows(ResourceNotFoundException.class, () -> projectService.getProjectsByDeveloperId(404L));
    }
}
