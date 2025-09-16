package com.employeecrud.controllers;

import com.employeecrud.dto.EmployeeDto;
import com.employeecrud.dto.EmployeeRequest;
import com.employeecrud.exceptions.EmployeeException;
import com.employeecrud.services.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(
        value = "/employees"
//        produces = MediaType.APPLICATION_JSON_VALUE
)
@Validated
public class EmployeeController {

  @Autowired private EmployeeService employeeService;

  @GetMapping("/{page}/{size}")
  public ResponseEntity<Page<EmployeeDto>> list(
          @PathVariable("page")
          Integer page,
          @PathVariable("size")
          Integer pageSize) {

    Page<EmployeeDto> employeeDtoList = employeeService.list(page, pageSize);
    return new ResponseEntity<>(employeeDtoList, HttpStatus.OK);
  }

  @GetMapping("/{id}")
  public ResponseEntity<EmployeeDto> getEmployee(
          @PathVariable("id")
          String employeeId) {

    EmployeeDto employee = employeeService.getEmployee(employeeId);
    return new ResponseEntity<>(employee, HttpStatus.OK);
  }

  @PostMapping
  public ResponseEntity<EmployeeDto> saveEmployee(
          @Valid
          @RequestBody
          EmployeeRequest request) {

    EmployeeDto employee =
        employeeService
            .createEmployee(request)
            .orElseThrow(() -> new EmployeeException(HttpStatus.BAD_REQUEST, "Employee already exists .."));
    return new ResponseEntity<>(employee, HttpStatus.OK);
  }

  @PutMapping(value = "/{id}")
  public ResponseEntity<EmployeeDto> updateEmployee(
      @PathVariable("id") String employeeId, @Valid @RequestBody EmployeeDto request) {

    EmployeeDto employee = employeeService.updateEmployee(employeeId, request);
    return new ResponseEntity<>(employee, HttpStatus.OK);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<String> deleteEmployee(
          @PathVariable("id")
          String employeeId) {

    employeeService.deleteEmployee(employeeId);
    return new ResponseEntity<>("Employee Deleted", HttpStatus.OK);
  }
}
