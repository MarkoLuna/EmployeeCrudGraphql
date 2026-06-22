package com.employeecrud.controllers;

import com.employeecrud.dto.EmployeeDto;
import com.employeecrud.dto.EmployeeRequest;
import com.employeecrud.exceptions.EmployeeException;
import com.employeecrud.services.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class EmployeeGraphqlController {

  private final EmployeeService employeeService;

  @QueryMapping(name = "findAllEmployees")
  public List<EmployeeDto> list(
      @Argument Integer page,
      @Argument Integer pageSize) {

    int p = page != null ? page : 0;
    int ps = pageSize != null ? pageSize : 10;
    return employeeService.list(p, ps).getContent();
  }

  @QueryMapping(name = "employeeById")
  public EmployeeDto getEmployee(@Argument(name = "id") String employeeId) {
    return employeeService.getEmployee(employeeId);
  }

  @MutationMapping(name = "createEmployee")
  public EmployeeDto saveEmployee(@Valid @Argument(name = "employee") EmployeeRequest request) {
    return employeeService
            .createEmployee(request)
            .orElseThrow(() -> new EmployeeException(HttpStatus.BAD_REQUEST, "Employee already exists .."));
  }

  @MutationMapping(name = "updateEmployee")
  public EmployeeDto updateEmployee(
      @Argument(name = "id") String employeeId,
      @Valid @Argument(name = "employee") EmployeeDto request) {
    return employeeService.updateEmployee(employeeId, request);
  }

  @MutationMapping(name = "deleteEmployeeById")
  public String deleteEmployee(@Argument(name = "id") String employeeId) {
    employeeService.deleteEmployee(employeeId);
    return "Employee Deleted";
  }
}
