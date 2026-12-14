package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.ConflictException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.DeveloperMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.Impl.DeveloperServiceImpl;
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
class DeveloperServiceImplTest {

    @Mock
    private DeveloperRepository developerRepository;

    @Mock
    private SkillRepository skillRepository;

    private DeveloperServiceImpl developerService;

    @BeforeEach
    void setUp() {
        developerService = new DeveloperServiceImpl(developerRepository, skillRepository, new DeveloperMapper());
    }

    @Test
    void addDeveloper_createsAndReturnsDto() {
        CreateDeveloperRequestDTO request = new CreateDeveloperRequestDTO(
                "Alice", "alice@example.com", "+919876543210",
                "Backend engineer", "Bengaluru", 3.5,
                "https://github.com/alice", "https://linkedin.com/in/alice",
                List.of("Java", "Spring Boot")
        );

        Skill javaSkill = new Skill("Java", "GENERAL");
        javaSkill.setSkillId(1L);
        Skill springSkill = new Skill("Spring Boot", "GENERAL");
        springSkill.setSkillId(2L);

        when(developerRepository.existsByEmail("alice@example.com")).thenReturn(false);
        when(developerRepository.existsByPhoneNumber("+919876543210")).thenReturn(false);
        when(developerRepository.existsByLinkedInURL("https://linkedin.com/in/alice")).thenReturn(false);
        when(developerRepository.existsByGithubInURL("https://github.com/alice")).thenReturn(false);
        when(skillRepository.findByNameIgnoreCase("Java")).thenReturn(Optional.of(javaSkill));
        when(skillRepository.findByNameIgnoreCase("Spring Boot")).thenReturn(Optional.empty());
        when(skillRepository.save(any(Skill.class))).thenReturn(springSkill);
        when(developerRepository.save(any(Developer.class))).thenAnswer(inv -> {
            Developer d = inv.getArgument(0);
            d.setDeveloperId(10L);
            return d;
        });

        DeveloperResponseDTO response = developerService.addDeveloper(request);

        assertEquals(10L, response.getDeveloperId());
        assertEquals("Alice", response.getName());
        assertEquals(2, response.getSkills().size());
    }

    @Test
    void addDeveloper_duplicateEmail_throwsConflict() {
        CreateDeveloperRequestDTO request = new CreateDeveloperRequestDTO(
                "Alice", "alice@example.com", "+919876543210",
                "Bio", null, 2.0, null, null, null
        );
        when(developerRepository.existsByEmail("alice@example.com")).thenReturn(true);

        assertThrows(ConflictException.class, () -> developerService.addDeveloper(request));
        verify(developerRepository, never()).save(any());
    }

    @Test
    void getDeveloperById_missing_throwsNotFound() {
        when(developerRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> developerService.getDeveloperByID(999L));
    }

    @Test
    void replaceDeveloper_replacesAllMutableFieldsAndPreservesId() {
        Developer existing = new Developer(1L, "Old Name", "old@example.com", "1111111111");
        existing.setBio("Old bio");
        existing.setCity("Mumbai");

        UpdateDeveloperRequestDTO update = new UpdateDeveloperRequestDTO();
        update.setName("New Name");
        update.setEmail("new@example.com");
        update.setPhoneNumber("2222222222");
        update.setBio("New bio");
        update.setCity(null);
        update.setYearsOfExperience(5.0);
        update.setSkills(List.of("PostgreSQL"));

        Skill pgSkill = new Skill("PostgreSQL", "GENERAL");
        pgSkill.setSkillId(3L);

        when(developerRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(developerRepository.existsByEmailAndDeveloperIdNot("new@example.com", 1L)).thenReturn(false);
        when(developerRepository.existsByPhoneNumberAndDeveloperIdNot("2222222222", 1L)).thenReturn(false);
        when(skillRepository.findByNameIgnoreCase("PostgreSQL")).thenReturn(Optional.of(pgSkill));
        when(developerRepository.save(any(Developer.class))).thenAnswer(inv -> inv.getArgument(0));

        DeveloperResponseDTO response = developerService.replaceDeveloper(1L, update);

        assertEquals(1L, response.getDeveloperId());
        assertEquals("New Name", response.getName());
        assertNull(response.getCity());
        assertEquals(1, response.getSkills().size());
        assertEquals("PostgreSQL", response.getSkills().get(0).getName());
    }

    @Test
    void updateDeveloper_patchLeavesOmittedFieldsUntouchedAndClearsExplicitNullOptionalField() {
        Developer existing = new Developer(1L, "Alice", "alice@example.com", "9999999999");
        existing.setBio("Original bio");
        existing.setCity("Delhi");
        existing.setYearsOfExperience(4.0);
        Skill java = new Skill("Java", "GENERAL");
        java.setSkillId(1L);
        existing.setSkills(List.of(java));

        PatchDeveloperRequestDTO patch = new PatchDeveloperRequestDTO();
        patch.setBio("Updated bio");
        patch.setCity(null); // explicit null clears optional field

        when(developerRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(developerRepository.save(any(Developer.class))).thenAnswer(inv -> inv.getArgument(0));

        DeveloperResponseDTO response = developerService.updateDeveloper(1L, patch);

        assertEquals("Alice", response.getName());
        assertEquals("alice@example.com", response.getEmail());
        assertEquals("Updated bio", response.getBio());
        assertNull(response.getCity());
        assertEquals(4.0, response.getYearsOfExperience());
        assertEquals(1, response.getSkills().size());
    }

    @Test
    void updateDeveloper_patchExplicitNullOnRequiredField_throwsBadRequest() {
        Developer existing = new Developer(1L, "Alice", "alice@example.com", "9999999999");
        existing.setBio("Original bio");

        PatchDeveloperRequestDTO patch = new PatchDeveloperRequestDTO();
        patch.setName(null);

        when(developerRepository.findById(1L)).thenReturn(Optional.of(existing));

        assertThrows(BadRequestException.class, () -> developerService.updateDeveloper(1L, patch));
    }
}
