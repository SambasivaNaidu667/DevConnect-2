package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.util.List;
import java.util.function.Predicate;

@Service
@Transactional(readOnly = true)
public class ProjectServiceImpl implements ProjectService {
    private final ProjectRepository projects;
    private final DeveloperRepository developers;
    private final SkillRepository skills;

    public ProjectServiceImpl(ProjectRepository projects, DeveloperRepository developers, SkillRepository skills) {
        this.projects = projects;
        this.developers = developers;
        this.skills = skills;
    }

    @Override
    public List<ProjectResponse> getAllProjects() {
        return projects.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public ProjectResponse getProjectById(Long id) {
        return toResponse(requireProject(id));
    }

    @Override
    public List<ProjectResponse> getProjectsBySkill(String skill) {
        return projects.findBySkill(skill).stream().map(this::toResponse).toList();
    }

    @Override
    public List<ProjectResponse> getProjectsByDeveloperId(Long id) {
        if (!developers.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found");
        }
        return projects.findByDeveloperId(id).stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public ProjectResponse createProject(ProjectRequest request) {
        return write(new Project(), request, field -> true);
    }

    @Override
    @Transactional
    public ProjectResponse replaceProject(Long id, ProjectRequest request) {
        return write(requireProject(id), request, field -> true);
    }

    @Override
    @Transactional
    public ProjectResponse updateProject(Long id, PatchProjectRequest request) {
        return write(requireProject(id), request, request::has);
    }

    private Project requireProject(Long id) {
        return projects.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found"));
    }

    private ProjectResponse write(Project project, ProjectRequest request, Predicate<String> has) {
        if (has.test("projectTitle")) {
            project.setProjectTitle(requireText(request.getProjectTitle(), "projectTitle"));
        }
        if (has.test("description")) {
            project.setDescription(requireText(request.getDescription(), "description"));
        }
        if (has.test("ownerId")) {
            Long ownerId = request.getOwnerId();
            if (ownerId == null || ownerId <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ownerId must be a positive ID");
            }
            project.setOwner(developers.findById(ownerId).orElseThrow(
                    () -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Project owner does not exist")));
        }
        if (has.test("githubUrl")) {
            project.setGithubUrl(checkGithubUrl(request.getGithubUrl()));
        }
        if (has.test("skillIds")) {
            project.setTechStack(SkillLookup.resolve(skills, request.getSkillIds()));
        }
        return toResponse(projects.saveAndFlush(project));
    }

    private String requireText(String value, String field) {
        if (value == null || value.isBlank() || value.length() > 255) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    field + " is required and must be at most 255 characters");
        }
        return value;
    }

    private String checkGithubUrl(String value) {
        if (value == null) {
            return null;
        }
        try {
            URI uri = URI.create(value);
            if (value.length() <= 255 && uri.getHost() != null
                    && ("https".equalsIgnoreCase(uri.getScheme()) || "http".equalsIgnoreCase(uri.getScheme()))) {
                return value;
            }
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid githubUrl", ex);
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "githubUrl must be an HTTP(S) URL up to 255 characters");
    }

    private ProjectResponse toResponse(Project project) {
        return new ProjectResponse(project.getProjectId(), project.getProjectTitle(), project.getDescription(),
                project.getOwner().getDeveloperId(), project.getGithubUrl(), SkillLookup.ids(project.getTechStack()),
                project.getCreatedAt());
    }
}
