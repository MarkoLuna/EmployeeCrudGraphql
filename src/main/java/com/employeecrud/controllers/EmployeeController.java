package com.employeecrud.controllers;

import com.employeecrud.dto.EmployeeDto;
import com.employeecrud.dto.EmployeeRequest;
import com.employeecrud.exceptions.EmployeeException;
import com.employeecrud.services.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/employees")
@Validated
@RequiredArgsConstructor
public class EmployeeController {

  private final EmployeeService employeeService;

  @GetMapping("/{page}/{size}")
  @ResponseStatus(HttpStatus.OK)
  public Page<EmployeeDto> list(
          @PathVariable("page")
          Integer page,
          @PathVariable("size")
          Integer pageSize) {

    return employeeService.list(page, pageSize);
  }

  @GetMapping("/{id}")
  @ResponseStatus(HttpStatus.OK)
  public EmployeeDto getEmployee(
          @PathVariable("id")
          String employeeId) {

    return employeeService.getEmployee(employeeId);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.OK)
  public EmployeeDto saveEmployee(
          @Valid
          @RequestBody
          EmployeeRequest request) {

    return
        employeeService
            .createEmployee(request)
            .orElseThrow(() -> new EmployeeException(HttpStatus.BAD_REQUEST, "Employee already exists .."));
  }

  @PutMapping(value = "/{id}")
  @ResponseStatus(HttpStatus.OK)
  public EmployeeDto updateEmployee(
      @PathVariable("id") String employeeId, 
      @Valid @RequestBody EmployeeDto request) {

    return employeeService.updateEmployee(employeeId, request);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.OK)
  public String deleteEmployee(
          @PathVariable("id")
          String employeeId) {

    employeeService.deleteEmployee(employeeId);
    return "Employee Deleted";
  }
}
