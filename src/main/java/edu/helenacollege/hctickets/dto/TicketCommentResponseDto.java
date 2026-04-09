package edu.helenacollege.hctickets.dto;

import java.time.format.DateTimeFormatter;
import java.time.OffsetDateTime;
import java.time.ZoneId;


public record TicketCommentResponseDto(
        Integer id,
        Integer ticketId,
        Integer userId,
        String userFirstName,
        String userRole,
        String title,
        String commentText,
        Boolean internalComment,
        Boolean solutionComment,
        OffsetDateTime commentDate,
        Integer parentCommentId
) {
	public String getLocalCommentDate() {
        if (commentDate == null) {
            return "";
        }

        return commentDate
                .atZoneSameInstant(ZoneId.of("America/Denver"))
                .format(DateTimeFormatter.ofPattern("MMM dd, yyyy hh:mm a"));
    }
}
