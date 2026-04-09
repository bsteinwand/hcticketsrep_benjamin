package edu.helenacollege.hctickets.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import edu.helenacollege.hctickets.model.UserApplicationRole;

public interface UserApplicationRoleRepository extends JpaRepository<UserApplicationRole, Integer> {
	Optional<UserApplicationRole> findByUserIdAndApplicationIdAndStatus(
			Integer userId,
			Integer applicationId,
			String status
		);
}