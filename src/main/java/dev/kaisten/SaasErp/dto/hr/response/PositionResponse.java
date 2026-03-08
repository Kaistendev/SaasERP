package dev.kaisten.SaasErp.dto.hr.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PositionResponse {

    private Long id;
    private String title;
    private String description;
    private BigDecimal baseSalary;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
