package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.ProjectRequest;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;

import java.util.List;

public interface ProjectService {
    List<ProjectResponse> getAllProjects();

    ProjectResponse getProjectById(Long id);

    List<ProjectResponse> getProjectsBySkill(String skill);

    List<ProjectResponse> getProjectsByDeveloperId(Long id);

    ProjectResponse createProject(ProjectRequest request);

    ProjectResponse replaceProject(Long id, ProjectRequest request);

    ProjectResponse updateProject(Long id, PatchProjectRequest request);
}
