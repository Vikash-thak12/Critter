package com.example.CitterDemo.Schedule;

import com.example.CitterDemo.User.Employee.Employee;
import com.example.CitterDemo.pet.Pet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface ScheduleRepository extends JpaRepository<Schedule, Long> {
    List<Schedule> findByPets(Pet pet);

    List<Schedule> findByEmployees(Employee employee);
}
