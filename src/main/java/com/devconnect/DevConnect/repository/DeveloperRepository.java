package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Developer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DeveloperRepository extends JpaRepository<Developer, Long> {
    @Query("""
            SELECT COUNT(d) > 0 FROM Developer d
            WHERE (d.email = :email OR d.phoneNumber = :phoneNumber)
              AND (:id IS NULL OR d.developerId <> :id)
            """)
    boolean contactInUse(@Param("email") String email, @Param("phoneNumber") String phoneNumber,
                         @Param("id") Long id);

    @Query("SELECT DISTINCT d FROM Developer d JOIN d.skills s WHERE LOWER(s.name) = LOWER(:skill)")
    List<Developer> getDeveloperBySkill(@Param("skill") String skill);
}
