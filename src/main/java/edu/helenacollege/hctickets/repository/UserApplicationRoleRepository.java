package edu.helenacollege.hctickets.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import edu.helenacollege.hctickets.model.UserApplicationRole;

public interface UserApplicationRoleRepository extends JpaRepository<UserApplicationRole, Integer> {
	Optional<UserApplicationRole> findByUserIdAndApplicationIdAndStatus(
			Integer userId,
			Integer applicationId,
			String status
		);
	@Query("""
	        SELECT uar
	        FROM UserApplicationRole uar
	        JOIN FETCH uar.user u
	        WHERE uar.application.id = :applicationId
	          AND UPPER(uar.status) = 'ACTIVE'
	          AND UPPER(u.status) = 'ACTIVE'
	    """)
	    List<UserApplicationRole> findActiveUsersByApplicationId(@Param("applicationId") Integer applicationId);
	
	
}