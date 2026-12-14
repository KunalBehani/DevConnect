package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/developers")
public class DeveloperController {

    private final DeveloperService developerService;

    public DeveloperController(DeveloperService developerService) {
        this.developerService = developerService;
    }

    @GetMapping
    public ResponseEntity<List<DeveloperResponseDTO>> getAllDevelopers() {
        List<DeveloperResponseDTO> allDevelopers = developerService.getAllDevelopers();
        if (allDevelopers == null || allDevelopers.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(allDevelopers);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DeveloperResponseDTO> getDeveloperByID(@PathVariable Long id) {
        return ResponseEntity.ok(developerService.getDeveloperByID(id));
    }

    @GetMapping("/search")
    public ResponseEntity<List<DeveloperResponseDTO>> getDevelopersBySkill(@RequestParam String skill) {
        List<DeveloperResponseDTO> developersWithSkills = developerService.getDevelopersBySkill(skill);
        if (developersWithSkills == null || developersWithSkills.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(developersWithSkills);
    }

    @PostMapping
    public ResponseEntity<DeveloperResponseDTO> addDeveloper(@RequestBody CreateDeveloperRequestDTO request) {
        DeveloperResponseDTO responseDTO = developerService.addDeveloper(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DeveloperResponseDTO> replaceDeveloper(
            @PathVariable Long id,
            @RequestBody UpdateDeveloperRequestDTO request) {
        return ResponseEntity.ok(developerService.replaceDeveloper(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<DeveloperResponseDTO> updateDeveloper(
            @PathVariable Long id,
            @RequestBody PatchDeveloperRequestDTO request) {
        return ResponseEntity.ok(developerService.updateDeveloper(id, request));
    }
}
