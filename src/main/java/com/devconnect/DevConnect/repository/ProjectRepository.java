
package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    @Query("SELECT DISTINCT p FROM Project p JOIN p.techStack s WHERE LOWER(s.name) = LOWER(:skill)")
    List<Project> findBySkill(@Param("skill") String skill);

    @Query("SELECT DISTINCT p FROM Project p JOIN p.owner d WHERE d.developerId = :developerId")
    List<Project> findByDeveloperId(@Param("developerId") Long developerId);
}
