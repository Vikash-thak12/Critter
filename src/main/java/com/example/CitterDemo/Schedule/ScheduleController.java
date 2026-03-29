package com.example.CitterDemo.Schedule;


import com.example.CitterDemo.User.Customer.Customer;
import com.example.CitterDemo.User.Employee.Employee;
import com.example.CitterDemo.User.UserService;
import com.example.CitterDemo.pet.Pet;
import com.example.CitterDemo.pet.PetService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/schedule")
public class ScheduleController {

    @Autowired
    private PetService petService;

    @Autowired
    private UserService userService;

    @Autowired
    private ScheduleService scheduleService;


    @PostMapping
    public ScheduleDTO saveSchedule(@RequestBody ScheduleDTO scheduleDTO){
        Schedule schedule = convertDTOToSchedule(scheduleDTO);
        return convertScheduleToDTO(scheduleService.saveSchedule(schedule));
    }


    @GetMapping
    public List<ScheduleDTO> getAllSchedules(){
        List<Schedule> schedules = scheduleService.getSchedules();
        List<ScheduleDTO> scheduleDTOS = schedules.stream().map(schedule -> convertScheduleToDTO(schedule)).collect(Collectors.toList());
        return scheduleDTOS;
    }


    @GetMapping("/pet/{petId}")
    public List<ScheduleDTO> getSchedulesForPet(@PathVariable Long petId){
        List<Schedule> schedules = scheduleService.getSchedulesByPets(petId);
        List<ScheduleDTO> scheduleDTOS = schedules.stream().map(schedule -> convertScheduleToDTO(schedule)).collect(Collectors.toList());
        return scheduleDTOS;
    }

    @GetMapping("/employee/{employeeId}")
    public List<ScheduleDTO> getSchedulesForEmployee(@PathVariable Long employeeId){
        List<Schedule> schedules = scheduleService.getSchedulesForEmployee(employeeId);
        List<ScheduleDTO> scheduleDTOS = schedules.stream().map(schedule -> convertScheduleToDTO(schedule)).collect(Collectors.toList());
        return scheduleDTOS;
    }

    @GetMapping("/customer/{customerId}")
    public List<ScheduleDTO> getSchedulesForCustomer(@PathVariable Long customerId){
        List<Schedule> schedules = scheduleService.getSchedulesForCustomer(customerId);
        List<ScheduleDTO> scheduleDTOS = schedules.stream().map(schedule -> convertScheduleToDTO(schedule)).collect(Collectors.toList());
        return scheduleDTOS;
    }







//    public ScheduleDTO convertScheduleToDTO(Schedule schedule){
//        ScheduleDTO scheduleDTO = new ScheduleDTO();
//        BeanUtils.copyProperties(schedule, scheduleDTO);
//
//        List<Employee> employees = userService.getEmployees();
//        if(employees != null){
//            List<Long> empIds = employees.stream().map(employee -> employee.getId()).collect(Collectors.toList());
//            scheduleDTO.setEmployeeIds(empIds);
//        }
//
//        List<Pet> pets = petService.getPets();
//        if(pets != null){
//            List<Long> petIds = pets.stream().map(pet -> pet.getId()).collect(Collectors.toList());
//            scheduleDTO.setPetIds(petIds);
//        }
//
//        return scheduleDTO;
//    }

    public ScheduleDTO convertScheduleToDTO(Schedule schedule){
        ScheduleDTO scheduleDTO = new ScheduleDTO();
        BeanUtils.copyProperties(schedule, scheduleDTO);

        // Employees
        if(schedule.getEmployees() != null){
            List<Long> empIds = new ArrayList<>();
            for(Employee emp : schedule.getEmployees()){
                empIds.add(emp.getId());
            }
            scheduleDTO.setEmployeeIds(empIds);
        }

        // Pets
        if(schedule.getPets() != null){
            List<Long> petIds = new ArrayList<>();
            for(Pet pet : schedule.getPets()){
                petIds.add(pet.getId());
            }
            scheduleDTO.setPetIds(petIds);
        }

        return scheduleDTO;
    }

    public Schedule convertDTOToSchedule(ScheduleDTO scheduleDTO){
        Schedule schedule = new Schedule();
        BeanUtils.copyProperties(scheduleDTO, schedule);

        List<Long> employees = scheduleDTO.getEmployeeIds();
        if(employees != null){
            List<Employee> emp = userService.getEmployeesByIds(employees);
            schedule.setEmployees(emp);
        }

        List<Long> pets = scheduleDTO.getPetIds();
        if(pets != null){
            List<Pet> pet = petService.getPetsByIds(pets);
            schedule.setPets(pet);
        }

        return schedule;
    }
}
