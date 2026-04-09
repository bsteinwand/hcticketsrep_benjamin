package edu.helenacollege.hctickets.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TicketCommentUpdateDto(

        @NotBlank(message = "Title is required")
        @Size(max = 100, message = "Title must be 100 characters or less")
        String title,

        @NotBlank(message = "Description is required")
        @Size(max = 1000, message = "Description must be 1000 characters or less")
        String commentText,

        Boolean internalComment,
        Boolean solutionComment,
        Integer parentCommentId
) {}