package com.employeecrud.controllers;

import com.employeecrud.dto.EmployeeDto;
import com.employeecrud.dto.EmployeeRequest;
import com.employeecrud.exceptions.EmployeeException;
import com.employeecrud.services.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
public class EmployeeGraphqlController {

  private final EmployeeService employeeService;

//  @QueryMapping("findAllEmployees")
  public Page<EmployeeDto> list(
          @Argument Integer page,
          @Argument Integer pageSize) {

    return employeeService.list(page, pageSize);
  }

  @QueryMapping(name = "employeeById")
  public EmployeeDto getEmployee(@Argument(name = "id") String employeeId) {
    return employeeService.getEmployee(employeeId);
  }

  @MutationMapping(name = "createEmployee")
  public EmployeeDto saveEmployee(@Argument(name = "employee") EmployeeRequest request) {
    return employeeService
            .createEmployee(request)
            .orElseThrow(() -> new EmployeeException(HttpStatus.BAD_REQUEST, "Employee already exists .."));
  }

  @MutationMapping(name = "updateEmployee")
  public EmployeeDto updateEmployee(
      @Argument(name = "id") String employeeId,
      @Argument(name = "employee") EmployeeDto request) {
    return employeeService.updateEmployee(employeeId, request);
  }

  @MutationMapping(name = "deleteEmployeeById")
  public String deleteEmployee(@Argument(name = "id") String employeeId) {
    employeeService.deleteEmployee(employeeId);
    return "Employee Deleted";
  }
}
