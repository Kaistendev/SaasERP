package dev.kaisten.SaasErp.controller.sales;

import dev.kaisten.SaasErp.domain.sales.SaleOrder.OrderStatus;
import dev.kaisten.SaasErp.dto.sales.CustomerDto;
import dev.kaisten.SaasErp.dto.sales.SaleOrderDto;
import dev.kaisten.SaasErp.security.CustomUserDetailsService;
import dev.kaisten.SaasErp.security.JwtAuthenticationEntryPoint;
import dev.kaisten.SaasErp.security.JwtAuthenticationFilter;
import dev.kaisten.SaasErp.service.sales.order.SaleOrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SaleOrderController.class)
@AutoConfigureMockMvc(addFilters = false)
class SaleOrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SaleOrderService saleOrderService;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @MockitoBean
    private JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    @Autowired
    private ObjectMapper objectMapper;

    private SaleOrderDto saleOrderDto;

    @BeforeEach
    void setUp() {
        saleOrderDto = SaleOrderDto.builder()
                .id(1L)
                .orderNumber("SO-0001")
                .customer(CustomerDto.builder().id(1L).name("Test Customer").build())
                .totalAmount(new BigDecimal("150.00"))
                .status(OrderStatus.PENDING)
                .build();
    }

    @Test
    @DisplayName("GET /api/v1/sale-orders - Should return list of sale orders")
    void shouldReturnAllSaleOrders() throws Exception {
        when(saleOrderService.getAllSaleOrders()).thenReturn(List.of(saleOrderDto));

        mockMvc.perform(get("/api/v1/sale-orders"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].orderNumber").value("SO-0001"));

        verify(saleOrderService, times(1)).getAllSaleOrders();
    }

    @Test
    @DisplayName("GET /api/v1/sale-orders/{id} - Should return a sale order")
    void shouldReturnSaleOrderById() throws Exception {
        when(saleOrderService.getSaleOrderById(1L)).thenReturn(saleOrderDto);

        mockMvc.perform(get("/api/v1/sale-orders/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderNumber").value("SO-0001"));

        verify(saleOrderService, times(1)).getSaleOrderById(1L);
    }

    @Test
    @DisplayName("POST /api/v1/sale-orders - Should create a new sale order")
    void shouldCreateSaleOrder() throws Exception {
        when(saleOrderService.createSaleOrder(any(SaleOrderDto.class))).thenReturn(saleOrderDto);

        mockMvc.perform(post("/api/v1/sale-orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(saleOrderDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.orderNumber").value("SO-0001"));

        verify(saleOrderService, times(1)).createSaleOrder(any(SaleOrderDto.class));
    }

    @Test
    @DisplayName("POST /api/v1/sale-orders/{id}/confirm - Should confirm a sale order")
    void shouldConfirmSaleOrder() throws Exception {
        SaleOrderDto confirmedDto = SaleOrderDto.builder()
                .id(1L)
                .orderNumber("SO-0001")
                .status(OrderStatus.CONFIRMED)
                .build();
        when(saleOrderService.confirmSaleOrder(1L)).thenReturn(confirmedDto);

        mockMvc.perform(post("/api/v1/sale-orders/{id}/confirm", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));

        verify(saleOrderService, times(1)).confirmSaleOrder(1L);
    }

    @Test
    @DisplayName("POST /api/v1/sale-orders/{id}/cancel - Should cancel a sale order")
    void shouldCancelSaleOrder() throws Exception {
        doNothing().when(saleOrderService).cancelSaleOrder(1L);

        mockMvc.perform(post("/api/v1/sale-orders/{id}/cancel", 1L))
                .andExpect(status().isNoContent());

        verify(saleOrderService, times(1)).cancelSaleOrder(1L);
    }
}
