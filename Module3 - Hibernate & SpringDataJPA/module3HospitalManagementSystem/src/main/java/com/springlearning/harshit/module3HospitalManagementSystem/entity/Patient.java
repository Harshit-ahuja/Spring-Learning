package com.springlearning.harshit.module3HospitalManagementSystem.entity;

import com.springlearning.harshit.module3HospitalManagementSystem.entity.type.BloodGroupType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@ToString
@Getter
@Setter
public class Patient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private LocalDate birthDate;

    private String email;

    private String gender;

    @Enumerated(EnumType.STRING)
    private BloodGroupType bloodGroup;


    // @CreationTimestamp makes Hibernate fill this field with the current time when the entity is first saved.
    @CreationTimestamp
    private LocalDateTime createdAt;
}
