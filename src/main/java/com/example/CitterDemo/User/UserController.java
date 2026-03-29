package com.example.CitterDemo.User;


import com.example.CitterDemo.User.Customer.Customer;
import com.example.CitterDemo.User.Customer.CustomerDTO;
import com.example.CitterDemo.User.Customer.CustomerRepository;
import com.example.CitterDemo.User.Employee.Employee;
import com.example.CitterDemo.User.Employee.EmployeeDTO;
import com.example.CitterDemo.User.Employee.EmployeeRequestDTO;
import com.example.CitterDemo.pet.Pet;
import com.example.CitterDemo.pet.PetRepository;
import com.example.CitterDemo.pet.PetService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private PetService petService;


    @PostMapping("/customer")
    public CustomerDTO saveCustomer(@RequestBody CustomerDTO customerDTO){
        Customer customer = convertDTOToCustomer(customerDTO);
        return convertCustomerToDTO(userService.saveCustomer(customer));
    }

    @GetMapping("/customer")
    public List<CustomerDTO> getAllCustomers(){
        List<Customer> customers = userService.getCustomers();
        List<CustomerDTO> customerDTOS = customers.stream().map(customer -> convertCustomerToDTO(customer)).collect(Collectors.toList());
        return customerDTOS;
    }

    @GetMapping("/customer/{id}")
    public CustomerDTO getCustomerById(@PathVariable Long id){
        return convertCustomerToDTO(userService.getCustomerById(id));
    }

    @GetMapping("/customer/pet/{petId}")
    public CustomerDTO getOwnerByPet(@PathVariable Long petId){
        return convertCustomerToDTO(userService.getCustomerByPet(petId));
    }


    // Employee section
    @PostMapping("/employee")
    public EmployeeDTO saveEmployee(@RequestBody EmployeeDTO employeeDTO){
        Employee employee = convertDTOToEmployee(employeeDTO);
        return convertEmployeeToDTO(userService.saveEmployee(employee));
    }

    @GetMapping("/employee/{id}")
    public EmployeeDTO getEmployeeById(@PathVariable Long id){
        return convertEmployeeToDTO(userService.getEmployee(id));
    }

    @PutMapping("/employee/{empId}")
    public EmployeeDTO setAvailability(@RequestBody Set<DayOfWeek> days, @PathVariable Long empId){
        return convertEmployeeToDTO(userService.setEmployeeAvailability(days, empId));
    }


    @PostMapping("/employee/availability")
    public List<EmployeeDTO> findEmployeesByService(@RequestBody EmployeeRequestDTO employeeRequestDTO){
        List<Employee> employees = userService.findEmployeesForService(employeeRequestDTO);
        List<EmployeeDTO> updated = employees.stream()
                .map(employee -> convertEmployeeToDTO(employee))
                .collect(Collectors.toList());
        return updated;
    }



    // Helper Methods
    public CustomerDTO convertCustomerToDTO(Customer customer){
        CustomerDTO customerDTO = new CustomerDTO();
        BeanUtils.copyProperties(customer, customerDTO);

        List<Pet> pets = customer.getPets();
        if(pets != null){
            List<Long> ids = pets.stream().map(pet -> pet.getId()).collect(Collectors.toList());
            customerDTO.setPetIds(ids);
        }
        return customerDTO;
    }

    public Customer convertDTOToCustomer(CustomerDTO customerDTO){
        Customer customer = new Customer();
        BeanUtils.copyProperties(customerDTO, customer);

        List<Long> petIds = customerDTO.getPetIds();
        if(petIds != null){
            List<Pet> pets = petService.getPetsByIds(petIds);
            customer.setPets(pets);
        }

        return customer;
    }


    public Employee convertDTOToEmployee(EmployeeDTO employeeDTO){
        Employee employee = new Employee();
        BeanUtils.copyProperties(employeeDTO, employee);
        return employee;
    }

    public EmployeeDTO convertEmployeeToDTO(Employee employee){
        EmployeeDTO employeeDTO = new EmployeeDTO();
        BeanUtils.copyProperties(employee, employeeDTO);
        return employeeDTO;
    }
}
