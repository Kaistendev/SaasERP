package dev.kaisten.SaasErp.service.hr;

import dev.kaisten.SaasErp.dto.hr.request.PositionRequest;
import dev.kaisten.SaasErp.dto.hr.response.PositionResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PositionService {
    PositionResponse createPosition(PositionRequest request);
    PositionResponse getPositionById(Long id);
    Page<PositionResponse> getAllPositions(Pageable pageable);
    PositionResponse updatePosition(Long id, PositionRequest request);
    void deletePosition(Long id);
}
