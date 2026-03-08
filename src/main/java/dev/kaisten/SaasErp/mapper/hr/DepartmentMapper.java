package dev.kaisten.SaasErp.mapper.hr;

import dev.kaisten.SaasErp.domain.hr.Department;
import dev.kaisten.SaasErp.dto.hr.request.DepartmentRequest;
import dev.kaisten.SaasErp.dto.hr.response.DepartmentResponse;
import org.mapstruct.*;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface DepartmentMapper {

    DepartmentResponse toResponse(Department department);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "lastModifiedBy", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    Department toEntity(DepartmentRequest request);

    @InheritConfiguration
    void updateEntityFromRequest(DepartmentRequest request, @MappingTarget Department department);
}
