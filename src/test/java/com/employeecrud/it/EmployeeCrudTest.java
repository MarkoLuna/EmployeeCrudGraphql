package com.employeecrud.it;

import com.employeecrud.EmployeeCrudGraphqlApplication;
import com.employeecrud.dto.EmployeeRequest;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.result.MockMvcResultHandlers;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Disabled
@SpringBootTest(
    classes = {
            EmployeeCrudGraphqlApplication.class,
    })
@DisplayName("Employee tests")
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class EmployeeCrudTest {

  private static final LocalDate BASIC_DATE = LocalDate.of(2012, 9, 17);

  @Autowired private MockMvc mockMvc;

  private static ObjectMapper objectMapper = new ObjectMapper();

  @BeforeAll
  static void setUp() {
    objectMapper.registerModule(new JavaTimeModule());
    objectMapper.registerModule(new Jdk8Module());
  }

  @DisplayName("List all employees")
  @Test
  void getAllEmployees() throws Exception {

    mockMvc
        .perform(
            get("/employees/{page}/{total}", 0, 10)
                    .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[*].id").isNotEmpty());
  }

  @DisplayName("Attempt get all employees and has unauthorized status")
  @Test
  void getAllEmployeesUnAuthorized() throws Exception {

    mockMvc
        .perform(get("/employees/{page}/{total}", 0, 10).accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isUnauthorized());
  }

  @DisplayName("Get employee by Id")
  @Test
  void getEmployeeById() throws Exception {

    mockMvc
        .perform(
            get("/employees/{id}", "e26b1ed4-a8d0-11e9-a2a3-2a2ae2dbcce4")
                .accept(MediaType.APPLICATION_JSON))
         .andDo(MockMvcResultHandlers.print())
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value("e26b1ed4-a8d0-11e9-a2a3-2a2ae2dbcce4"));
  }

  @DisplayName("Get employee by Id with invalid id")
  @Test
  void getEmployeeByIdWithInvalidIdThenNotFound() throws Exception {

    mockMvc
        .perform(
            get("/employees/{id}", "invalid-id")
                    .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isNotFound());
  }

  @DisplayName("Create a new employee")
  @Test
  void createEmployee() throws Exception {

    mockMvc
        .perform(
            post("/employees")
                .content(
                    asJsonString(
                        new EmployeeRequest("Gerardo2", "J", "Luna", BASIC_DATE, BASIC_DATE)))
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").exists());
  }

  @DisplayName("Create a new employee with invalid request")
  @Test
  void createEmployeeWithInvalidRequest() throws Exception {

    mockMvc
        .perform(
            post("/employees")
                .content(asJsonString(new EmployeeRequest("", "", "", null, null)))
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isBadRequest());
  }

  @DisplayName("Update employee")
  @Test
  void updateEmployee() throws Exception {

    mockMvc
        .perform(
            put("/employees/{id}", "e26b1ed4-a8d0-11e9-a2a3-2a2ae2dbcce4")
                .content(
                    asJsonString(
                        new EmployeeRequest("Gerardo", "J", "Luna", BASIC_DATE, BASIC_DATE)))
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.firstName").value("Gerardo"))
        .andExpect(jsonPath("$.lastName").value("Luna"));
  }

  @DisplayName("Delete employee")
  @Test
  void deleteEmployee() throws Exception {

    mockMvc
        .perform(delete("/employees/{id}", "e26b1d76-a8d0-11e9-a2a3-2a2ae2dbcce4")
        )
        .andExpect(status().isOk());
  }

  public static String asJsonString(final Object obj) {
    try {
      return objectMapper.writeValueAsString(obj);
    } catch (JsonProcessingException e) {
      throw new RuntimeException(e);
    }
  }
}
