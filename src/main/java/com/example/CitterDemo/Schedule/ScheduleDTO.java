package com.example.CitterDemo.Schedule;


import com.example.CitterDemo.User.Employee.EmployeeSkill;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Getter
@Setter
public class ScheduleDTO {
    private Long id;
    private LocalDate date;
    private List<Long> employeeIds;
    private List<Long> petIds;
    private Set<EmployeeSkill> activities;
}
