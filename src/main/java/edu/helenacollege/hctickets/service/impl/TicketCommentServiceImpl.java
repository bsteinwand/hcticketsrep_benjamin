package edu.helenacollege.hctickets.service.impl;

import java.time.OffsetDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import edu.helenacollege.hctickets.dto.TicketCommentCreateDto;
import edu.helenacollege.hctickets.dto.TicketCommentResponseDto;
import edu.helenacollege.hctickets.dto.TicketCommentUpdateDto;
import edu.helenacollege.hctickets.mapper.TicketCommentMapper;
import edu.helenacollege.hctickets.model.Ticket;
import edu.helenacollege.hctickets.model.TicketComment;
import edu.helenacollege.hctickets.model.User;
import edu.helenacollege.hctickets.repository.TicketCommentRepository;
import edu.helenacollege.hctickets.repository.TicketRepository;
import edu.helenacollege.hctickets.repository.UserApplicationRoleRepository;
import edu.helenacollege.hctickets.repository.UserRepository;
import edu.helenacollege.hctickets.service.TicketCommentService;
import jakarta.persistence.EntityNotFoundException;

@Service
@Transactional
public class TicketCommentServiceImpl implements TicketCommentService {

    private final TicketCommentRepository repository;
    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final UserApplicationRoleRepository userApplicationRoleRepository;
    private final TicketCommentMapper mapper;

    public TicketCommentServiceImpl(
            TicketCommentRepository repository,
            TicketRepository ticketRepository,
            UserRepository userRepository,
            UserApplicationRoleRepository userApplicationRoleRepository,
            TicketCommentMapper mapper) {
        this.repository = repository;
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
        this.userApplicationRoleRepository = userApplicationRoleRepository;
        this.mapper = mapper;
    }

    @Override
    public TicketCommentResponseDto create(TicketCommentCreateDto dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Comment data is required.");
        }

        Ticket ticket = ticketRepository.findById(dto.ticketId())
                .orElseThrow(() -> new EntityNotFoundException("Ticket not found."));

        Integer activeUserId = 1; // Bryon for now

        User activeUser = userRepository.findById(activeUserId)
                .orElseThrow(() -> new EntityNotFoundException("Active user not found."));

        validateUserCanComment(activeUser, ticket);

        TicketComment parentComment = null;
        if (dto.parentCommentId() != null) {
            parentComment = repository.findById(dto.parentCommentId())
                    .orElseThrow(() -> new EntityNotFoundException("Parent comment not found."));
        }

        TicketComment entity = new TicketComment();
        entity.setTicket(ticket);
        entity.setUser(activeUser);
        entity.setTitle(dto.title().trim());
        entity.setCommentText(dto.commentText().trim());
        entity.setInternalComment(Boolean.TRUE.equals(dto.internalComment()));
        entity.setSolutionComment(Boolean.TRUE.equals(dto.solutionComment()));
        entity.setCommentDate(OffsetDateTime.now());
        entity.setParentComment(parentComment);

        TicketComment saved = repository.save(entity);
        return mapper.toResponseDto(saved);
    }

    @Override
    public TicketCommentResponseDto update(Integer id, TicketCommentUpdateDto dto) {
        TicketComment entity = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Ticket comment not found."));

        Integer activeUserId = 1;

        User activeUser = userRepository.findById(activeUserId)
                .orElseThrow(() -> new EntityNotFoundException("Active user not found."));

        validateUserCanComment(activeUser, entity.getTicket());

        if (dto.commentText() != null && !dto.commentText().isBlank()) {
            entity.setCommentText(dto.commentText().trim());
        }

        if (dto.internalComment() != null) {
            entity.setInternalComment(dto.internalComment());
        }

        TicketComment updated = repository.save(entity);
        return mapper.toResponseDto(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public TicketCommentResponseDto findById(Integer id) {
        TicketComment entity = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Ticket comment not found."));
        return mapper.toResponseDto(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TicketCommentResponseDto> findAll() {
        return repository.findAll()
                .stream()
                .map(mapper::toResponseDto)
                .toList();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TicketCommentResponseDto> findByTicketId(Integer ticketId) {
        return repository.findByTicketIdOrderBySolutionCommentDescCommentDateDesc(ticketId)
                .stream()
                .map(mapper::toResponseDto)
                .toList();
    }

    @Override
    public void delete(Integer id) {
        TicketComment entity = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Ticket comment not found."));
        repository.delete(entity);
    }

    private void validateUserCanComment(User user, Ticket ticket) {
        if (user.getId() == null) {
            throw new IllegalStateException("App should have active id set.");
        }

        if (!"ACTIVE".equalsIgnoreCase(user.getStatus())) {
            throw new IllegalStateException("App user must be active.");
        }

        if (!"ACTIVE".equalsIgnoreCase(ticket.getApplication().getStatus())) {
            throw new IllegalStateException("Application must be active.");
        }

        userApplicationRoleRepository
                .findByUserIdAndApplicationIdAndStatus(
                        user.getId(),
                        ticket.getApplication().getId(),
                        "ACTIVE")
                .orElseThrow(() -> new IllegalStateException(
                        "User must have an active application role for this application."));
    }
}