package com.devconnect.DevConnect.service.Impl;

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
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;
    private final DeveloperMapper developerMapper;

    public DeveloperServiceImpl(
            DeveloperRepository developerRepository,
            SkillRepository skillRepository,
            DeveloperMapper developerMapper) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
        this.developerMapper = developerMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getAllDevelopers() {
        List<Developer> allDevelopers = developerRepository.findAll();
        return developerMapper.toResponseDTOList(allDevelopers);
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperByID(Long developerId) {
        Developer developer = developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer not found with id: " + developerId));
        return developerMapper.toResponseDTO(developer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        if (isBlank(skill)) {
            throw new BadRequestException("Skill query parameter must not be blank");
        }
        List<Developer> developersWithSkill = developerRepository.findDevelopersBySkill(skill.trim());
        return developerMapper.toResponseDTOList(developersWithSkill);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new BadRequestException("Request body is required");
        }
        validateRequiredFields(
                requestDTO.getName(),
                requestDTO.getEmail(),
                requestDTO.getPhoneNumber(),
                requestDTO.getBio(),
                requestDTO.getYearsOfExperience()
        );

        String email = requestDTO.getEmail().trim();
        String phoneNumber = requestDTO.getPhoneNumber().trim();
        String linkedInUrl = trimToNull(requestDTO.getLinkedInUrl());
        String gitHubUrl = trimToNull(requestDTO.getGitHubUrl());

        checkUniqueForCreate(email, phoneNumber, linkedInUrl, gitHubUrl);

        List<Skill> resolvedSkills = resolveSkills(requestDTO.getSkills());
        Developer newDeveloper = developerMapper.toEntity(requestDTO, resolvedSkills);
        Developer savedDeveloper = developerRepository.save(newDeveloper);
        return developerMapper.toResponseDTO(savedDeveloper);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new BadRequestException("Request body is required");
        }
        Developer existing = developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer not found with id: " + developerId));

        validateRequiredFields(
                requestDTO.getName(),
                requestDTO.getEmail(),
                requestDTO.getPhoneNumber(),
                requestDTO.getBio(),
                requestDTO.getYearsOfExperience()
        );

        String email = requestDTO.getEmail().trim();
        String phoneNumber = requestDTO.getPhoneNumber().trim();
        String linkedInUrl = trimToNull(requestDTO.getLinkedInUrl());
        String gitHubUrl = trimToNull(requestDTO.getGitHubUrl());

        checkUniqueForUpdate(developerId, email, phoneNumber, linkedInUrl, gitHubUrl);

        existing.setName(requestDTO.getName().trim());
        existing.setEmail(email);
        existing.setPhoneNumber(phoneNumber);
        existing.setBio(requestDTO.getBio().trim());
        existing.setCity(trimToNull(requestDTO.getCity()));
        existing.setYearsOfExperience(requestDTO.getYearsOfExperience());
        existing.setLinkedInURL(linkedInUrl);
        existing.setGithubInURL(gitHubUrl);
        existing.setSkills(resolveSkills(requestDTO.getSkills()));

        Developer saved = developerRepository.save(existing);
        return developerMapper.toResponseDTO(saved);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new BadRequestException("Request body is required");
        }
        Developer existing = developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer not found with id: " + developerId));

        if (requestDTO.isNameProvided()) {
            if (isBlank(requestDTO.getName())) {
                throw new BadRequestException("Name must not be null or blank");
            }
            existing.setName(requestDTO.getName().trim());
        }

        if (requestDTO.isEmailProvided()) {
            if (isBlank(requestDTO.getEmail())) {
                throw new BadRequestException("Email must not be null or blank");
            }
            String email = requestDTO.getEmail().trim();
            if (developerRepository.existsByEmailAndDeveloperIdNot(email, developerId)) {
                throw new ConflictException("Developer with email already exists: " + email);
            }
            existing.setEmail(email);
        }

        if (requestDTO.isPhoneNumberProvided()) {
            if (isBlank(requestDTO.getPhoneNumber())) {
                throw new BadRequestException("Phone number must not be null or blank");
            }
            String phoneNumber = requestDTO.getPhoneNumber().trim();
            if (developerRepository.existsByPhoneNumberAndDeveloperIdNot(phoneNumber, developerId)) {
                throw new ConflictException("Developer with phone number already exists: " + phoneNumber);
            }
            existing.setPhoneNumber(phoneNumber);
        }

        if (requestDTO.isBioProvided()) {
            if (isBlank(requestDTO.getBio())) {
                throw new BadRequestException("Bio must not be null or blank");
            }
            existing.setBio(requestDTO.getBio().trim());
        }

        if (requestDTO.isCityProvided()) {
            existing.setCity(trimToNull(requestDTO.getCity()));
        }

        if (requestDTO.isYearsOfExperienceProvided()) {
            Double yoe = requestDTO.getYearsOfExperience();
            if (yoe != null && (yoe < 0.0 || yoe > 60.0)) {
                throw new BadRequestException("Years of experience must be between 0 and 60");
            }
            existing.setYearsOfExperience(yoe);
        }

        if (requestDTO.isLinkedInUrlProvided()) {
            String linkedInUrl = trimToNull(requestDTO.getLinkedInUrl());
            if (linkedInUrl != null && developerRepository.existsByLinkedInURLAndDeveloperIdNot(linkedInUrl, developerId)) {
                throw new ConflictException("Developer with LinkedIn URL already exists: " + linkedInUrl);
            }
            existing.setLinkedInURL(linkedInUrl);
        }

        if (requestDTO.isGitHubUrlProvided()) {
            String gitHubUrl = trimToNull(requestDTO.getGitHubUrl());
            if (gitHubUrl != null && developerRepository.existsByGithubInURLAndDeveloperIdNot(gitHubUrl, developerId)) {
                throw new ConflictException("Developer with GitHub URL already exists: " + gitHubUrl);
            }
            existing.setGithubInURL(gitHubUrl);
        }

        if (requestDTO.isSkillsProvided()) {
            existing.setSkills(resolveSkills(requestDTO.getSkills()));
        }

        Developer saved = developerRepository.save(existing);
        return developerMapper.toResponseDTO(saved);
    }

    private void validateRequiredFields(
            String name,
            String email,
            String phoneNumber,
            String bio,
            Double yearsOfExperience) {
        if (isBlank(name)) {
            throw new BadRequestException("Name is required and must not be blank");
        }
        if (isBlank(email)) {
            throw new BadRequestException("Email is required and must not be blank");
        }
        if (isBlank(phoneNumber)) {
            throw new BadRequestException("Phone number is required and must not be blank");
        }
        if (isBlank(bio)) {
            throw new BadRequestException("Bio is required and must not be blank");
        }
        if (yearsOfExperience != null && (yearsOfExperience < 0.0 || yearsOfExperience > 60.0)) {
            throw new BadRequestException("Years of experience must be between 0 and 60");
        }
    }

    private void checkUniqueForCreate(String email, String phoneNumber, String linkedInUrl, String gitHubUrl) {
        if (developerRepository.existsByEmail(email)) {
            throw new ConflictException("Developer with email already exists: " + email);
        }
        if (developerRepository.existsByPhoneNumber(phoneNumber)) {
            throw new ConflictException("Developer with phone number already exists: " + phoneNumber);
        }
        if (linkedInUrl != null && developerRepository.existsByLinkedInURL(linkedInUrl)) {
            throw new ConflictException("Developer with LinkedIn URL already exists: " + linkedInUrl);
        }
        if (gitHubUrl != null && developerRepository.existsByGithubInURL(gitHubUrl)) {
            throw new ConflictException("Developer with GitHub URL already exists: " + gitHubUrl);
        }
    }

    private void checkUniqueForUpdate(
            Long developerId,
            String email,
            String phoneNumber,
            String linkedInUrl,
            String gitHubUrl) {
        if (developerRepository.existsByEmailAndDeveloperIdNot(email, developerId)) {
            throw new ConflictException("Developer with email already exists: " + email);
        }
        if (developerRepository.existsByPhoneNumberAndDeveloperIdNot(phoneNumber, developerId)) {
            throw new ConflictException("Developer with phone number already exists: " + phoneNumber);
        }
        if (linkedInUrl != null && developerRepository.existsByLinkedInURLAndDeveloperIdNot(linkedInUrl, developerId)) {
            throw new ConflictException("Developer with LinkedIn URL already exists: " + linkedInUrl);
        }
        if (gitHubUrl != null && developerRepository.existsByGithubInURLAndDeveloperIdNot(gitHubUrl, developerId)) {
            throw new ConflictException("Developer with GitHub URL already exists: " + gitHubUrl);
        }
    }

    private List<Skill> resolveSkills(List<String> skillNames) {
        if (skillNames == null || skillNames.isEmpty()) {
            return Collections.emptyList();
        }
        Set<String> seenLower = new LinkedHashSet<>();
        List<Skill> resolved = new ArrayList<>();
        for (String rawName : skillNames) {
            if (isBlank(rawName)) {
                continue;
            }
            String trimmed = rawName.trim();
            String key = trimmed.toLowerCase();
            if (!seenLower.add(key)) {
                continue;
            }
            Skill skill = skillRepository.findByNameIgnoreCase(trimmed)
                    .orElseGet(() -> skillRepository.save(new Skill(trimmed, "GENERAL")));
            resolved.add(skill);
        }
        return resolved;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
