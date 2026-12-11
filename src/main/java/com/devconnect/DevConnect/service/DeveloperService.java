package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;

import java.util.List;

public interface DeveloperService {
    List<DeveloperResponse> getAllDevelopers();

    DeveloperResponse getDeveloperById(Long id);

    List<DeveloperResponse> getDevelopersBySkill(String skill);

    DeveloperResponse createDeveloper(CreateDeveloperRequestDTO request);

    DeveloperResponse replaceDeveloper(Long id, CreateDeveloperRequestDTO request);

    DeveloperResponse updateDeveloper(Long id, PatchDeveloperRequest request);
}
