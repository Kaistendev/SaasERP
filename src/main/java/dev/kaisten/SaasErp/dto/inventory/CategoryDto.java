package dev.kaisten.SaasErp.dto.inventory;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CategoryDto {

    private Long id;

    @NotBlank(message = "Name is mandatory")
    private String name;

    private String description;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
