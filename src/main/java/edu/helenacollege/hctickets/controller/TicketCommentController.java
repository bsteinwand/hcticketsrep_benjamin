package edu.helenacollege.hctickets.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import edu.helenacollege.hctickets.dto.TicketCommentCreateDto;
import edu.helenacollege.hctickets.dto.TicketCommentResponseDto;
import edu.helenacollege.hctickets.model.Application;
import edu.helenacollege.hctickets.model.Ticket;
import edu.helenacollege.hctickets.model.User;
import edu.helenacollege.hctickets.model.UserApplicationRole;
import edu.helenacollege.hctickets.repository.TicketRepository;
import edu.helenacollege.hctickets.repository.UserApplicationRoleRepository;
import edu.helenacollege.hctickets.repository.UserRepository;
import edu.helenacollege.hctickets.service.TicketCommentService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/ticketcomment")
public class TicketCommentController {

    private final TicketCommentService ticketCommentService;
    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final UserApplicationRoleRepository userApplicationRoleRepository;

    public TicketCommentController(
            TicketCommentService ticketCommentService,
            TicketRepository ticketRepository,
            UserRepository userRepository,
            UserApplicationRoleRepository userApplicationRoleRepository) {
        this.ticketCommentService = ticketCommentService;
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
        this.userApplicationRoleRepository = userApplicationRoleRepository;
    }

    @GetMapping("/{ticketId}/new")
    public String newCommentForm(@PathVariable Integer ticketId, Model model) {

        Integer activeUserId = 1; // Bryon for now

        User activeUser = userRepository.findById(activeUserId)
                .orElseThrow(() -> new EntityNotFoundException("Active user not found."));

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new EntityNotFoundException("Ticket not found."));

        Application application = ticket.getApplication();

        List<UserApplicationRole> userRoles = userApplicationRoleRepository.findAll()
                .stream()
                .filter(uar -> uar.getUser() != null
                        && uar.getApplication() != null
                        && uar.getUser().getId().equals(activeUserId)
                        && uar.getApplication().getId().equals(application.getId()))
                .toList();

        if (userRoles.isEmpty()) {
            throw new IllegalStateException("User does not have a user application role for this application.");
        }

        if (!"ACTIVE".equalsIgnoreCase(activeUser.getStatus())) {
            throw new IllegalStateException("App user must be active.");
        }

        if (!"ACTIVE".equalsIgnoreCase(application.getStatus())) {
            throw new IllegalStateException("Application is not active.");
        }

        model.addAttribute("ticket", ticket);
        model.addAttribute("application", application);
        model.addAttribute("activeUser", activeUser);
        model.addAttribute("comment", new TicketCommentCreateDto(
                ticketId,
                "",
                "",
                false,
                false,
                null
        ));
        model.addAttribute("comments", ticketCommentService.findByTicketId(ticketId));

        return "ticketcomment/form";
    }

    @PostMapping
    public String createComment(
            @Valid @ModelAttribute("comment") TicketCommentCreateDto dto,
            BindingResult result,
            Model model) {

        if (result.hasErrors()) {
            Ticket ticket = ticketRepository.findById(dto.ticketId())
                    .orElseThrow(() -> new EntityNotFoundException("Ticket not found."));

            model.addAttribute("ticket", ticket);
            model.addAttribute("application", ticket.getApplication());
            model.addAttribute("comments", ticketCommentService.findByTicketId(dto.ticketId()));
            return "ticketcomment/form";
        }

        ticketCommentService.create(dto);

        return "redirect:/ticketcomment/" + dto.ticketId() + "/new";
    }
    
    @GetMapping("/ticket/{ticketId}")
    public String viewCommentsByTicket(@PathVariable Integer ticketId, Model model) {
    	
    	Ticket ticket = ticketRepository.findById(ticketId).orElse(null);
    	
    	if(ticket == null) {
    		model.addAttribute("errorMessage", "Invalid ticket id: " + ticketId);
    		return "ticketcomment/error";
    	}
    	
    	model.addAttribute("ticket", ticket);
    	model.addAttribute("comments", ticketCommentService.findByTicketId(ticketId));
    	
    	return "ticketcomment/list";	
    }
    @GetMapping("/{id}")
    public String viewCommentDetails(@PathVariable Integer id, Model model) {
        try {
            TicketCommentResponseDto comment = ticketCommentService.findById(id);
            model.addAttribute("comment", comment);
            return "ticketcomment/detail";
        } catch (EntityNotFoundException ex) {
            model.addAttribute("errorMessage", "Invalid ticket comment id: " + id);
            return "ticketcomment/error";
        }
    }

    @GetMapping("/{id}/create")
    public String createFollowUpCommentForm(@PathVariable Integer id, Model model) {

        TicketCommentResponseDto parentComment;

        try {
            parentComment = ticketCommentService.findById(id);
        } catch (EntityNotFoundException ex) {
            model.addAttribute("errorMessage", "Invalid ticket comment id: " + id);
            return "ticketcomment/error";
        }

        Ticket ticket = ticketRepository.findById(parentComment.ticketId())
                .orElseThrow(() -> new EntityNotFoundException("Ticket not found."));

        Integer activeUserId = 1; // Bryon for now

        User activeUser = userRepository.findById(activeUserId)
                .orElseThrow(() -> new EntityNotFoundException("Active user not found."));

        Application application = ticket.getApplication();

        List<UserApplicationRole> userRoles = userApplicationRoleRepository.findAll()
                .stream()
                .filter(uar -> uar.getUser() != null
                        && uar.getApplication() != null
                        && uar.getUser().getId().equals(activeUserId)
                        && uar.getApplication().getId().equals(application.getId()))
                .toList();

        if (userRoles.isEmpty()) {
            throw new IllegalStateException("User does not have a user application role for this application.");
        }

        if (!"ACTIVE".equalsIgnoreCase(activeUser.getStatus())) {
            throw new IllegalStateException("App user must be active.");
        }

        if (!"ACTIVE".equalsIgnoreCase(application.getStatus())) {
            throw new IllegalStateException("Application is not active.");
        }

        model.addAttribute("ticket", ticket);
        model.addAttribute("application", application);
        model.addAttribute("activeUser", activeUser);
        model.addAttribute("parentComment", parentComment);
        model.addAttribute("comment", new TicketCommentCreateDto(
                ticket.getId(),
                "",
                "",
                false,
                false,
                id
        ));
        model.addAttribute("comments", ticketCommentService.findByTicketId(ticket.getId()));

        return "ticketcomment/form";
    }
}


