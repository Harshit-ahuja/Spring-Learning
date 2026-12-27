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

    /* @Enumerated(EnumType.STRING) annotation stores the enum in the DB by its NAME (e.g. "A_POSITIVE")
       instead of its position number.
       Why it is needed: without this annotation, JPA defaults to EnumType.ORDINAL,
                         which saves the position (0, 1, 2...).
       With ORDINAL, reordering the enum or adding a constant in the middle silently changes the meaning of
       existing rows.
       With STRING, the order does not matter and the data is readable directly in the DB.
    */
    @Enumerated(EnumType.STRING)
    private BloodGroupType bloodGroup;


    // @CreationTimestamp makes Hibernate fill this field with the current time when the entity is first saved.
    @CreationTimestamp
    private LocalDateTime createdAt;
}
