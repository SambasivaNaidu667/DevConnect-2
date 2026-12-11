package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

final class SkillLookup {
    private SkillLookup() {}

    static List<Skill> resolve(SkillRepository repository, List<Long> ids) {
        if (ids == null || ids.stream().anyMatch(id -> id == null || id <= 0)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "skillIds must be an array of positive IDs");
        }
        Set<Long> uniqueIds = new LinkedHashSet<>(ids);
        List<Skill> skills = repository.findAllById(uniqueIds);
        if (skills.size() != uniqueIds.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "One or more skill IDs do not exist");
        }
        return skills;
    }

    static List<Long> ids(List<Skill> skills) {
        return skills.stream().map(Skill::getId).sorted().toList();
    }
}
