package vn.rikkei.helpdesk.ticket;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record AssignTicketRequest(
        @NotBlank
        @Email
        String assignee
) {
}