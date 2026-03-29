package com.example.CitterDemo.pet;

import com.example.CitterDemo.User.Customer.Customer;
import com.example.CitterDemo.User.Customer.CustomerRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
@Transactional
public class PetService {
    @Autowired
    PetRepository petRepository;

    @Autowired
    private CustomerRepository customerRepository;


    public Pet savePet(Pet pet){
        Pet persistedPet = petRepository.save(pet); // persist data
        Customer customer = persistedPet.getCustomer();
        customer.addPet(persistedPet);
        customerRepository.save(customer);

        return persistedPet;
    }

    public Pet getPet(Long id){
        return petRepository.getById(id);
    }

    public List<Pet> getPets(){
        return petRepository.findAll();
    }

    public List<Pet> getPetsByOwner(Long ownerId){
        return petRepository.findAllByCustomerId(ownerId);
    }

    public List<Pet> getPetsByIds(List<Long> ids){
        return petRepository.findAllById(ids);
    }


}
