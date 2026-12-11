package com.devconnect.DevConnect.dto.developer;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PatchDeveloperRequest extends CreateDeveloperRequestDTO {
    private final Set<String> suppliedFields = new HashSet<>();

    public boolean has(String field) {
        return suppliedFields.contains(field);
    }

    public Set<String> suppliedFields() {
        return Set.copyOf(suppliedFields);
    }

    @Override
    public void setName(String name) {
        super.setName(name);
        suppliedFields.add("name");
    }

    @Override
    public void setEmail(String email) {
        super.setEmail(email);
        suppliedFields.add("email");
    }

    @Override
    public void setPhoneNumber(String phoneNumber) {
        super.setPhoneNumber(phoneNumber);
        suppliedFields.add("phoneNumber");
    }

    @Override
    public void setBio(String bio) {
        super.setBio(bio);
        suppliedFields.add("bio");
    }

    @Override
    public void setGithubUrl(String githubUrl) {
        super.setGithubUrl(githubUrl);
        suppliedFields.add("githubUrl");
    }

    @Override
    public void setLinkedInUrl(String linkedInUrl) {
        super.setLinkedInUrl(linkedInUrl);
        suppliedFields.add("linkedInUrl");
    }

    @Override
    public void setYearsOfExperience(Double yearsOfExperience) {
        super.setYearsOfExperience(yearsOfExperience);
        suppliedFields.add("yearsOfExperience");
    }

    @Override
    public void setSkillIds(List<Long> skillIds) {
        super.setSkillIds(skillIds);
        suppliedFields.add("skillIds");
    }
}
