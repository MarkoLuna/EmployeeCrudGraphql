package com.employeecrud.repositories;

import com.employeecrud.dto.enums.EmployeeStatus;
import com.employeecrud.entities.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends CrudRepository<Employee, String> {

  Page<Employee> findAll(Pageable pageable);

  Page<Employee> findByStatus(EmployeeStatus status, Pageable pageable);

  Optional<Employee> findByIdAndStatus(String id, EmployeeStatus status);

  List<Employee> findByFirstNameAndMiddleInitialAndLastNameAndStatus(
      String firstName, String middleInitial, String lastName, EmployeeStatus status);
}
