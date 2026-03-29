package com.example.CitterDemo.User.Employee;

import com.example.CitterDemo.Schedule.Schedule;
import com.example.CitterDemo.User.Users;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToMany;
import lombok.Getter;
import lombok.Setter;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Set;


@Entity
@Getter
@Setter
public class Employee extends Users {

    @Column
    @ElementCollection(targetClass = EmployeeSkill.class)
    private Set<EmployeeSkill> skills;

    @Column
    @ElementCollection(targetClass = DayOfWeek.class)
    private Set<DayOfWeek> workDays;


    @ManyToMany(mappedBy = "employees")
    private List<Schedule> schedules;
}
