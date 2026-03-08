package dev.kaisten.SaasErp.mapper.hr;

import dev.kaisten.SaasErp.domain.hr.Employee;
import dev.kaisten.SaasErp.dto.hr.request.EmployeeRequest;
import dev.kaisten.SaasErp.dto.hr.response.EmployeeResponse;
import org.mapstruct.*;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        uses = {DepartmentMapper.class, PositionMapper.class}
)
public interface EmployeeMapper {

    EmployeeResponse toResponse(Employee employee);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "lastModifiedBy", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "department", ignore = true)
    @Mapping(target = "position", ignore = true)
    Employee toEntity(EmployeeRequest request);

    @InheritConfiguration
    void updateEntityFromRequest(EmployeeRequest request, @MappingTarget Employee employee);
}
