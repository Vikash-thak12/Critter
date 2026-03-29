package com.example.CitterDemo.pet;


import com.example.CitterDemo.User.Customer.Customer;
import com.example.CitterDemo.User.UserService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collector;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/pet")
public class PetController {

    @Autowired
    private PetService petService;

    @Autowired
    private UserService userService;

    @PostMapping
    public PetDTO savePet(@RequestBody PetDTO petDTO){
        Customer customer = userService.getCustomer(petDTO.getOwnerId());
        Pet pet = convertDTOToPet(petDTO);
        pet.setCustomer(customer);
        return convertPetToDTO(petService.savePet(pet));
    }

    @GetMapping("/{petId}")
    public PetDTO getPetById(@PathVariable Long petId){
        return convertPetToDTO(petService.getPet(petId));
    }

    @GetMapping()
    public List<PetDTO> getPets(){
        List<Pet> pets = petService.getPets();
//        List<PetDTO> petDTOS = new ArrayList<>();
//        for(Pet pet: pets){
//           petDTOS.add(convertPetToDTO(pet));
//        }
//
//        return petDTOS;

        List<PetDTO> petDTOS = pets.stream().map(pet -> convertPetToDTO(pet)).collect(Collectors.toList());
        return petDTOS;
    }

    @GetMapping("/owner/{ownerId}")
    public List<PetDTO> getPetsByOwner(@PathVariable Long ownerId){
        List<Pet> pets = petService.getPetsByOwner(ownerId);
        List<PetDTO> petDTOS = pets.stream().map(pet -> convertPetToDTO(pet)).collect(Collectors.toList());
        return petDTOS;
    }



    public PetDTO convertPetToDTO(Pet pet){
        PetDTO petDTO = new PetDTO();
        BeanUtils.copyProperties(pet, petDTO);

        petDTO.setOwnerId(pet.getCustomer().getId());
        return petDTO;
    }

    public Pet convertDTOToPet(PetDTO petDTO){
        Pet pet = new Pet();
        BeanUtils.copyProperties(petDTO, pet);
        return pet;
    }

}
