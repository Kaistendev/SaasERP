package dev.kaisten.SaasErp.dto.hr.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeResponse {

    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private LocalDate hireDate;
    private BigDecimal salary;
    private Boolean active;

    private DepartmentResponse department;
    private PositionResponse position;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
