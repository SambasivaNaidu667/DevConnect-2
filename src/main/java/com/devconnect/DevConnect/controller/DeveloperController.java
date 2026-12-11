package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.service.DeveloperService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/developers")
public class DeveloperController {
    private final DeveloperService service;

    public DeveloperController(DeveloperService service) {
        this.service = service;
    }

    @GetMapping
    public List<DeveloperResponse> getAllDevelopers() {
        return service.getAllDevelopers();
    }

    @GetMapping("/{id}")
    public DeveloperResponse getDeveloperById(@PathVariable Long id) {
        return service.getDeveloperById(id);
    }

    @GetMapping("/search")
    public List<DeveloperResponse> getDevelopersBySkill(@RequestParam String skill) {
        return service.getDevelopersBySkill(skill);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DeveloperResponse createDeveloper(
            @Valid @RequestBody CreateDeveloperRequestDTO createDeveloperRequestDTO) {
        return service.createDeveloper(createDeveloperRequestDTO);
    }

    @PutMapping("/{id}")
    public DeveloperResponse replaceDeveloper(@PathVariable Long id, @RequestBody CreateDeveloperRequestDTO request) {
        return service.replaceDeveloper(id, request);
    }

    @PatchMapping("/{id}")
    public DeveloperResponse updateDeveloper(@PathVariable Long id, @RequestBody PatchDeveloperRequest request) {
        return service.updateDeveloper(id, request);
    }
}
