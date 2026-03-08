package dev.kaisten.SaasErp.controller.auth;

import dev.kaisten.SaasErp.dto.auth.AuthRequestDto;
import dev.kaisten.SaasErp.dto.auth.AuthResponseDto;
import dev.kaisten.SaasErp.dto.auth.RegisterRequestDto;
import dev.kaisten.SaasErp.security.CustomUserDetailsService;
import dev.kaisten.SaasErp.security.JwtAuthenticationEntryPoint;
import dev.kaisten.SaasErp.security.JwtAuthenticationFilter;
import dev.kaisten.SaasErp.service.auth.AuthService;
import dev.kaisten.SaasErp.exception.EmailAlreadyExistsException;
import dev.kaisten.SaasErp.exception.TokenRefreshException;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @MockitoBean
    private JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    @Autowired
    private ObjectMapper objectMapper;

    private AuthResponseDto authResponseDto;
    private RegisterRequestDto registerRequestDto;
    private AuthRequestDto authRequestDto;

    @BeforeEach
    void setUp() {
        authResponseDto = AuthResponseDto.builder()
                .accessToken("access-token")
                .refreshToken("refresh-token")
                .build();

        registerRequestDto = RegisterRequestDto.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .password("password123")
                .build();

        authRequestDto = AuthRequestDto.builder()
                .email("john.doe@example.com")
                .password("password123")
                .build();
    }

    @Test
    @DisplayName("POST /api/v1/auth/register - Should register user and return tokens")
    void shouldRegisterUser() throws Exception {
        when(authService.register(any(RegisterRequestDto.class))).thenReturn(authResponseDto);

        mockMvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequestDto)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.accessToken").value("access-token"))
                .andExpect(jsonPath("$.refreshToken").value("refresh-token"));

        verify(authService, times(1)).register(any(RegisterRequestDto.class));
    }

    @Test
    @DisplayName("POST /api/v1/auth/register - Should fail validation if email is empty")
    void shouldFailRegisterValidation() throws Exception {
        registerRequestDto.setEmail("");

        mockMvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequestDto)))
                .andExpect(status().isBadRequest());

        verify(authService, never()).register(any(RegisterRequestDto.class));
    }

    @Test
    @DisplayName("POST /api/v1/auth/login - Should authenticate user and return tokens")
    void shouldAuthenticateUser() throws Exception {
        when(authService.authenticate(any(AuthRequestDto.class))).thenReturn(authResponseDto);

        mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(authRequestDto)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.accessToken").value("access-token"))
                .andExpect(jsonPath("$.refreshToken").value("refresh-token"));

        verify(authService, times(1)).authenticate(any(AuthRequestDto.class));
    }

    @Test
    @DisplayName("POST /api/v1/auth/refresh-token - Should return new tokens")
    void shouldRefreshToken() throws Exception {
        when(authService.refreshToken(eq("valid-refresh-token"))).thenReturn(authResponseDto);

        mockMvc.perform(post("/api/v1/auth/refresh-token")
                .param("token", "valid-refresh-token"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.accessToken").value("access-token"))
                .andExpect(jsonPath("$.refreshToken").value("refresh-token"));

        verify(authService, times(1)).refreshToken(eq("valid-refresh-token"));
    }

    @Test
    @DisplayName("POST /api/v1/auth/register - Should return 409 Conflict if email exists")
    void shouldReturnConflictWhenEmailExists() throws Exception {
        when(authService.register(any(RegisterRequestDto.class)))
                .thenThrow(new EmailAlreadyExistsException("Email is already in use"));

        mockMvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequestDto)))
                .andExpect(status().isConflict())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("Email is already in use"));

        verify(authService, times(1)).register(any(RegisterRequestDto.class));
    }

    @Test
    @DisplayName("POST /api/v1/auth/refresh-token - Should return 403 Forbidden if token is invalid or expired")
    void shouldReturnForbiddenWhenTokenInvalid() throws Exception {
        when(authService.refreshToken(eq("invalid-token")))
                .thenThrow(new TokenRefreshException("invalid-token", "Refresh token is not in database!"));

        mockMvc.perform(post("/api/v1/auth/refresh-token")
                .param("token", "invalid-token"))
                .andExpect(status().isForbidden())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.message").value("Failed for token [invalid-token]: Refresh token is not in database!"));

        verify(authService, times(1)).refreshToken(eq("invalid-token"));
    }
}
