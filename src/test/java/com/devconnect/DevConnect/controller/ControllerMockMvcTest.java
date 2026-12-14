package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperSummaryDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.exception.ConflictException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.ProjectStatus;
import com.devconnect.DevConnect.service.DeveloperService;
import com.devconnect.DevConnect.service.ProjectService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ControllerMockMvcTest {

    private MockMvc mockMvc;

    @Mock
    private DeveloperService developerService;

    @Mock
    private ProjectService projectService;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(
                new DeveloperController(developerService),
                new ProjectController(projectService)
        ).build();
    }

    @Test
    void createDeveloper_returns201Created() throws Exception {
        DeveloperResponseDTO dto = new DeveloperResponseDTO();
        dto.setDeveloperId(1L);
        dto.setName("Alice");
        dto.setEmail("alice@example.com");

        when(developerService.addDeveloper(any())).thenReturn(dto);

        mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Alice\",\"email\":\"alice@example.com\",\"phoneNumber\":\"9999999999\",\"bio\":\"Backend dev\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.developerId").value(1))
                .andExpect(jsonPath("$.name").value("Alice"));
    }

    @Test
    void createDeveloper_duplicate_returns409Conflict() throws Exception {
        when(developerService.addDeveloper(any())).thenThrow(new ConflictException("Duplicate email"));

        mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Alice\",\"email\":\"alice@example.com\",\"phoneNumber\":\"9999999999\",\"bio\":\"Backend dev\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void getDeveloperById_missing_returns404NotFound() throws Exception {
        when(developerService.getDeveloperByID(99L)).thenThrow(new ResourceNotFoundException("Not found"));

        mockMvc.perform(get("/api/v1/developers/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void searchDevelopers_nonMatchingSkill_returns204NoContent() throws Exception {
        when(developerService.getDevelopersBySkill("Rust")).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/v1/developers/search").param("skill", "Rust"))
                .andExpect(status().isNoContent());
    }

    @Test
    void patchDeveloper_tracksProvidedFieldsOnly() throws Exception {
        DeveloperResponseDTO dto = new DeveloperResponseDTO();
        dto.setDeveloperId(1L);
        dto.setName("Alice");
        dto.setCity(null);

        when(developerService.updateDeveloper(eq(1L), argThat(patch ->
                !patch.isNameProvided() && patch.isCityProvided() && patch.getCity() == null
        ))).thenReturn(dto);

        mockMvc.perform(patch("/api/v1/developers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"city\":null}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.developerId").value(1));
    }

    @Test
    void createProject_returns201Created() throws Exception {
        ProjectResponseDTO dto = new ProjectResponseDTO();
        dto.setProjectId(10L);
        dto.setTitle("DevConnect");
        dto.setStatus(ProjectStatus.OPEN);
        dto.setOwner(new DeveloperSummaryDTO(1L, "Alice", "alice@example.com"));

        when(projectService.createProject(any())).thenReturn(dto);

        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"DevConnect\",\"description\":\"Platform\",\"ownerId\":1}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.projectId").value(10))
                .andExpect(jsonPath("$.owner.developerId").value(1));
    }

    @Test
    void getProjectsByDeveloperId_returns200Ok() throws Exception {
        ProjectResponseDTO dto = new ProjectResponseDTO();
        dto.setProjectId(10L);
        dto.setTitle("DevConnect");
        dto.setStatus(ProjectStatus.OPEN);

        when(projectService.getProjectsByDeveloperId(1L)).thenReturn(List.of(dto));

        mockMvc.perform(get("/api/v1/projects/developer/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].projectId").value(10));
    }
}
