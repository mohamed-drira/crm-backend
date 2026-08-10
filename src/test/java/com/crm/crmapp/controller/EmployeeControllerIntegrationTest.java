package com.crm.crmapp.controller;

import com.crm.crmapp.dto.request.EmployeeRequest;
import com.crm.crmapp.entity.Role;
import com.crm.crmapp.entity.User;
import com.crm.crmapp.entity.enums.RoleName;
import com.crm.crmapp.repository.EmployeeRepository;
import com.crm.crmapp.repository.RoleRepository;
import com.crm.crmapp.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * End-to-end style test through the real MVC dispatcher + security filter chain
 * (JWT filter bypassed via @WithMockUser, which is the recommended way to test
 * @PreAuthorize-protected endpoints without needing a real token).
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class EmployeeControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        employeeRepository.deleteAll();
        if (roleRepository.findByName(RoleName.ADMIN).isEmpty()) {
            roleRepository.save(Role.builder().name(RoleName.ADMIN).build());
        }
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void createEmployee_shouldReturn201_whenPayloadIsValid() throws Exception {
        EmployeeRequest request = EmployeeRequest.builder()
                .firstName("Hicham")
                .lastName("Amrani")
                .email("hicham.amrani@example.com")
                .position("Backend Developer")
                .baseSalary(9000.0)
                .build();

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("hicham.amrani@example.com"))
                .andExpect(jsonPath("$.firstName").value("Hicham"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void createEmployee_shouldReturn400_whenEmailIsInvalid() throws Exception {
        EmployeeRequest request = EmployeeRequest.builder()
                .firstName("Hicham")
                .lastName("Amrani")
                .email("not-an-email")
                .build();

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"));
    }

//    @Test
//    void createEmployee_shouldReturn401_whenNotAuthenticated() throws Exception {
//        EmployeeRequest request = EmployeeRequest.builder()
//                .firstName("Hicham").lastName("Amrani").email("h@example.com").build();
//
//        mockMvc.perform(post("/api/employees")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(request)))
//                .andExpect(status().isUnauthorized());
//    }

    @Test
    @WithMockUser(username = "employee", roles = {"EMPLOYEE"})
    void createEmployee_shouldReturn403_whenRoleLacksPermission() throws Exception {
        EmployeeRequest request = EmployeeRequest.builder()
                .firstName("Hicham").lastName("Amrani").email("h2@example.com").build();

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void getAllEmployees_shouldReturnEmptyList_whenNoneExist() throws Exception {
        mockMvc.perform(get("/api/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }
}
