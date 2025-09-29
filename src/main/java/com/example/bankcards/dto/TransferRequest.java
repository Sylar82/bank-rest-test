package com.example.bankcards.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransferRequest {

    @NotNull(message = "fromCardId is required")
    private Long fromCardId;

    @NotNull(message = "toCardId is required")
    private Long toCardId;

    @NotNull(message = "amount is required")
    @DecimalMin(value = "0.01", inclusive = true, message = "Sum must be bigger than 0")
    private BigDecimal amount;

    @Size(max = 255, message = "Comment must be no longer than 255 characters")
    private String description;
}
