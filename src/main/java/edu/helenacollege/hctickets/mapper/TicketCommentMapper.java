package edu.helenacollege.hctickets.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import edu.helenacollege.hctickets.dto.TicketCommentResponseDto;
import edu.helenacollege.hctickets.dto.TicketCommentUpdateDto;
import edu.helenacollege.hctickets.model.TicketComment;

@Mapper(componentModel = "spring")
public interface TicketCommentMapper {

    @Mapping(target = "ticketId", source = "ticket.id")
    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "userFirstName", source = "user.firstName")
    @Mapping(target = "userRole", source = "user.role.roleName")
    @Mapping(target = "parentCommentId", source = "parentComment.id")
    TicketCommentResponseDto toResponseDto(TicketComment entity);

    void updateEntity(TicketCommentUpdateDto dto, @MappingTarget TicketComment entity);
}