package edu.helenacollege.hctickets.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import edu.helenacollege.hctickets.model.Ticket;

public interface TicketRepository extends JpaRepository<Ticket, Integer> {
    List<Ticket> findByApplication_IdAndTitleStartingWith(Integer applicationId, String titlePrefix);
}
