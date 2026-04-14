package edu.helenacollege.hctickets.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TicketDuplicateDto(
    @NotBlank(message = "Title is required")
    @Size(max = 40, message = "Title must be 40 characters or less")
    String title,

    @NotBlank(message = "Description is required")
    @Size(max = 600, message = "Description must be 600 characters or less")
    String description,

    @NotBlank(message = "Status is required")
    String status,

    @NotNull(message = "Created By is required")
    Integer createdByUserId,

    @NotNull(message = "Application Id is required")
    Integer applicationId,

    @NotBlank(message = "Visibility is required")
    String visibility
) {}