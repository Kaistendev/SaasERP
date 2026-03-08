package dev.kaisten.SaasErp.dto.hr.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PositionRequest {

    @NotBlank(message = "Position title is required")
    private String title;

    private String description;

    @NotNull(message = "Base salary is required")
    private BigDecimal baseSalary;
}
