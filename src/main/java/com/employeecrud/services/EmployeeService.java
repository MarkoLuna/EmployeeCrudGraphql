package com.employeecrud.services;

import com.employeecrud.dto.EmployeeDto;
import com.employeecrud.dto.EmployeeRequest;
import com.employeecrud.dto.enums.EmployeeStatus;
import com.employeecrud.entities.Employee;
import com.employeecrud.exceptions.EmployeeException;
import com.employeecrud.mappers.EmployeeMapper;
import com.employeecrud.repositories.EmployeeRepository;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@AllArgsConstructor
public class EmployeeService {

  @Autowired private EmployeeRepository employeeRepository;

  @Autowired private EmployeeMapper employeeMapper;

  public Page<EmployeeDto> list(Integer page, Integer sizePage) {
    Sort orders = Sort.by(Sort.Direction.DESC, "dateOfEmployment");
    Page<Employee> employeeList =
        employeeRepository.findByStatus(
            EmployeeStatus.ACTIVE, PageRequest.of(page, sizePage, orders));
    return employeeList.map(employeeMapper::convert);
  }

  public EmployeeDto getEmployee(String employeeId) throws EmployeeException {
    Optional<Employee> employee =
        employeeRepository.findByIdAndStatus(employeeId, EmployeeStatus.ACTIVE);
    return employeeMapper.convert(
        employee.orElseThrow(() -> new EmployeeException(HttpStatus.NOT_FOUND, "Unable to find the Employee")));
  }

  public Optional<EmployeeDto> createEmployee(EmployeeRequest req) {
    List<Employee> existanEmployee =
        employeeRepository.findByFirstNameAndMiddleInitialAndLastNameAndStatus(
            req.firstName(), req.middleInitial(), req.lastName(), EmployeeStatus.ACTIVE);

    if (!existanEmployee.isEmpty()) return Optional.empty();

    Employee employee = employeeMapper.convert(req);
    employee.setId(UUID.randomUUID().toString());
    employeeRepository.save(employee);
    EmployeeDto employeeDto = employeeMapper.convert(employee);
    return Optional.of(employeeDto);
  }

  public Optional<EmployeeDto> createEmployee(EmployeeDto req) {
    List<Employee> existanEmployee =
        employeeRepository.findByFirstNameAndMiddleInitialAndLastNameAndStatus(
            req.firstName(), req.middleInitial(), req.lastName(), EmployeeStatus.ACTIVE);

    if (!existanEmployee.isEmpty()) return Optional.empty();

    Employee employee = employeeMapper.convert(req);
    employeeRepository.save(employee);
    EmployeeDto employeeDto = employeeMapper.convert(employee);
    return Optional.of(employeeDto);
  }

  public EmployeeDto updateEmployee(String id, EmployeeDto emplReq) throws EmployeeException {

    Optional<Employee> existingEmployee =
        employeeRepository.findByIdAndStatus(id, EmployeeStatus.ACTIVE);
    Employee employee =
        existingEmployee.orElseThrow(() -> new EmployeeException(HttpStatus.NOT_FOUND, "Unable to find the employee"));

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
    Optional<Employee> existanEmployee =
        employeeRepository.findByIdAndStatus(id, EmployeeStatus.ACTIVE);
    Employee employee =
        existanEmployee.orElseThrow(() -> new EmployeeException(HttpStatus.NOT_FOUND, "Unable to find the employee"));
    employeeRepository.deleteById(employee.getId());
  }

  public boolean employeeMatch(EmployeeDto employee) {
    Employee employeeEntity = employeeMapper.convert(employee);
    return employeeRepository
        .findByIdAndStatus(employee.id(), employee.status())
        .map(employeeEntity::equals)
        .orElse(false);
  }
}
