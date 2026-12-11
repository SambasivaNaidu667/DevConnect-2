package com.devconnect.DevConnect;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectMemberRole;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class DevConnectApplicationTests {
    @Autowired
    private EntityManager entities;

    @Autowired
    private DeveloperRepository developers;

    @Autowired
    private ProjectRepository projects;

    @Test
    void contextLoads() {
    }

    @Test
    @Transactional
    void skillAndDeveloperQueriesReturnEachMatchingRecordOnce() {
        String skillName = UUID.randomUUID().toString();
        Skill first = new Skill(skillName, "Language");
        Skill second = new Skill(skillName.toUpperCase(java.util.Locale.ROOT), "Framework");
        entities.persist(first);
        entities.persist(second);

        Developer owner = developer();
        owner.setSkills(List.of(first, second));
        Developer member = developer();
        Developer outsider = developer();

        Project project = new Project();
        project.setProjectTitle("Lab project");
        project.setDescription("Repository test");
        project.setOwner(owner);
        project.setTechStack(List.of(first, second));
        entities.persist(project);
        entities.persist(new ProjectMember(owner, project, ProjectMemberRole.OWNER));
        entities.persist(new ProjectMember(member, project, ProjectMemberRole.MENTOR));
        entities.flush();
        entities.clear();

        assertThat(developers.getDeveloperBySkill(skillName)).extracting(Developer::getDeveloperId)
                .containsExactly(owner.getDeveloperId());
        assertThat(projects.findBySkill(skillName)).extracting(Project::getProjectId)
                .containsExactly(project.getProjectId());
        assertThat(projects.findByDeveloperId(owner.getDeveloperId())).extracting(Project::getProjectId)
                .containsExactly(project.getProjectId());
        assertThat(projects.findByDeveloperId(member.getDeveloperId())).extracting(Project::getProjectId)
                .containsExactly(project.getProjectId());
        assertThat(projects.findByDeveloperId(outsider.getDeveloperId())).isEmpty();
    }

    private Developer developer() {
        UUID key = UUID.randomUUID();
        Developer developer = new Developer("Test developer", key + "@example.com", key.toString());
        developer.setBio("Repository test");
        entities.persist(developer);
        return developer;
    }
}
