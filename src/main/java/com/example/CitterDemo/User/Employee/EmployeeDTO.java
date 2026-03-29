package com.example.CitterDemo.User.Employee;

import lombok.Getter;
import lombok.Setter;

import java.time.DayOfWeek;
import java.util.Set;


@Getter
@Setter
public class EmployeeDTO {
    private Long id;
    private String name;
    private Set<EmployeeSkill> skills;
    private Set<DayOfWeek> workDays;
}
