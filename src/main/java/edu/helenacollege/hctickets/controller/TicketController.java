package edu.helenacollege.hctickets.controller;

import java.time.OffsetDateTime;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import edu.helenacollege.hctickets.dto.TicketDuplicateDto;
import edu.helenacollege.hctickets.model.Ticket;
import edu.helenacollege.hctickets.model.User;
import edu.helenacollege.hctickets.model.UserApplicationRole;
import edu.helenacollege.hctickets.repository.TicketRepository;
import edu.helenacollege.hctickets.repository.UserApplicationRoleRepository;
import edu.helenacollege.hctickets.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/ticket")
public class TicketController {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final UserApplicationRoleRepository userApplicationRoleRepository;

    public TicketController(
            TicketRepository ticketRepository,
            UserRepository userRepository,
            UserApplicationRoleRepository userApplicationRoleRepository) {
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
        this.userApplicationRoleRepository = userApplicationRoleRepository;
    }

    @GetMapping("/{ticketId}")
    public String viewTicket(@PathVariable Integer ticketId, Model model) {
        Ticket ticket = ticketRepository.findById(ticketId).orElse(null);

        if (ticket == null) {
            model.addAttribute("errorMessage", "Invalid ticket id: " + ticketId);
            return "ticket/error";
        }

        model.addAttribute("ticket", ticket);
        return "ticket/detail";
    }

    @GetMapping("/{ticketId}/duplicate")
    public String duplicateTicketForm(@PathVariable Integer ticketId, Model model) {
        Ticket originalTicket = ticketRepository.findById(ticketId).orElse(null);

        if (originalTicket == null) {
            model.addAttribute("errorMessage", "Invalid ticket id: " + ticketId);
            return "ticket/error";
        }

        String duplicateTitle = buildDuplicateTitle(originalTicket);

        List<UserApplicationRole> activeUserRoles =
                userApplicationRoleRepository.findActiveUsersByApplicationId(
                        originalTicket.getApplication().getId()
                );

        model.addAttribute("originalTicket", originalTicket);
        model.addAttribute("activeUserRoles", activeUserRoles);
        model.addAttribute("duplicateTicket", new TicketDuplicateDto(
                duplicateTitle,
                originalTicket.getDescription(),
                originalTicket.getStatus(),
                originalTicket.getCreatedBy().getId(),
                originalTicket.getApplication().getId(),
                originalTicket.getVisibility()
        ));

        return "ticket/duplicate";
    }

    @PostMapping("/{ticketId}/duplicate")
    public String duplicateTicket(
            @PathVariable Integer ticketId,
            @Valid @ModelAttribute("duplicateTicket") TicketDuplicateDto dto,
            BindingResult result,
            Model model) {

        Ticket originalTicket = ticketRepository.findById(ticketId).orElse(null);

        if (originalTicket == null) {
            model.addAttribute("errorMessage", "Invalid ticket id: " + ticketId);
            return "ticket/error";
        }

        List<UserApplicationRole> activeUserRoles =
                userApplicationRoleRepository.findActiveUsersByApplicationId(
                        originalTicket.getApplication().getId()
                );

        if (result.hasErrors()) {
            model.addAttribute("originalTicket", originalTicket);
            model.addAttribute("activeUserRoles", activeUserRoles);
            return "ticket/duplicate";
        }

        User newCreatedBy = userRepository.findById(dto.createdByUserId())
                .orElseThrow(() -> new EntityNotFoundException("CreatedBy user not found."));

        Ticket newTicket = new Ticket();
        newTicket.setTitle(dto.title().trim());
        newTicket.setDescription(dto.description().trim());
        newTicket.setStatus(dto.status().trim());
        newTicket.setCreatedBy(newCreatedBy);
        newTicket.setApplication(originalTicket.getApplication());
        newTicket.setCreationDate(OffsetDateTime.now());
        newTicket.setVisibility(dto.visibility().trim());

        
        newTicket.setClosedDate(originalTicket.getClosedDate());
        newTicket.setClosedBy(originalTicket.getClosedBy());

        Ticket savedTicket = ticketRepository.save(newTicket);

        return "redirect:/ticket/" + savedTicket.getId();
    }

    private String buildDuplicateTitle(Ticket originalTicket) {
        String baseTitle = originalTicket.getTitle().trim();
        String titlePrefix = baseTitle + " D";

        List<Ticket> existingDuplicates =
                ticketRepository.findByApplication_IdAndTitleStartingWith(
                        originalTicket.getApplication().getId(),
                        titlePrefix
                );

        int nextNumber = existingDuplicates.size() + 1;

        return baseTitle + " D" + nextNumber;
    }
}