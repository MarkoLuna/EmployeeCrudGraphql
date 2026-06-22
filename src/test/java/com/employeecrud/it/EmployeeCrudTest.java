package com.employeecrud.it;

import com.employeecrud.EmployeeCrudGraphqlApplication;
import com.employeecrud.dto.EmployeeRequest;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(
    classes = {
            EmployeeCrudGraphqlApplication.class,
    })
@DisplayName("Employee tests")
@ActiveProfiles("test")
public class EmployeeCrudTest {

  private static final LocalDate BASIC_DATE = LocalDate.of(2012, 9, 17);
  private static int employeeCounter = 0;

  @Autowired private WebApplicationContext context;

  private MockMvc mockMvc;

  private static ObjectMapper objectMapper = new ObjectMapper();

  @BeforeAll
  static void setUp() {
    objectMapper.registerModule(new JavaTimeModule());
    objectMapper.registerModule(new Jdk8Module());
  }

  @BeforeEach
  void setUpMockMvc() {
    mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
  }

  @DisplayName("List all employees")
  @Test
  void getAllEmployees() throws Exception {

    mockMvc
        .perform(
            get("/employees/{page}/{total}", 0, 10)
                    .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk());
  }

  @DisplayName("Get employee by Id")
  @Test
  void getEmployeeById() throws Exception {

    String id = createTestEmployee();

    mockMvc
        .perform(
            get("/employees/{id}", id)
                .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(id));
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

    String id = createTestEmployee();

    mockMvc
        .perform(
            put("/employees/{id}", id)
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

    String id = createTestEmployee();

    mockMvc
        .perform(delete("/employees/{id}", id))
        .andExpect(status().isOk());
  }

  private String createTestEmployee() throws Exception {
    String firstName = "Gerardo" + employeeCounter++;
    var result = mockMvc.perform(
            post("/employees")
                .content(asJsonString(new EmployeeRequest(firstName, "J", "Luna", BASIC_DATE, BASIC_DATE)))
                .contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").exists())
        .andReturn();
    return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText();
  }

  public static String asJsonString(final Object obj) {
    try {
      return objectMapper.writeValueAsString(obj);
    } catch (JsonProcessingException e) {
      throw new RuntimeException(e);
    }
  }
}
