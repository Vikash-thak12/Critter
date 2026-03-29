package com.example.CitterDemo.pet;


import com.example.CitterDemo.Schedule.Schedule;
import com.example.CitterDemo.User.Customer.Customer;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Nationalized;

import java.time.LocalDate;
import java.util.List;

@Entity
@Getter
@Setter
public class Pet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Column(name = "type_code")
    @Enumerated(EnumType.STRING)
    private PetType type;


    @Nationalized
    private String name;

    private LocalDate birthDate;

    @Nationalized
    private String notes;

    // mapping
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;


    @ManyToMany(mappedBy = "pets")
    private List<Schedule> schedules;


}
