package com.employeecrud.services;

import com.employeecrud.dto.EmployeeDto;
import com.employeecrud.dto.EmployeeRequest;
import com.employeecrud.entities.Employee;
import com.employeecrud.exceptions.EmployeeException;
import com.employeecrud.mappers.EmployeeMapper;
import com.employeecrud.repositories.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.employeecrud.dto.enums.EmployeeStatus.ACTIVE;

@Service
@RequiredArgsConstructor
public class EmployeeService {

  private final EmployeeRepository employeeRepository;

  private final EmployeeMapper employeeMapper;

  public Page<EmployeeDto> list(Integer page, Integer sizePage) {
    Sort orders = Sort.by(Sort.Direction.DESC, "dateOfEmployment");
    return
        employeeRepository.findByStatus(ACTIVE, PageRequest.of(page, sizePage, orders))
            .map(employeeMapper::convert);  
  }

  public EmployeeDto getEmployee(String employeeId) throws EmployeeException {
    return employeeRepository.findByIdAndStatus(employeeId, ACTIVE)
            .map(employeeMapper::convert)
            .orElseThrow(() -> 
              new EmployeeException(HttpStatus.NOT_FOUND, "Unable to find the Employee"));
   }

  public Optional<EmployeeDto> createEmployee(EmployeeRequest req) {
    List<Employee> existanEmployee =
        employeeRepository.findByFirstNameAndMiddleInitialAndLastNameAndStatus(
            req.firstName(), req.middleInitial(), req.lastName(), ACTIVE);

    if (!existanEmployee.isEmpty()) return Optional.empty();

    Employee employee = employeeMapper.convert(req);
    employee.setId(UUID.randomUUID().toString());
    employeeRepository.save(employee);
    EmployeeDto employeeDto = employeeMapper.convert(employee);
    return Optional.of(employeeDto);
  }

  public EmployeeDto updateEmployee(String id, EmployeeDto emplReq) throws EmployeeException {

    Employee employee =
        employeeRepository.findByIdAndStatus(id, ACTIVE)
          .orElseThrow(() -> 
            new EmployeeException(HttpStatus.NOT_FOUND, "Unable to find the employee"));

    employee.setFirstName(emplReq.firstName());
    employee.setLastName(emplReq.lastName());
    employee.setMiddleInitial(emplReq.middleInitial());
    employee.setStatus(emplReq.status());
    employee.setDateOfBirth(emplReq.dateOfBirth());
    employee.setDateOfEmployment(emplReq.dateOfEmployment());

    employeeRepository.save(employee);
    return employeeMapper.convert(employee);
  }

  public void deleteEmployee(String id) throws EmployeeException {
    Employee employee =
        employeeRepository.findByIdAndStatus(id, ACTIVE)
        .orElseThrow(() -> 
          new EmployeeException(HttpStatus.NOT_FOUND, "Unable to find the employee"));
    employeeRepository.deleteById(employee.getId());
  }

}
