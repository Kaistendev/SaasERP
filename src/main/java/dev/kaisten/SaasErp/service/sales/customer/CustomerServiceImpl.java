package dev.kaisten.SaasErp.service.sales.customer;

import dev.kaisten.SaasErp.config.CacheConfig;
import dev.kaisten.SaasErp.domain.sales.Customer;
import dev.kaisten.SaasErp.dto.sales.CustomerDto;
import dev.kaisten.SaasErp.exception.ResourceNotFoundException;
import dev.kaisten.SaasErp.mapper.sales.CustomerMapper;
import dev.kaisten.SaasErp.repository.sales.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Default implementation of {@link CustomerService} for the Sales module.
 *
 * <p>Applies customer CRUD operations with Redis caching (TTL 1 h).
 * Write operations evict all customer cache entries to avoid stale list responses.
 */
@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.CUSTOMERS_CACHE, allEntries = true)
    public CustomerDto createCustomer(CustomerDto customerDto) {
        Customer customer = customerMapper.toEntity(customerDto);
        Customer savedCustomer = customerRepository.save(customer);
        return customerMapper.toDto(savedCustomer);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.CUSTOMERS_CACHE, key = "#id")
    public CustomerDto getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "id", id));
        return customerMapper.toDto(customer);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.CUSTOMERS_CACHE)
    public List<CustomerDto> getAllCustomers() {
        return customerRepository.findAll().stream()
                .map(customerMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.CUSTOMERS_CACHE, allEntries = true)
    public CustomerDto updateCustomer(Long id, CustomerDto customerDto) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "id", id));
        
        customerMapper.updateEntityFromDto(customerDto, customer);
        Customer updatedCustomer = customerRepository.save(customer);
        return customerMapper.toDto(updatedCustomer);
    }

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.CUSTOMERS_CACHE, allEntries = true)
    public void deleteCustomer(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "id", id));
        customerRepository.delete(customer);
    }
}
