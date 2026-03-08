package dev.kaisten.SaasErp.service.hr.impl;

import dev.kaisten.SaasErp.config.CacheConfig;
import dev.kaisten.SaasErp.domain.hr.Position;
import dev.kaisten.SaasErp.dto.hr.request.PositionRequest;
import dev.kaisten.SaasErp.dto.hr.response.PositionResponse;
import dev.kaisten.SaasErp.exception.ResourceNotFoundException;
import dev.kaisten.SaasErp.mapper.hr.PositionMapper;
import dev.kaisten.SaasErp.repository.hr.PositionRepository;
import dev.kaisten.SaasErp.service.hr.PositionService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PositionServiceImpl implements PositionService {

    private final PositionRepository positionRepository;
    private final PositionMapper positionMapper;

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.POSITIONS_CACHE, allEntries = true)
    public PositionResponse createPosition(PositionRequest request) {
        Position position = positionMapper.toEntity(request);
        position = positionRepository.save(position);
        return positionMapper.toResponse(position);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.POSITIONS_CACHE, key = "#id")
    public PositionResponse getPositionById(Long id) {
        return positionRepository.findById(id)
                .map(positionMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Position not found with id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PositionResponse> getAllPositions(Pageable pageable) {
        return positionRepository.findAll(pageable)
                .map(positionMapper::toResponse);
    }

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.POSITIONS_CACHE, allEntries = true)
    public PositionResponse updatePosition(Long id, PositionRequest request) {
        Position position = positionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Position not found with id: " + id));

        positionMapper.updateEntityFromRequest(request, position);
        position = positionRepository.save(position);

        return positionMapper.toResponse(position);
    }

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.POSITIONS_CACHE, allEntries = true)
    public void deletePosition(Long id) {
        if (!positionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Position not found with id: " + id);
        }
        positionRepository.deleteById(id);
    }
}
