package com.survey.survey_be.repositories;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.survey.survey_be.entities.Role;

public interface RoleRepository extends JpaRepository<Role, Integer> {
    Optional<Role> findByName(String name);
}
