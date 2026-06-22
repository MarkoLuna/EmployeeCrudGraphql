package com.employeecrud.controllers;

import com.employeecrud.dto.EmployeeDto;
import com.employeecrud.dto.EmployeeRequest;
import com.employeecrud.dto.enums.EmployeeStatus;
import com.employeecrud.exceptions.EmployeeException;
import com.employeecrud.services.EmployeeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.PageImpl;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@DisplayName("Employee GraphQL Controller tests")
class EmployeeGraphqlControllerTest {

  @Autowired private WebApplicationContext context;

  @Autowired private EmployeeService employeeService;

  private MockMvc mockMvc;

  private static final LocalDate BASIC_DATE = LocalDate.of(2012, 9, 17);

  @BeforeEach
  void setUp() {
    reset(employeeService);
    mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
  }

  @Test
  @DisplayName("Get employee by id - found")
  void getEmployeeById() throws Exception {
    var dto =
        EmployeeDto.builder()
            .id("abc-123")
            .firstName("Gerardo")
            .middleInitial("J")
            .lastName("Luna")
            .dateOfBirth(BASIC_DATE)
            .dateOfEmployment(BASIC_DATE)
            .status(EmployeeStatus.ACTIVE)
            .build();

    when(employeeService.getEmployee("abc-123")).thenReturn(dto);

    mockMvc
        .perform(
            post("/graphql")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"query":"{ employeeById(id: \\"abc-123\\") { id firstName lastName } }"}
                    """.stripTrailing()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.employeeById.id").value("abc-123"));
  }

  @Test
  @DisplayName("Get employee by id - not found")
  void getEmployeeByIdNotFound() throws Exception {
    when(employeeService.getEmployee("invalid"))
        .thenThrow(new EmployeeException(HttpStatus.NOT_FOUND, "Unable to find the Employee"));

    mockMvc
        .perform(
            post("/graphql")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"query":"{ employeeById(id: \\"invalid\\") { id } }"}
                    """.stripTrailing()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.errors").isNotEmpty())
        .andExpect(jsonPath("$.errors[0].message").value(containsString("INTERNAL_ERROR")));
  }

  @Test
  @DisplayName("Find all employees - paginated")
  void findAllEmployees() throws Exception {
    var dto =
        EmployeeDto.builder()
            .id("emp-1")
            .firstName("Alice")
            .middleInitial("M")
            .lastName("Smith")
            .dateOfBirth(BASIC_DATE)
            .dateOfEmployment(BASIC_DATE)
            .status(EmployeeStatus.ACTIVE)
            .build();

    when(employeeService.list(0, 10)).thenReturn(new PageImpl<>(List.of(dto)));

    mockMvc
        .perform(
            post("/graphql")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"query":"{ findAllEmployees(page: 0, pageSize: 10) { id firstName } }"}
                    """.stripTrailing()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.findAllEmployees[0].id").value("emp-1"));
  }

  @Test
  @DisplayName("Create employee - valid input")
  void createEmployee() throws Exception {
    var dto =
        EmployeeDto.builder()
            .id("new-id")
            .firstName("Gerardo")
            .middleInitial("J")
            .lastName("Luna")
            .dateOfBirth(BASIC_DATE)
            .dateOfEmployment(BASIC_DATE)
            .status(EmployeeStatus.ACTIVE)
            .build();

    when(employeeService.createEmployee(any(EmployeeRequest.class)))
        .thenReturn(Optional.of(dto));

    mockMvc
        .perform(
            post("/graphql")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"query":"mutation { createEmployee(employee: { firstName: \\"Gerardo\\" middleInitial: \\"J\\" lastName: \\"Luna\\" dateOfBirth: \\"2012-09-17\\" dateOfEmployment: \\"2014-09-17\\" }) { id firstName } }"}
                    """.stripTrailing()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.createEmployee.id").value("new-id"));
  }

  @Test
  @DisplayName("Create employee - validation failure")
  void createEmployeeWithInvalidInput() throws Exception {
    mockMvc
        .perform(
            post("/graphql")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"query":"mutation { createEmployee(employee: { firstName: \\"\\" middleInitial: \\"\\" lastName: \\"\\" dateOfBirth: \\"2012-09-17\\" dateOfEmployment: \\"2014-09-17\\" }) { id } }"}
                    """.stripTrailing()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.errors").isNotEmpty());
  }

  @Test
  @DisplayName("Create employee - duplicate")
  void createEmployeeDuplicate() throws Exception {
    when(employeeService.createEmployee(any(EmployeeRequest.class)))
        .thenReturn(Optional.empty());

    mockMvc
        .perform(
            post("/graphql")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"query":"mutation { createEmployee(employee: { firstName: \\"Gerardo\\" middleInitial: \\"J\\" lastName: \\"Luna\\" dateOfBirth: \\"2012-09-17\\" dateOfEmployment: \\"2014-09-17\\" }) { id } }"}
                    """.stripTrailing()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.errors").isNotEmpty())
        .andExpect(jsonPath("$.errors[0].message").value(containsString("INTERNAL_ERROR")));
  }

  @Test
  @DisplayName("Update employee - valid input")
  void updateEmployee() throws Exception {
    var dto =
        EmployeeDto.builder()
            .id("abc-123")
            .firstName("Updated")
            .middleInitial("J")
            .lastName("Name")
            .dateOfBirth(BASIC_DATE)
            .dateOfEmployment(BASIC_DATE)
            .status(EmployeeStatus.ACTIVE)
            .build();

    when(employeeService.updateEmployee(any(), any(EmployeeDto.class)))
        .thenReturn(dto);

    mockMvc
        .perform(
            post("/graphql")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"query":"mutation { updateEmployee(id: \\"abc-123\\" employee: { firstName: \\"Updated\\" middleInitial: \\"J\\" lastName: \\"Name\\" dateOfBirth: \\"2012-09-17\\" dateOfEmployment: \\"2014-09-17\\" }) { id firstName } }"}
                    """.stripTrailing()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.updateEmployee.firstName").value("Updated"));
  }

  @Test
  @DisplayName("Delete employee by id")
  void deleteEmployee() throws Exception {
    mockMvc
        .perform(
            post("/graphql")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"query":"mutation { deleteEmployeeById(id: \\"abc-123\\") }"}
                    """.stripTrailing()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.deleteEmployeeById").value("Employee Deleted"));
  }

  @TestConfiguration
  static class TestConfig {
    @Bean
    @Primary
    EmployeeService employeeService() {
      return mock(EmployeeService.class);
    }
  }
}
