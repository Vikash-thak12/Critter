package com.example.CitterDemo.Schedule;

import com.example.CitterDemo.User.Employee.Employee;
import com.example.CitterDemo.User.Employee.EmployeeSkill;
import com.example.CitterDemo.pet.Pet;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


@Entity
@Getter
@Setter
public class Schedule {
    @Id
    @GeneratedValue
    private Long id;

    private LocalDate date;

    // first mapping
    @ManyToMany
    @JoinTable(name = "schedule_employee",
            joinColumns = @JoinColumn(name = "schedule_id"),
            inverseJoinColumns = @JoinColumn(name = "employee_id"))																																																										// later
    private List<Employee> employees;


    // second mapping
    @ManyToMany
    private List<Pet> pets;


    // third mapping
    @ElementCollection(targetClass = EmployeeSkill.class)
    @Enumerated(EnumType.STRING)
    @CollectionTable(name = "ScheduleActivitiesTable", joinColumns = @JoinColumn(name = "scheduleId"))
    @Column(name = "activity")
    private Set<EmployeeSkill> activities = new HashSet<>();
}
