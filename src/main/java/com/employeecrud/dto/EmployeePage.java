package com.employeecrud.dto;

import com.employeecrud.dto.enums.Sort;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EmployeePage {
  private int pageNumber;
  private int pageSize;
  long offset;
  Sort sort;
  List<EmployeeDto> content;
}
