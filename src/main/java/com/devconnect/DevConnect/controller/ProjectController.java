package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.project.ProjectRequest;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {
    private final ProjectService service;

    public ProjectController(ProjectService service) {
        this.service = service;
    }

    @GetMapping
    public List<ProjectResponse> getAllProjects() {
        return service.getAllProjects();
    }

    @GetMapping("/{id}")
    public ProjectResponse getProjectById(@PathVariable Long id) {
        return service.getProjectById(id);
    }

    @GetMapping("/search")
    public List<ProjectResponse> getProjectsBySkill(@RequestParam String skill) {
        return service.getProjectsBySkill(skill);
    }

    @GetMapping("/developers/{id}")
    public List<ProjectResponse> getProjectsByDeveloperId(@PathVariable Long id) {
        return service.getProjectsByDeveloperId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProjectResponse createProject(@RequestBody ProjectRequest request) {
        return service.createProject(request);
    }

    @PutMapping("/{id}")
    public ProjectResponse replaceProject(@PathVariable Long id,
                                        @RequestBody ProjectRequest request) {
        return service.replaceProject(id, request);
    }

    @PatchMapping("/{id}")
    public ProjectResponse updateProject(@PathVariable Long id, @RequestBody PatchProjectRequest request) {
        return service.updateProject(id, request);
    }
}
