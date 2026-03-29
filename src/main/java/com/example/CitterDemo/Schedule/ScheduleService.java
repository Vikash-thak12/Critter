package com.example.CitterDemo.Schedule;


import com.example.CitterDemo.User.Customer.CustomerRepository;
import com.example.CitterDemo.User.Employee.EmployeeRepository;
import com.example.CitterDemo.pet.Pet;
import com.example.CitterDemo.pet.PetRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ScheduleService {

    @Autowired
    private PetRepository petRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    ScheduleRepository scheduleRepository;


    // first One: To save the Schedule in database
    public Schedule saveSchedule(Schedule schedule){
        return scheduleRepository.save(schedule);
    }

    // second One: get All schedules
    public List<Schedule> getSchedules(){
        return scheduleRepository.findAll();
    }


    public List<Schedule> getSchedulesForCustomer(Long customerId){
        List<Schedule> schedules = new ArrayList<>();
        List<Pet> pets = customerRepository.getById(customerId).getPets();
        for(Pet pet: pets){
            schedules.addAll(scheduleRepository.findByPets(pet));
        }

        return schedules;
    }

    public List<Schedule> getSchedulesForEmployee(Long employeeId){
        return scheduleRepository.findByEmployees(employeeRepository.getById(employeeId));
    }

    public List<Schedule> getSchedulesByPets(Long petId){
        return scheduleRepository.findByPets(petRepository.getById(petId));
    }
}
