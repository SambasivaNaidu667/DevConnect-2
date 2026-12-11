package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

@Service
@Transactional(readOnly = true)
public class DeveloperServiceImpl implements DeveloperService {
    private final DeveloperRepository developers;
    private final SkillRepository skills;
    private final Validator validator;

    public DeveloperServiceImpl(DeveloperRepository developers, SkillRepository skills, Validator validator) {
        this.developers = developers;
        this.skills = skills;
        this.validator = validator;
    }

    @Override
    public List<DeveloperResponse> getAllDevelopers() {
        return developers.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public DeveloperResponse getDeveloperById(Long id) {
        return toResponse(requireDeveloper(id));
    }

    @Override
    public List<DeveloperResponse> getDevelopersBySkill(String skill) {
        return developers.getDeveloperBySkill(skill).stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public DeveloperResponse createDeveloper(CreateDeveloperRequestDTO request) {
        return write(new Developer(), request, field -> true);
    }

    @Override
    @Transactional
    public DeveloperResponse replaceDeveloper(Long id, CreateDeveloperRequestDTO request) {
        rejectViolations(validator.validate(request));
        return write(requireDeveloper(id), request, field -> true);
    }

    @Override
    @Transactional
    public DeveloperResponse updateDeveloper(Long id, PatchDeveloperRequest request) {
        Developer developer = requireDeveloper(id);
        for (String field : request.suppliedFields()) {
            rejectViolations(validator.validateProperty(request, field));
        }
        return write(developer, request, request::has);
    }

    private Developer requireDeveloper(Long id) {
        return developers.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found"));
    }

    private void rejectViolations(Set<? extends ConstraintViolation<?>> violations) {
        if (!violations.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, violations.iterator().next().getMessage());
        }
    }

    private DeveloperResponse write(Developer developer, CreateDeveloperRequestDTO request, Predicate<String> has) {
        if (has.test("email") || has.test("phoneNumber")) {
            String email = has.test("email") ? request.getEmail() : developer.getEmail();
            String phone = has.test("phoneNumber") ? request.getPhoneNumber() : developer.getPhoneNumber();
            if (developers.contactInUse(email, phone, developer.getDeveloperId())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Email or phone number is already in use");
            }
            developer.setEmail(email);
            developer.setPhoneNumber(phone);
        }
        if (has.test("name")) {
            developer.setName(request.getName());
        }
        if (has.test("bio")) {
            developer.setBio(request.getBio());
        }
        if (has.test("githubUrl")) {
            developer.setGitHubURL(checkUrlLength(request.getGithubUrl()));
        }
        if (has.test("linkedInUrl")) {
            developer.setLinkedInURL(checkUrlLength(request.getLinkedInUrl()));
        }
        if (has.test("yearsOfExperience")) {
            developer.setYearsOfExperience(request.getYearsOfExperience());
        }
        if (has.test("skillIds")) {
            developer.setSkills(SkillLookup.resolve(skills, request.getSkillIds()));
        }

        try {
            return toResponse(developers.saveAndFlush(developer));
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Developer conflicts with existing data", ex);
        }
    }

    private String checkUrlLength(String url) {
        if (url != null && url.length() > 255) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Link must be at most 255 characters");
        }
        return url;
    }

    private DeveloperResponse toResponse(Developer developer) {
        return new DeveloperResponse(developer.getDeveloperId(), developer.getName(), developer.getEmail(),
                developer.getPhoneNumber(), developer.getBio(), developer.getGitHubURL(), developer.getLinkedInURL(),
                developer.getYearsOfExperience(), SkillLookup.ids(developer.getSkills()),
                developer.getCreatedAt(), developer.getUpdatedAt());
    }
}
