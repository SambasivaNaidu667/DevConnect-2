package com.devconnect.DevConnect.dto.project;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PatchProjectRequest extends ProjectRequest {
    private final Set<String> suppliedFields = new HashSet<>();

    public boolean has(String field) {
        return suppliedFields.contains(field);
    }

    @Override
    public void setProjectTitle(String projectTitle) {
        super.setProjectTitle(projectTitle);
        suppliedFields.add("projectTitle");
    }

    @Override
    public void setDescription(String description) {
        super.setDescription(description);
        suppliedFields.add("description");
    }

    @Override
    public void setOwnerId(Long ownerId) {
        super.setOwnerId(ownerId);
        suppliedFields.add("ownerId");
    }

    @Override
    public void setGithubUrl(String githubUrl) {
        super.setGithubUrl(githubUrl);
        suppliedFields.add("githubUrl");
    }

    @Override
    public void setSkillIds(List<Long> skillIds) {
        super.setSkillIds(skillIds);
        suppliedFields.add("skillIds");
    }
}
