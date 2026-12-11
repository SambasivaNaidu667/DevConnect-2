package com.devconnect.DevConnect.dto.project;

import java.time.LocalDateTime;
import java.util.List;

public record ProjectResponse(
        Long projectId,
        String projectTitle,
        String description,
        Long ownerId,
        String githubUrl,
        List<Long> skillIds,
        LocalDateTime createdAt
) {}
