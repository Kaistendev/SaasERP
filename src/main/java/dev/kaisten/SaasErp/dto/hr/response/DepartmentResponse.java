package dev.kaisten.SaasErp.dto.hr.response;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DepartmentResponse {

    private Long id;
    private String name;
    private String description;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
