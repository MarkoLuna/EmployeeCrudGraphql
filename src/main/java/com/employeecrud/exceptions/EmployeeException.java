package com.employeecrud.exceptions;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.http.HttpStatus;

@EqualsAndHashCode(callSuper = true)
@Data
public class EmployeeException extends RuntimeException {

  private HttpStatus status;

  public EmployeeException(String message) {
    super(message);
  }

  public EmployeeException(HttpStatus status, String message) {
    super(message);
    this.status = status;
  }
}
