package com.example.CitterDemo.User;


import com.example.CitterDemo.User.Customer.Customer;
import com.example.CitterDemo.User.Customer.CustomerRepository;
import com.example.CitterDemo.User.Employee.Employee;
import com.example.CitterDemo.User.Employee.EmployeeRepository;
import com.example.CitterDemo.User.Employee.EmployeeRequestDTO;
import com.example.CitterDemo.User.Employee.EmployeeSkill;
import com.example.CitterDemo.pet.PetRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class UserService {
    @Autowired
    CustomerRepository customerRepository;

    @Autowired
    EmployeeRepository employeeRepository;

    @Autowired
    PetRepository petRepository;


    public Customer saveCustomer(Customer customer){
        return customerRepository.save(customer);
    }

    public Customer getCustomerById(Long id){
        return customerRepository.getById(id);
    }

    public Customer getCustomer(Long id){
        return customerRepository.getById(id);
    }

    public List<Customer> getCustomers(){
        return customerRepository.findAll();
    }

    public Customer getCustomerByPet(Long petId){
        return customerRepository.findByPets(petRepository.getOne(petId));
    }



    // this if for employee
    public Employee saveEmployee(Employee employee){
        return employeeRepository.save(employee);
    }

    public Employee getEmployee(Long id){
        return employeeRepository.getById(id);
    }

    public List<Employee> getEmployees(){
        return employeeRepository.findAll();
    }

    public List<Employee> getEmployeesByIds(List<Long> ids){
        return employeeRepository.findAllById(ids);
    }

    public Employee setEmployeeAvailability(Set<DayOfWeek> days, Long id){
        Employee employeeToUpdate = employeeRepository.getById(id);
        employeeToUpdate.setWorkDays(days);
        return employeeRepository.save(employeeToUpdate);
    }

    public List<Employee> findEmployeesForService(EmployeeRequestDTO employeeRequestDTO){
        Set<EmployeeSkill> skills = employeeRequestDTO.getSkills();
        LocalDate date = employeeRequestDTO.getDate();

        List<Employee> matched = employeeRepository
                .findAllByWorkDaysContains(date.getDayOfWeek())
                .stream()
                .filter(employee -> employee.getSkills().containsAll(skills))
                .collect(Collectors.toList());
        return matched;
    }
}

