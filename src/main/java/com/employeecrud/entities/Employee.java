package com.employeecrud.entities;

import com.employeecrud.dto.enums.EmployeeStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@RequiredArgsConstructor
@ToString
@EqualsAndHashCode
@Entity
@Table(name = "employee")
public class Employee {

  @Id
  @GeneratedValue(strategy = GenerationType.AUTO)
  private String id;

  private String firstName;
  private String middleInitial;
  private String lastName;
  private LocalDate dateOfBirth;
  private LocalDate dateOfEmployment;

  @Enumerated(EnumType.STRING)
  @Column(length = 15)
  private EmployeeStatus status;
}
