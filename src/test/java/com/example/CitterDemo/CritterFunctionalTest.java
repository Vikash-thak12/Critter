package com.example.CitterDemo;

import com.example.CitterDemo.Schedule.Schedule;
import com.example.CitterDemo.Schedule.ScheduleController;
import com.example.CitterDemo.Schedule.ScheduleDTO;
import com.example.CitterDemo.Schedule.ScheduleRepository;
import com.example.CitterDemo.User.Employee.*;
import com.example.CitterDemo.User.UserController;
import com.example.CitterDemo.User.Customer.CustomerDTO;
import com.example.CitterDemo.pet.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@SpringBootTest(classes = CitterDemoApplication.class)
@Transactional
public class CritterFunctionalTest {

    @Autowired
    private UserController userController;

    @Autowired
    private PetController petController;

    @Autowired
    private ScheduleController scheduleController;


    @Autowired
    private PetRepository petRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private ScheduleRepository scheduleRepository;

    @Test
    public void testCreateCustomer(){

        // Step 1: Create dummy data
        CustomerDTO customerDTO = createCustomerDTO();

        // Step 2: Save customer
        CustomerDTO newCustomer = userController.saveCustomer(customerDTO);

        // Step 3: Fetch all customers
        List<CustomerDTO> customers = userController.getAllCustomers();

        CustomerDTO retrievedCustomer = customers.get(0);

        // Step 4: Assertions
        Assertions.assertEquals(newCustomer.getName(), customerDTO.getName());
        Assertions.assertEquals(newCustomer.getId(), retrievedCustomer.getId());
        Assertions.assertTrue(retrievedCustomer.getId() > 0);
    }

    @Test
    public void testCreateEmployee(){

        // Step 1: Create dummy employee
        EmployeeDTO employeeDTO = createEmployeeDTO();

        // Step 2: Save employee
        EmployeeDTO newEmployee = userController.saveEmployee(employeeDTO);

        // Step 3: Fetch employee by ID
        EmployeeDTO retrievedEmployee = userController.getEmployeeById(newEmployee.getId());

        // Step 4: Assertions
        Assertions.assertEquals(employeeDTO.getSkills(), newEmployee.getSkills());
        Assertions.assertEquals(newEmployee.getId(), retrievedEmployee.getId());
        Assertions.assertTrue(retrievedEmployee.getId() > 0);
    }

    @Test
    public void testAddPetsToCustomer() {

        // Step 1: Create and save customer
        CustomerDTO customerDTO = createCustomerDTO();
        CustomerDTO newCustomer = userController.saveCustomer(customerDTO);

        // Step 2: Create pet and assign owner
        PetDTO petDTO = createPetDTO();
        petDTO.setOwnerId(newCustomer.getId());

        // Step 3: Save pet
        PetDTO newPet = petController.savePet(petDTO);

        // Step 4: Fetch pet
        PetDTO retrievedPet = petController.getPetById(newPet.getId());

        // Check pet has correct owner
        Assertions.assertEquals(retrievedPet.getId(), newPet.getId());
        Assertions.assertEquals(retrievedPet.getOwnerId(), newCustomer.getId());

        // Step 5: Fetch pets by owner
        List<PetDTO> pets = petController.getPetsByOwner(newCustomer.getId());

        Assertions.assertEquals(newPet.getId(), pets.get(0).getId());
        Assertions.assertEquals(newPet.getName(), pets.get(0).getName());

        // Step 6: Check customer now contains petIds
        CustomerDTO retrievedCustomer = userController.getAllCustomers().get(0);

        Assertions.assertTrue(
                retrievedCustomer.getPetIds() != null &&
                        retrievedCustomer.getPetIds().size() > 0
        );

        Assertions.assertEquals(
                retrievedCustomer.getPetIds().get(0),
                retrievedPet.getId()
        );
    }

    @Test
    public void testFindPetsByOwner() {

        // Step 1: Create customer
        CustomerDTO customerDTO = createCustomerDTO();
        CustomerDTO newCustomer = userController.saveCustomer(customerDTO);

        // Step 2: Create first pet
        PetDTO petDTO = createPetDTO();
        petDTO.setOwnerId(newCustomer.getId());
        PetDTO newPet1 = petController.savePet(petDTO);

        // Step 3: Create second pet
        petDTO.setType(PetType.DOG);
        petDTO.setName("DogName");
        PetDTO newPet2 = petController.savePet(petDTO);

        // Step 4: Fetch pets by owner
        List<PetDTO> pets = petController.getPetsByOwner(newCustomer.getId());

        // Step 5: Assertions
        Assertions.assertEquals(2, pets.size());
        Assertions.assertEquals(newCustomer.getId(), pets.get(0).getOwnerId());
        Assertions.assertEquals(newPet1.getId(), pets.get(0).getId());
    }

    @Test
    public void testFindOwnerByPet() {

        // Step 1: Create customer
        CustomerDTO customerDTO = createCustomerDTO();
        CustomerDTO newCustomer = userController.saveCustomer(customerDTO);

        // Step 2: Create pet and assign owner
        PetDTO petDTO = createPetDTO();
        petDTO.setOwnerId(newCustomer.getId());
        PetDTO newPet = petController.savePet(petDTO);

        // Step 3: Find owner using petId
        CustomerDTO owner = userController.getOwnerByPet(newPet.getOwnerId());

        // Step 4: Assertions
        Assertions.assertEquals(owner.getId(), newCustomer.getId());
        Assertions.assertEquals(owner.getPetIds().get(0), newPet.getId());
    }

    @Test
    public void testChangeEmployeeAvailability() {

        // Step 1: Create employee
        EmployeeDTO employeeDTO = createEmployeeDTO();
        EmployeeDTO emp1 = userController.saveEmployee(employeeDTO);

        // Step 2: Initially availability should be null
        Assertions.assertNull(emp1.getWorkDays());

        // Step 3: Create MUTABLE Set (IMPORTANT FIX)
        Set<DayOfWeek> availability = new HashSet<>();

        availability.add(DayOfWeek.MONDAY);
        availability.add(DayOfWeek.TUESDAY);
        availability.add(DayOfWeek.WEDNESDAY);

        // Step 4: Update availability
        userController.setAvailability(availability, emp1.getId());

        // Step 5: Fetch updated employee
        EmployeeDTO emp2 = userController.getEmployeeById(emp1.getId());

        // Step 6: Assertions
        Assertions.assertEquals(availability, emp2.getWorkDays());
    }

    @Test
    public void testFindEmployeesByServiceAndTime() {

        // Step 1: Create 3 employees
        EmployeeDTO emp1 = createEmployeeDTO();
        EmployeeDTO emp2 = createEmployeeDTO();
        EmployeeDTO emp3 = createEmployeeDTO();

        // Step 2: Set availability
        emp1.setWorkDays(new HashSet<>(Arrays.asList(
                DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY)));

        emp2.setWorkDays(new HashSet<>(Arrays.asList(
                DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY)));

        emp3.setWorkDays(new HashSet<>(Arrays.asList(
                DayOfWeek.FRIDAY, DayOfWeek.SATURDAY, DayOfWeek.SUNDAY)));

        // Step 3: Set skills
        emp1.setSkills(new HashSet<>(Arrays.asList(
                EmployeeSkill.FEEDING, EmployeeSkill.PETTING)));

        emp2.setSkills(new HashSet<>(Arrays.asList(
                EmployeeSkill.PETTING, EmployeeSkill.WALKING)));

        emp3.setSkills(new HashSet<>(Arrays.asList(
                EmployeeSkill.WALKING, EmployeeSkill.SHAVING)));

        // Step 4: Save employees
        EmployeeDTO emp1n = userController.saveEmployee(emp1);
        EmployeeDTO emp2n = userController.saveEmployee(emp2);
        EmployeeDTO emp3n = userController.saveEmployee(emp3);

        // ===============================
        // 🔥 TEST CASE 1
        // ===============================

        EmployeeRequestDTO request1 = new EmployeeRequestDTO();
        request1.setDate(LocalDate.of(2019, 12, 25)); // Wednesday
        request1.setSkills(new HashSet<>(Arrays.asList(EmployeeSkill.PETTING)));

        Set<Long> result1 = userController.findEmployeesByService(request1)
                .stream()
                .map(EmployeeDTO::getId)
                .collect(Collectors.toSet());

        Set<Long> expected1 = new HashSet<>(Arrays.asList(emp1n.getId(), emp2n.getId()));

        Assertions.assertEquals(expected1, result1);

        // ===============================
        // 🔥 TEST CASE 2
        // ===============================

        EmployeeRequestDTO request2 = new EmployeeRequestDTO();
        request2.setDate(LocalDate.of(2019, 12, 27)); // Friday
        request2.setSkills(new HashSet<>(Arrays.asList(
                EmployeeSkill.WALKING, EmployeeSkill.SHAVING)));

        Set<Long> result2 = userController.findEmployeesByService(request2)
                .stream()
                .map(EmployeeDTO::getId)
                .collect(Collectors.toSet());

        Set<Long> expected2 = new HashSet<>(Arrays.asList(emp3n.getId()));

        Assertions.assertEquals(expected2, result2);
    }

    @Test
    public void testSchedulePetsForServiceWithEmployee() {

        // Step 1: Create employee with availability
        EmployeeDTO employee = createEmployeeDTO();

        employee.setWorkDays(new HashSet<>(Arrays.asList(
                DayOfWeek.MONDAY,
                DayOfWeek.TUESDAY,
                DayOfWeek.WEDNESDAY
        )));

        EmployeeDTO savedEmployee = userController.saveEmployee(employee);

        // Step 2: Create customer
        CustomerDTO customer = userController.saveCustomer(createCustomerDTO());

        // Step 3: Create pet
        PetDTO pet = createPetDTO();
        pet.setOwnerId(customer.getId());

        PetDTO savedPet = petController.savePet(pet);

        // Step 4: Create schedule
        LocalDate date = LocalDate.of(2019, 12, 25);

        List<Long> petIds = Arrays.asList(savedPet.getId());
        List<Long> employeeIds = Arrays.asList(savedEmployee.getId());

        Set<EmployeeSkill> skills = new HashSet<>();
        skills.add(EmployeeSkill.PETTING);

        ScheduleDTO scheduleDTO = new ScheduleDTO();
        scheduleDTO.setPetIds(petIds);
        scheduleDTO.setEmployeeIds(employeeIds);
        scheduleDTO.setDate(date);
        scheduleDTO.setActivities(skills);

        // Step 5: Save schedule
        scheduleController.saveSchedule(scheduleDTO);


        // Step 6: Fetch schedules
        ScheduleDTO savedSchedule = scheduleController.getAllSchedules().get(0);

        // Step 7: Assertions
        Assertions.assertEquals(skills, savedSchedule.getActivities());
        Assertions.assertEquals(date, savedSchedule.getDate());
        Assertions.assertEquals(employeeIds, savedSchedule.getEmployeeIds());
        Assertions.assertEquals(petIds, savedSchedule.getPetIds());
    }

    @Test
    public void testFindScheduleByEntities() {

        // Create Schedule 1
        ScheduleDTO sched1 = populateSchedule(
                1, 2,
                LocalDate.of(2019, 12, 25),
                new HashSet<>(Arrays.asList(EmployeeSkill.FEEDING, EmployeeSkill.WALKING))
        );

        // Create Schedule 2
        ScheduleDTO sched2 = populateSchedule(
                3, 1,
                LocalDate.of(2019, 12, 26),
                new HashSet<>(Arrays.asList(EmployeeSkill.PETTING))
        );

        // Create Schedule 3 (mix of 1 & 2)
        ScheduleDTO sched3 = new ScheduleDTO();
        sched3.setEmployeeIds(sched1.getEmployeeIds());
        sched3.setPetIds(sched2.getPetIds());
        sched3.setActivities(new HashSet<>(Arrays.asList(
                EmployeeSkill.SHAVING, EmployeeSkill.PETTING)));
        sched3.setDate(LocalDate.of(2020, 3, 23));

        scheduleController.saveSchedule(sched3);

        // ===============================
        // 🔥 FIND BY EMPLOYEE
        // ===============================

        List<ScheduleDTO> scheds1e =
                scheduleController.getSchedulesForEmployee(sched1.getEmployeeIds().get(0));

        compareSchedules(sched1, scheds1e.get(0));
        compareSchedules(sched3, scheds1e.get(1));

        List<ScheduleDTO> scheds2e =
                scheduleController.getSchedulesForEmployee(sched2.getEmployeeIds().get(0));

        compareSchedules(sched2, scheds2e.get(0));

        // ===============================
        // 🔥 FIND BY PET
        // ===============================

        List<ScheduleDTO> scheds1p =
                scheduleController.getSchedulesForPet(sched1.getPetIds().get(0));

        compareSchedules(sched1, scheds1p.get(0));

        List<ScheduleDTO> scheds2p =
                scheduleController.getSchedulesForPet(sched2.getPetIds().get(0));

        compareSchedules(sched2, scheds2p.get(0));
        compareSchedules(sched3, scheds2p.get(1));

        // ===============================
        // 🔥 FIND BY CUSTOMER
        // ===============================

        List<ScheduleDTO> scheds1c =
                scheduleController.getSchedulesForCustomer(
                        userController.getOwnerByPet(sched1.getPetIds().get(0)).getId()
                );

        compareSchedules(sched1, scheds1c.get(0));

        List<ScheduleDTO> scheds2c =
                scheduleController.getSchedulesForCustomer(
                        userController.getOwnerByPet(sched2.getPetIds().get(0)).getId()
                );

        compareSchedules(sched2, scheds2c.get(0));
        compareSchedules(sched3, scheds2c.get(1));
    }

    // =========================
    // ✅ HELPER METHOD
    // =========================
    private static CustomerDTO createCustomerDTO() {
        CustomerDTO customerDTO = new CustomerDTO();
        customerDTO.setName("TestCustomer");
        customerDTO.setPhoneNumber("1234567890");
        return customerDTO;
    }

    private static EmployeeDTO createEmployeeDTO(){
        EmployeeDTO employeeDTO = new EmployeeDTO();
        employeeDTO.setName("TestEmployee");
        employeeDTO.setSkills(Set.of(EmployeeSkill.FEEDING, EmployeeSkill.PETTING));
        return employeeDTO;
    }

    private static PetDTO createPetDTO() {
        PetDTO petDTO = new PetDTO();
        petDTO.setName("TestPet");
        petDTO.setType(PetType.CAT);
        return petDTO;
    }

    private Schedule createSchedule(ScheduleDTO dto) {

        Schedule schedule = new Schedule();

        schedule.setDate(dto.getDate());
        schedule.setActivities(dto.getActivities());

        List<Pet> pets = petRepository.findAllById(dto.getPetIds());
        List<Employee> employees = employeeRepository.findAllById(dto.getEmployeeIds());

        schedule.setPets(pets);
        schedule.setEmployees(employees);

        return scheduleRepository.save(schedule);
    }

    private ScheduleDTO populateSchedule(int numEmployees, int numPets,
                                         LocalDate date, Set<EmployeeSkill> activities) {

        List<Long> employeeIds = IntStream.range(0, numEmployees)
                .mapToObj(i -> createEmployeeDTO())
                .map(e -> {
                    e.setSkills(activities);
                    e.setWorkDays(new HashSet<>(Arrays.asList(date.getDayOfWeek())));
                    return userController.saveEmployee(e).getId();
                })
                .collect(Collectors.toList());

        CustomerDTO customer = userController.saveCustomer(createCustomerDTO());

        List<Long> petIds = IntStream.range(0, numPets)
                .mapToObj(i -> createPetDTO())
                .map(p -> {
                    p.setOwnerId(customer.getId());
                    return petController.savePet(p).getId();
                })
                .collect(Collectors.toList());

        ScheduleDTO schedule = new ScheduleDTO();
        schedule.setEmployeeIds(employeeIds);
        schedule.setPetIds(petIds);
        schedule.setDate(date);
        schedule.setActivities(activities);

        return scheduleController.saveSchedule(schedule);
    }

    private static void compareSchedules(ScheduleDTO s1, ScheduleDTO s2) {
        Assertions.assertEquals(s1.getPetIds(), s2.getPetIds());
        Assertions.assertEquals(s1.getEmployeeIds(), s2.getEmployeeIds());
        Assertions.assertEquals(s1.getActivities(), s2.getActivities());
        Assertions.assertEquals(s1.getDate(), s2.getDate());
    }
}