package org.example.insuranceapp.web.dto.policy;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record PolicyCancelRequestDTO(
        @NotBlank @Size(max = 500) String reason,
        LocalDate cancellationDate
) {
}
