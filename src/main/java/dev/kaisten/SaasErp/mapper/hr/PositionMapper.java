package dev.kaisten.SaasErp.mapper.hr;

import dev.kaisten.SaasErp.domain.hr.Position;
import dev.kaisten.SaasErp.dto.hr.request.PositionRequest;
import dev.kaisten.SaasErp.dto.hr.response.PositionResponse;
import org.mapstruct.*;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PositionMapper {

    PositionResponse toResponse(Position position);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "lastModifiedBy", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    Position toEntity(PositionRequest request);

    @InheritConfiguration
    void updateEntityFromRequest(PositionRequest request, @MappingTarget Position position);
}
