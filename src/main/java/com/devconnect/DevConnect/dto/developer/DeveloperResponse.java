package com.devconnect.DevConnect.dto.developer;

import java.time.LocalDateTime;
import java.util.List;

public record DeveloperResponse(
        Long developerId,
        String name,
        String email,
        String phoneNumber,
        String bio,
        String githubUrl,
        String linkedInUrl,
        Double yearsOfExperience,
        List<Long> skillIds,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
