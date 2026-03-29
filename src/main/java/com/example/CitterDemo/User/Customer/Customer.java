package com.example.CitterDemo.User.Customer;


import com.example.CitterDemo.User.Users;
import com.example.CitterDemo.pet.Pet;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
public class Customer extends Users {
    private String notes;

    @OneToMany(mappedBy = "customer")  // A customer can have many pets
    private List<Pet> pets = new ArrayList<>();

    public void addPet(Pet pet){
        pets.add(pet);
    }
}
