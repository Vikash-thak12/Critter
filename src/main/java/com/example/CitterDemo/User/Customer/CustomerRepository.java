package com.example.CitterDemo.User.Customer;

import com.example.CitterDemo.pet.Pet;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Customer findByPets(Pet pet);
}
