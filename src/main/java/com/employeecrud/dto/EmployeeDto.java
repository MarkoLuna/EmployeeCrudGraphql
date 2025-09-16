package com.employeecrud.dto;

import com.employeecrud.dto.enums.EmployeeStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Builder;

import java.time.LocalDate;

@Builder
public record EmployeeDto(
        String id,
        String firstName,
        String middleInitial,
        String lastName,
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy", timezone = "UTC")
        LocalDate dateOfBirth,
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy", timezone = "UTC")
        LocalDate dateOfEmployment,
        EmployeeStatus status) {}
