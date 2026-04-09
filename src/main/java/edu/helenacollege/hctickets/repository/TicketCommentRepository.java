package edu.helenacollege.hctickets.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import edu.helenacollege.hctickets.model.TicketComment;

public interface TicketCommentRepository extends JpaRepository<TicketComment, Integer> {
	List<TicketComment> findByTicketIdOrderBySolutionCommentDescCommentDateDesc(Integer ticketId);
}
